package com.example.kursach2

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

class Player(
    startX: Float,
    private val groundY: Float
) {
    // Координаты и текущие размеры
    var x: Float = startX
    var y: Float = 0f

    val normalWidth = 88f
    val normalHeight = 94f
    val duckWidth = 118f
    val duckHeight = 60f

    var currentWidth = normalWidth
    var currentHeight = normalHeight

    // Переменные физики
    private var velocityY = 0f
    private val gravity = 1.6f
    private val jumpImpulse = -32f

    // Флаги состояния
    var isGrounded = true
    var isDucking = false

    init {
        // Устанавливаем персонажа точно на уровень земли
        y = groundY - currentHeight
    }

    /** Придать персонажу импульс вверх */
    fun jump() {
        if (isGrounded) {
            velocityY = jumpImpulse
            isGrounded = false
            if (isDucking) stopDucking()
        }
    }

    /** Переключить в состояние пригибания (широкий и низкий) */
    fun startDucking() {
        if (isGrounded && !isDucking) {
            isDucking = true
            currentWidth = duckWidth
            currentHeight = duckHeight
            y = groundY - currentHeight
        }
    }

    /** Вернуть нормальные размеры */
    fun stopDucking() {
        if (isDucking) {
            isDucking = false
            currentWidth = normalWidth
            currentHeight = normalHeight
            y = groundY - currentHeight
        }
    }

    /** Обновление физики за 1 кадр */
    fun update() {
        if (!isGrounded) {
            y += velocityY
            velocityY += gravity // Применяем гравитацию

            // Проверка приземления на линию земли
            if (y >= groundY - currentHeight) {
                y = groundY - currentHeight
                isGrounded = true
                velocityY = 0f
            }
        }
    }

    /** Отрисовка на Canvas */
    fun draw(canvas: Canvas, paint: Paint) {
        paint.color = Color.DKGRAY
        // Прямоугольник персонажа
        canvas.drawRect(x, y, x + currentWidth, y + currentHeight, paint)
    }

    /**
     * Границы для проверки столкновений (хитбокс).
     * Отступ (padding) в 6px делает хитбокс чуть меньше visual-границ для честного gameplay.
     */
    fun getCollisionBounds(): RectF {
        val padding = 6f
        return RectF(
            x + padding,
            y + padding,
            x + currentWidth - padding,
            y + currentHeight - padding
        )
    }
}