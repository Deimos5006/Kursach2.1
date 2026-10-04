package com.example.kursach2

enum class GameState {
    START,      // Стартовый экран
    RUNNING,    // Игровой процесс (движение, физика, счет)
    PAUSED,     // Пауза (физика заблокирована)
    GAME_OVER   // Игра окончена (столкновение с препятствием)
}