package com.example.kursach2

import android.graphics.Canvas
import android.view.SurfaceHolder

class GameThread(
    private val surfaceHolder: SurfaceHolder,
    private val gameView: GameView
) : Thread() {

    @Volatile
    var isRunning: Boolean = false
    private val targetFPS = 60
    private val targetTime = 1000L / targetFPS // ~16.6 мс на кадр

    override fun run() {
        var startTime: Long
        var timeMillis: Long
        var waitTime: Long

        while (isRunning) {
            startTime = System.currentTimeMillis()
            var canvas: Canvas? = null

            try {
                // Блокируем Surface для безопасной отрисовки из фонового потока
                canvas = surfaceHolder.lockCanvas()
                synchronized(surfaceHolder) {
                    if (canvas != null) {
                        gameView.updatePhysics()
                        gameView.drawGame(canvas)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                if (canvas != null) {
                    try {
                        // Передаем готовый кадр на экран
                        surfaceHolder.unlockCanvasAndPost(canvas)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            timeMillis = System.currentTimeMillis() - startTime
            waitTime = targetTime - timeMillis

            // Задержка потока для стабилизации ровно на 60 FPS
            if (waitTime > 0) {
                try {
                    sleep(waitTime)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }
    }
}
