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

    // Счётчик кадров для анимации бега (смена «спрайтов» ног)
    private var frameCounter = 0

    init {
        // Устанавливаем персонажа точно на уровень земли
        y = groundY - currentHeight
    }

    /** Придать персонажу импульс вверх */
    fun jump() {
        if (isGrounded) {
            if (isDucking) stopDucking()
            velocityY = jumpImpulse
            isGrounded = false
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
        frameCounter++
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

    /**
     * Отрисовка динозавра из примитивов Canvas.
     * Пропорции считаются от текущих размеров, поэтому рисунок всегда
     * совпадает с хитбоксом. Ноги меняются каждые 6 кадров (анимация бега).
     */
    fun draw(canvas: Canvas, paint: Paint) {
        val w = currentWidth
        val h = currentHeight
        paint.color = Color.DKGRAY

        // Какая нога поднята (только при беге по земле)
        val legPhase = (frameCounter / 6) % 2
        val liftA = if (isGrounded && legPhase == 0) 0.12f * h else 0f
        val liftB = if (isGrounded && legPhase == 1) 0.12f * h else 0f

        if (!isDucking) {
            // Хвост, туловище, голова
            canvas.drawRect(x, y + 0.36f * h, x + 0.16f * w, y + 0.50f * h, paint)
            canvas.drawRect(x + 0.12f * w, y + 0.30f * h, x + 0.72f * w, y + 0.80f * h, paint)
            canvas.drawRect(x + 0.50f * w, y, x + w, y + 0.34f * h, paint)
            // Лапки-руки
            canvas.drawRect(x + 0.66f * w, y + 0.50f * h, x + 0.82f * w, y + 0.58f * h, paint)
            // Ноги
            canvas.drawRect(x + 0.24f * w, y + 0.80f * h, x + 0.38f * w, y + h - liftA, paint)
            canvas.drawRect(x + 0.48f * w, y + 0.80f * h, x + 0.62f * w, y + h - liftB, paint)
            // Глаз
            paint.color = Color.parseColor("#F7F7F7")
            canvas.drawRect(x + 0.80f * w, y + 0.07f * h, x + 0.88f * w, y + 0.15f * h, paint)
        } else {
            // Пригнувшийся динозавр: вытянутое тело, голова вперёд
            canvas.drawRect(x, y + 0.20f * h, x + 0.12f * w, y + 0.40f * h, paint)
            canvas.drawRect(x + 0.08f * w, y + 0.15f * h, x + 0.76f * w, y + 0.75f * h, paint)
            canvas.drawRect(x + 0.68f * w, y + 0.05f * h, x + w, y + 0.50f * h, paint)
            canvas.drawRect(x + 0.20f * w, y + 0.75f * h, x + 0.32f * w, y + h - liftA * 0.6f, paint)
            canvas.drawRect(x + 0.46f * w, y + 0.75f * h, x + 0.58f * w, y + h - liftB * 0.6f, paint)
            paint.color = Color.parseColor("#F7F7F7")
            canvas.drawRect(x + 0.86f * w, y + 0.12f * h, x + 0.93f * w, y + 0.22f * h, paint)
        }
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