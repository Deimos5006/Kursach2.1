package com.example.kursach2

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.kursach2.GameState
import com.example.kursach2.GameView

class MainActivity : AppCompatActivity() {

    private lateinit var gameContainer: FrameLayout
    private lateinit var gameView: GameView

    private lateinit var startOverlay: View
    private lateinit var gameOverOverlay: View
    private lateinit var btnPause: Button
    private lateinit var tvStartHighScore: TextView
    private lateinit var tvFinalScore: TextView
    private lateinit var tvFinalHighScore: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameContainer = findViewById(R.id.gameContainer)
        startOverlay = findViewById(R.id.layoutStart)
        gameOverOverlay = findViewById(R.id.layoutGameOver)
        btnPause = findViewById(R.id.btnPause)

        tvStartHighScore = findViewById(R.id.tvStartHighScore)
        tvFinalScore = findViewById(R.id.tvFinalScore)
        tvFinalHighScore = findViewById(R.id.tvFinalHighScore)

        // Инициализируем игровой Canvas и слушаем смену состояний
        gameView = GameView(this) { state, score, highScore ->
            runOnUiThread {
                updateUIForState(state, score, highScore)
            }
        }
        gameContainer.addView(gameView)

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            startOverlay.visibility = View.GONE
            btnPause.visibility = View.VISIBLE
            gameView.startGame()
        }

        findViewById<Button>(R.id.btnRestart).setOnClickListener {
            gameOverOverlay.visibility = View.GONE
            btnPause.visibility = View.VISIBLE
            gameView.startGame()
        }

        btnPause.setOnClickListener {
            gameView.togglePause()
            btnPause.text = if (gameView.state == GameState.PAUSED) "Resume" else "Pause"
        }
    }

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
            }
            GameState.GAME_OVER -> {
                btnPause.visibility = View.GONE
                gameOverOverlay.visibility = View.VISIBLE
                tvFinalScore.text = "Счет: $score"
                tvFinalHighScore.text = "Рекорд: $highScore"
            }
            GameState.PAUSED -> {}
        }
    }

    override fun onPause() {
        super.onPause()
        if (gameView.state == GameState.RUNNING) {
            gameView.togglePause()
        }
    }
}