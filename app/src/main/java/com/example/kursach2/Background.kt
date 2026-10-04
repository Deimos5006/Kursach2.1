package com.example.kursach2

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.random.Random

data class Cloud(var x: Float, var y: Float, val speedFactor: Float = 0.2f)

class Background(private val screenWidth: Float, private val groundY: Float) {

    private val clouds = mutableListOf<Cloud>()
    private var groundOffsetX = 0f

    init {
        // Создаем 5 начальных облаков на разной высоте
        for (i in 0..4) {
            clouds.add(
                Cloud(
                    x = Random.nextFloat() * screenWidth,
                    y = Random.nextFloat() * (groundY * 0.4f)
                )
            )
        }
    }

    fun update(gameSpeed: Float) {
        // Зацикливание смещения штрихов земли
        groundOffsetX = (groundOffsetX + gameSpeed) % 40f

        // Движение облаков
        for (cloud in clouds) {
            cloud.x -= gameSpeed * cloud.speedFactor
            if (cloud.x < -100f) {
                cloud.x = screenWidth + Random.nextFloat() * 100f
                cloud.y = Random.nextFloat() * (groundY * 0.4f)
            }
        }
    }

    fun draw(canvas: Canvas, paint: Paint) {
        // 1. Отрисовка облаков
        paint.color = Color.LTGRAY
        for (cloud in clouds) {
            canvas.drawCircle(cloud.x, cloud.y, 30f, paint)
            canvas.drawCircle(cloud.x + 25, cloud.y - 10, 25f, paint)
            canvas.drawCircle(cloud.x + 50, cloud.y, 30f, paint)
        }

        // 2. Линия земли
        paint.color = Color.GRAY
        paint.strokeWidth = 4f
        canvas.drawLine(0f, groundY, screenWidth, groundY, paint)

        // 3. Анимированные штрихи скорости под линией земли
        var startX = -groundOffsetX
        while (startX < screenWidth) {
            canvas.drawLine(startX, groundY + 10f, startX + 15f, groundY + 10f, paint)
            startX += 40f
        }
    }
}