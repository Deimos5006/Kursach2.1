package com.example.kursach2

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

enum class ObstacleType {
    SMALL_CACTUS,
    LARGE_CACTUS,
    BIRD
}

class Obstacle(
    var x: Float,
    val type: ObstacleType,
    private val groundY: Float
) {
    var width: Float = 0f
    var height: Float = 0f
    var y: Float = 0f

    init {
        // Задание габаритов и уровня спавна в зависимости от типа
        when (type) {
            ObstacleType.SMALL_CACTUS -> {
                width = 34f
                height = 70f
                y = groundY - height
            }
            ObstacleType.LARGE_CACTUS -> {
                width = 50f
                height = 90f
                y = groundY - height
            }
            ObstacleType.BIRD -> {
                width = 84f
                height = 60f
                // Птица летит на двух уровнях: низком (нужно перепрыгнуть) или высоком (нужно пригнуться)
                val positions = arrayOf(groundY - 70f, groundY - 130f)
                y = positions.random()
            }
        }
    }

    /** Смещение объекта влево по оси X */
    fun update(gameSpeed: Float) {
        x -= gameSpeed
    }

    fun draw(canvas: Canvas, paint: Paint) {
        paint.color = if (type == ObstacleType.BIRD) Color.parseColor("#D9534F") else Color.parseColor("#5CB85C")
        canvas.drawRect(x, y, x + width, y + height, paint)
    }

    fun getCollisionBounds(): RectF = RectF(x, y, x + width, y + height)

    /** Готов ли объект к удалению из памяти (зашел за левый край) */
    fun isOffScreen(): Boolean = x + width < 0
}