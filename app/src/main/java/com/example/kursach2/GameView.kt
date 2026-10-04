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

    var state: GameState = GameState.START
        private set

    private var player: Player? = null
    private var background: Background? = null
    private val obstacles = mutableListOf<Obstacle>()

    private var groundY = 0f
    private var gameSpeed = 14f
    private val initialSpeed = 14f
    private var score = 0f

    private var startY = 0f

    init {
        holder.addCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        groundY = height * 0.75f
        resetGame()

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
        resetGame()
        state = GameState.RUNNING
        onStateChanged(state, score.toInt(), scoreManager.getHighScore())
    }

    fun togglePause() {
        if (state == GameState.RUNNING) {
            state = GameState.PAUSED
        } else if (state == GameState.PAUSED) {
            state = GameState.RUNNING
        }
        onStateChanged(state, score.toInt(), scoreManager.getHighScore())
    }

    private fun resetGame() {
        score = 0f
        gameSpeed = initialSpeed
        obstacles.clear()
        player = Player(100f, groundY)
        background = Background(width.toFloat(), groundY)
    }

    /** Обновление координат и физики */
    fun updatePhysics() {
        if (state != GameState.RUNNING) return

        score += 0.15f
        gameSpeed += 0.0015f // Постепенное увеличение сложности (скорости)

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

            player?.let { p ->
                if (RectF.intersects(p.getCollisionBounds(), obstacle.getCollisionBounds())) {
                    handleGameOver()
                    return
                }
            }

            if (obstacle.isOffScreen()) {
                iterator.remove()
            }
        }
    }

    private fun handleGameOver() {
        state = GameState.GAME_OVER
        val finalScore = score.toInt()
        scoreManager.updateHighScore(finalScore)
        onStateChanged(state, finalScore, scoreManager.getHighScore())
    }

    /** Отрисовка текущего кадра */
    fun drawGame(canvas: Canvas) {
        canvas.drawColor(Color.parseColor("#F7F7F7"))

        background?.draw(canvas, paint)
        player?.draw(canvas, paint)

        for (obstacle in obstacles) {
            obstacle.draw(canvas, paint)
        }

        // Отрисовка счета
        paint.color = Color.DKGRAY
        paint.textSize = 44f
        paint.isFakeBoldText = true
        canvas.drawText("SCORE: ${score.toInt()}", 40f, 80f, paint)
        canvas.drawText("HI: ${scoreManager.getHighScore()}", width - 260f, 80f, paint)

        if (state == GameState.PAUSED) {
            paint.textSize = 80f
            canvas.drawText("PAUSED", width / 2f - 140f, height / 2f, paint)
        }
    }

    /** Обработка жестких нажатий и свайпов */
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (state != GameState.RUNNING) return super.onTouchEvent(event)

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                val deltaY = event.y - startY
                if (deltaY > 80f) {
                    player?.startDucking()
                }
            }
            MotionEvent.ACTION_UP -> {
                val deltaY = event.y - startY
                if (deltaY < 80f && deltaY > -80f) {
                    // Короткий тап — Прыжок
                    player?.stopDucking()
                    player?.jump()
                } else if (deltaY <= -80f) {
                    // Свайп вверх — Прыжок
                    player?.stopDucking()
                    player?.jump()
                } else {
                    // Отпустили свайп вниз — прекратить пригибаться
                    player?.stopDucking()
                }
            }
        }
        return true
    }
}