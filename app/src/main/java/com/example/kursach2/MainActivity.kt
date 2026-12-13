package com.example.kursach2

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameContainer: FrameLayout
    private lateinit var gameView: GameView

    private lateinit var startOverlay: View
    private lateinit var gameOverOverlay: View
    private lateinit var btnPause: Button
    private lateinit var tvTitle: TextView
    private lateinit var tvStartHighScore: TextView
    private lateinit var tvFinalScore: TextView
    private lateinit var tvFinalHighScore: TextView

    private var titleAnimator: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameContainer = findViewById(R.id.gameContainer)
        startOverlay = findViewById(R.id.layoutStart)
        gameOverOverlay = findViewById(R.id.layoutGameOver)
        btnPause = findViewById(R.id.btnPause)

        tvTitle = findViewById(R.id.tvTitle)
        tvStartHighScore = findViewById(R.id.tvStartHighScore)
        tvFinalScore = findViewById(R.id.tvFinalScore)
        tvFinalHighScore = findViewById(R.id.tvFinalHighScore)

        // Рекорд на стартовом экране берём из SharedPreferences сразу при запуске
        tvStartHighScore.text = "Рекорд: ${ScoreManager(this).getHighScore()}"

        // Анимированное название игры (плавная пульсация)
        titleAnimator = ObjectAnimator.ofPropertyValuesHolder(
            tvTitle,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.1f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.1f)
        ).apply {
            duration = 800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }

        // Инициализируем игровой Canvas и слушаем смену состояний
        gameView = GameView(this) { state, score, highScore ->
            runOnUiThread {
                updateUIForState(state, score, highScore)
            }
        }
        gameContainer.addView(gameView)

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            gameView.startGame()
        }

        findViewById<Button>(R.id.btnRestart).setOnClickListener {
            gameView.startGame()
        }

        findViewById<Button>(R.id.btnMenu).setOnClickListener {
            gameView.showMenu()
        }

        btnPause.setOnClickListener {
            gameView.togglePause()
        }
    }

    /** Единая точка управления видимостью оверлеев по состоянию игры */
    private fun updateUIForState(state: GameState, score: Int, highScore: Int) {
        when (state) {
            GameState.START -> {
                startOverlay.visibility = View.VISIBLE
                gameOverOverlay.visibility = View.GONE
                btnPause.visibility = View.GONE
                tvStartHighScore.text = "Рекорд: $highScore"
            }
            GameState.RUNNING -> {
                startOverlay.visibility = View.GONE
                gameOverOverlay.visibility = View.GONE
                btnPause.visibility = View.VISIBLE
                btnPause.text = "Пауза"
            }
            GameState.PAUSED -> {
                btnPause.visibility = View.VISIBLE
                btnPause.text = "Продолжить"
            }
            GameState.GAME_OVER -> {
                btnPause.visibility = View.GONE
                gameOverOverlay.visibility = View.VISIBLE
                tvFinalScore.text = "Счет: $score"
                tvFinalHighScore.text = "Рекорд: $highScore"
            }
        }
    }

    override fun onPause() {
        super.onPause()
        gameView.pauseIfRunning()
    }

    override fun onDestroy() {
        titleAnimator?.cancel()
        super.onDestroy()
    }
}