package com.weatherclock.vn.widgets.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws crisp vector-style weather icons on Android Canvas so widgets never render
 * missing emoji boxes (tofu glyphs) on devices with incomplete emoji fonts.
 */
object WeatherIconRenderer {

    fun draw(canvas: Canvas, cx: Float, cy: Float, size: Float, wmoCode: Int) {
        val r = size * 0.5f
        when (wmoCode) {
            0 -> drawSun(canvas, cx, cy, r * 0.92f)
            1, 2 -> {
                drawSun(canvas, cx + r * 0.24f, cy - r * 0.22f, r * 0.56f)
                drawCloud(canvas, cx - r * 0.08f, cy + r * 0.16f, r * 0.78f, Color.WHITE, Color.rgb(218, 228, 242))
            }
            3 -> {
                drawCloud(canvas, cx + r * 0.16f, cy - r * 0.10f, r * 0.62f, Color.rgb(225, 232, 244), Color.rgb(184, 196, 214))
                drawCloud(canvas, cx - r * 0.08f, cy + r * 0.14f, r * 0.74f, Color.WHITE, Color.rgb(208, 218, 232))
            }
            45, 48 -> {
                drawCloud(canvas, cx, cy - r * 0.12f, r * 0.70f, Color.rgb(240, 244, 250), Color.rgb(198, 208, 224))
                val fog = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(220, 225, 235, 248)
                    strokeWidth = (r * 0.12f).coerceAtLeast(2.2f)
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(cx - r * 0.52f, cy + r * 0.34f, cx + r * 0.52f, cy + r * 0.34f, fog)
                canvas.drawLine(cx - r * 0.38f, cy + r * 0.56f, cx + r * 0.44f, cy + r * 0.56f, fog)
            }
            51, 53, 55, 61, 80 -> {
                drawSun(canvas, cx + r * 0.25f, cy - r * 0.26f, r * 0.44f)
                drawCloud(canvas, cx - r * 0.04f, cy + r * 0.02f, r * 0.72f, Color.WHITE, Color.rgb(200, 214, 234))
                drawRainDrops(canvas, cx, cy + r * 0.40f, r * 0.65f, 3)
            }
            63, 65, 81, 82 -> {
                drawCloud(canvas, cx, cy - r * 0.04f, r * 0.76f, Color.rgb(218, 228, 242), Color.rgb(160, 178, 206))
                drawRainDrops(canvas, cx, cy + r * 0.36f, r * 0.72f, 4)
            }
            95, 96, 99 -> {
                drawCloud(canvas, cx, cy - r * 0.10f, r * 0.76f, Color.rgb(198, 208, 226), Color.rgb(122, 138, 168))
                val bolt = Path().apply {
                    moveTo(cx + r * 0.08f, cy + r * 0.16f)
                    lineTo(cx - r * 0.16f, cy + r * 0.48f)
                    lineTo(cx + r * 0.02f, cy + r * 0.48f)
                    lineTo(cx - r * 0.08f, cy + r * 0.80f)
                    lineTo(cx + r * 0.22f, cy + r * 0.40f)
                    lineTo(cx + r * 0.04f, cy + r * 0.40f)
                    close()
                }
                canvas.drawPath(bolt, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 214, 0) })
            }
            else -> {
                drawSun(canvas, cx + r * 0.22f, cy - r * 0.20f, r * 0.50f)
                drawCloud(canvas, cx - r * 0.06f, cy + r * 0.14f, r * 0.74f, Color.WHITE, Color.rgb(212, 224, 238))
            }
        }
    }

    private fun drawSun(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        val coreR = r * 0.54f
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, r * 0.95f,
                Color.argb(120, 255, 210, 64),
                Color.argb(0, 255, 193, 7),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, r * 0.95f, glow)

        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 196, 36)
            strokeWidth = (r * 0.12f).coerceAtLeast(2f)
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            canvas.drawLine(
                cx + (cos(a) * r * 0.68).toFloat(),
                cy + (sin(a) * r * 0.68).toFloat(),
                cx + (cos(a) * r * 0.94).toFloat(),
                cy + (sin(a) * r * 0.94).toFloat(),
                rayPaint
            )
        }

        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - coreR * 0.25f, cy - coreR * 0.25f, coreR * 1.25f,
                Color.rgb(255, 240, 128),
                Color.rgb(255, 160, 0),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, coreR, sunPaint)
    }

    private fun drawCloud(canvas: Canvas, cx: Float, cy: Float, r: Float, topColor: Int, bottomColor: Int) {
        val base = RectF(cx - r * 0.72f, cy - r * 0.02f, cx + r * 0.72f, cy + r * 0.48f)
        val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx, cy - r * 0.50f, cx, cy + r * 0.48f,
                topColor, bottomColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(base, r * 0.28f, r * 0.28f, cloudPaint)
        canvas.drawCircle(cx - r * 0.30f, cy + r * 0.02f, r * 0.32f, cloudPaint)
        canvas.drawCircle(cx + r * 0.05f, cy - r * 0.14f, r * 0.40f, cloudPaint)
        canvas.drawCircle(cx + r * 0.36f, cy + r * 0.06f, r * 0.28f, cloudPaint)
    }

    private fun drawRainDrops(canvas: Canvas, cx: Float, topY: Float, width: Float, count: Int) {
        val dropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 195, 255)
            strokeWidth = (width * 0.10f).coerceAtLeast(2.2f)
            strokeCap = Paint.Cap.ROUND
        }
        val step = if (count <= 1) 0f else width / (count - 1)
        val startX = cx - width * 0.5f
        for (i in 0 until count) {
            val x = startX + i * step
            val yOffset = if (i % 2 == 1) width * 0.12f else 0f
            canvas.drawLine(x, topY + yOffset, x - width * 0.09f, topY + yOffset + width * 0.26f, dropPaint)
        }
    }
}
