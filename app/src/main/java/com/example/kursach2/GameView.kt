package com.example.kursach2

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.random.Random

class GameView(
    context: Context,
    private val onStateChanged: (GameState, Int, Int) -> Unit
) : SurfaceView(context), SurfaceHolder.Callback {

    private var gameThread: GameThread? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val scoreManager = ScoreManager(context)

    /**
     * Общий замок: игровой поток (физика + отрисовка) и UI-поток (касания, кнопки)
     * работают с одними и теми же объектами, поэтому доступ к ним синхронизирован.
     */
    private val lock = Any()

    @Volatile
    var state: GameState = GameState.START
        private set

    private var player: Player? = null
    private var background: Background? = null
    private val obstacles = mutableListOf<Obstacle>()

    private var groundY = 0f
    private var gameSpeed = 14f
    private val initialSpeed = 14f
    private val maxSpeed = 32f
    private var score = 0f
    private var highScore = 0

    private var startY = 0f
    private var swipedDown = false

    init {
        highScore = scoreManager.getHighScore()
        holder.addCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        synchronized(lock) {
            groundY = height * 0.75f
            // При возврате из фона сохраняем ход партии, а не сбрасываем её
            if (player == null || state == GameState.START) {
                resetGame()
            }
        }

        gameThread = GameThread(holder, this).apply {
            isRunning = true
            start()
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        var retry = true
        gameThread?.isRunning = false
        while (retry) {
            try {
                gameThread?.join()
                retry = false
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }
    }

    fun startGame() {
        synchronized(lock) {
            resetGame()
            state = GameState.RUNNING
        }
        onStateChanged(GameState.RUNNING, 0, highScore)
    }

    /** Возврат в стартовое меню */
    fun showMenu() {
        synchronized(lock) {
            resetGame()
            state = GameState.START
        }
        onStateChanged(GameState.START, 0, highScore)
    }

    fun togglePause() {
        val newState: GameState
        val currentScore: Int
        synchronized(lock) {
            state = when (state) {
                GameState.RUNNING -> GameState.PAUSED
                GameState.PAUSED -> GameState.RUNNING
                else -> state
            }
            newState = state
            currentScore = score.toInt()
        }
        onStateChanged(newState, currentScore, highScore)
    }

    /** Поставить на паузу, только если игра идёт (вызывается при сворачивании приложения) */
    fun pauseIfRunning() {
        if (state == GameState.RUNNING) togglePause()
    }

    private fun resetGame() {
        score = 0f
        gameSpeed = initialSpeed
        swipedDown = false
        obstacles.clear()
        player = Player(100f, groundY)
        background = Background(width.toFloat(), groundY)
    }

    /** Обновление координат и физики (вызывается из игрового потока) */
    fun updatePhysics() {
        synchronized(lock) {
            if (state != GameState.RUNNING) return

            score += 0.15f
            if (gameSpeed < maxSpeed) gameSpeed += 0.0015f // Постепенное усложнение

            background?.update(gameSpeed)
            player?.update()

            // Генерация препятствий с минимальным интервалом
            val minDistance = 450f + gameSpeed * 10f
            if (obstacles.isEmpty() || (width - obstacles.last().x) > minDistance) {
                if (Random.nextFloat() < 0.7f) {
                    val type = ObstacleType.values().random()
                    obstacles.add(Obstacle(width.toFloat(), type, groundY))
                }
            }

            // Обновление и проверка столкновения по AABB-алгоритму
            val iterator = obstacles.iterator()
            while (iterator.hasNext()) {
                val obstacle = iterator.next()
                obstacle.update(gameSpeed)

                val p = player
                if (p != null && RectF.intersects(p.getCollisionBounds(), obstacle.getCollisionBounds())) {
                    handleGameOver()
                    return
                }

                if (obstacle.isOffScreen()) {
                    iterator.remove()
                }
            }
        }
    }

    private fun handleGameOver() {
        state = GameState.GAME_OVER
        val finalScore = score.toInt()
        scoreManager.updateHighScore(finalScore)
        highScore = scoreManager.getHighScore()
        onStateChanged(state, finalScore, highScore)
    }

    /** Отрисовка текущего кадра */
    fun drawGame(canvas: Canvas) {
        synchronized(lock) {
            canvas.drawColor(Color.parseColor("#F7F7F7"))

            background?.draw(canvas, paint)
            player?.draw(canvas, paint)

            for (obstacle in obstacles) {
                obstacle.draw(canvas, paint)
            }

            // Счёт и рекорд слева сверху (справа находится кнопка паузы)
            paint.color = Color.DKGRAY
            paint.textSize = 44f
            paint.isFakeBoldText = true
            canvas.drawText("SCORE: ${score.toInt()}", 40f, 80f, paint)
            canvas.drawText("HI: $highScore", 40f, 135f, paint)

            if (state == GameState.PAUSED) {
                paint.textSize = 80f
                canvas.drawText("PAUSED", width / 2f - 140f, height / 2f, paint)
            }
        }
    }

    /** Обработка нажатий и свайпов */
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (state != GameState.RUNNING) return super.onTouchEvent(event)

        synchronized(lock) {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startY = event.y
                    swipedDown = false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (event.y - startY > 80f) {
                        swipedDown = true
                        player?.startDucking()
                    }
                }
                MotionEvent.ACTION_UP -> {
                    if (swipedDown) {
                        // Отпустили свайп вниз — выпрямиться
                        player?.stopDucking()
                    } else {
                        // Короткий тап или свайп вверх — прыжок
                        player?.stopDucking()
                        player?.jump()
                    }
                    swipedDown = false
                }
                MotionEvent.ACTION_CANCEL -> {
                    player?.stopDucking()
                    swipedDown = false
                }
            }
        }
        return true
    }
}