package com.example.kursach2


import android.content.Context
import android.content.SharedPreferences

class ScoreManager(context: Context) {
    // SharedPreferences создает локальный XML-файл "DinoGamePrefs"
    private val prefs: SharedPreferences =
        context.getSharedPreferences("DinoGamePrefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_HIGH_SCORE = "key_high_score"
    }

    /** Получить текущий рекорд из файла */
    fun getHighScore(): Int = prefs.getInt(KEY_HIGH_SCORE, 0)

    /**
     * Проверяет, превосходит ли новый счет текущий рекорд.
     * Если да — атомарно записывает его в памяти через .apply()
     */
    fun updateHighScore(currentScore: Int): Boolean {
        val highScore = getHighScore()
        if (currentScore > highScore) {
            prefs.edit().putInt(KEY_HIGH_SCORE, currentScore).apply()
            return true
        }
        return false
    }
}