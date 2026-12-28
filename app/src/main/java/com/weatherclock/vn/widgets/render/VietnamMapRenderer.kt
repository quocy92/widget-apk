package com.weatherclock.vn.widgets.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface

/**
 * Stylized Vietnam map renderer including Hoàng Sa and Trường Sa archipelagos
 * and a dynamic pin positioned by the user's latitude/longitude.
 */
object VietnamMapRenderer {

    // Normalized mainland polygon roughly spanning lat 8.5..23.4, lon 102.1..109.5
    private val MAINLAND = listOf(
        0.22f to 0.05f, 0.36f to 0.03f, 0.49f to 0.09f, 0.47f to 0.17f,
        0.38f to 0.21f, 0.37f to 0.29f, 0.44f to 0.37f, 0.54f to 0.45f,
        0.58f to 0.55f, 0.59f to 0.66f, 0.51f to 0.76f, 0.43f to 0.82f,
        0.34f to 0.89f, 0.26f to 0.94f, 0.20f to 0.88f, 0.24f to 0.81f,
        0.36f to 0.75f, 0.40f to 0.68f, 0.43f to 0.56f, 0.40f to 0.45f,
        0.31f to 0.37f, 0.22f to 0.28f, 0.16f to 0.18f, 0.11f to 0.12f
    )

    fun draw(
        canvas: Canvas,
        bounds: RectF,
        cityName: String,
        latitude: Double,
        longitude: Double
    ) {
        val w = bounds.width()
        val h = bounds.height()
        val ox = bounds.left
        val oy = bounds.top

        val path = Path()
        MAINLAND.forEachIndexed { idx, (nx, ny) ->
            val x = ox + nx * w
            val y = oy + ny * h
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        // Outer soft glow
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.argb(95, 255, 190, 120)
        }
        canvas.drawPath(path, glow)

        // Crimson-coral gradient fill
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                ox, oy, ox + w, oy + h,
                intArrayOf(
                    Color.rgb(218, 66, 62),
                    Color.rgb(186, 42, 48),
                    Color.rgb(232, 92, 66)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, fill)

        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(235, 255, 232, 200)
        }
        canvas.drawPath(path, border)

        // Phú Quốc & Côn Đảo dots
        val islandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(232, 92, 66) }
        canvas.drawCircle(ox + w * 0.17f, oy + h * 0.84f, w * 0.017f, islandPaint)
        canvas.drawCircle(ox + w * 0.37f, oy + h * 0.90f, w * 0.012f, islandPaint)

        // Quần đảo Hoàng Sa & Trường Sa (centered comfortably inside right side)
        val archipelagoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 215, 130) }
        val hsCx = ox + w * 0.77f
        val hsCy = oy + h * 0.36f
        listOf(-5f to -3f, 4f to -5f, 0f to 3f, 6f to 2f, -3f to 6f).forEach { (dx, dy) ->
            canvas.drawCircle(hsCx + dx, hsCy + dy, 2.5f, archipelagoPaint)
        }
        val tsCx = ox + w * 0.77f
        val tsCy = oy + h * 0.69f
        listOf(-6f to -4f, 2f to -6f, 7f to -1f, -1f to 4f, 5f to 7f, -8f to 4f).forEach { (dx, dy) ->
            canvas.drawCircle(tsCx + dx, tsCy + dy, 2.5f, archipelagoPaint)
        }

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = (w * 0.062f).coerceIn(10f, 18f)
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setShadowLayer(4f, 0f, 1f, Color.argb(180, 0, 0, 0))
        }
        canvas.drawText("QUẦN ĐẢO", hsCx, hsCy - labelPaint.textSize * 0.85f, labelPaint)
        canvas.drawText("HOÀNG SA", hsCx, hsCy + labelPaint.textSize * 1.45f, labelPaint)
        canvas.drawText("QUẦN ĐẢO", tsCx, tsCy - labelPaint.textSize * 0.85f, labelPaint)
        canvas.drawText("TRƯỜNG SA", tsCx, tsCy + labelPaint.textSize * 1.45f, labelPaint)

        // Pin mapped from GPS coordinates onto the shifted mainland
        val latNorm = (1f - ((latitude - 8.4) / (23.4 - 8.4)).toFloat()).coerceIn(0.08f, 0.90f)
        val lonNorm = ((longitude - 102.1) / (110.2 - 102.1)).toFloat().coerceIn(0.18f, 0.65f)
        val pinX = ox + (0.22f + lonNorm * 0.34f) * w
        val pinY = oy + (0.06f + latNorm * 0.82f) * h

        // Pin pulse ring
        val pulse = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(130, 100, 220, 255) }
        canvas.drawCircle(pinX, pinY, 12f, pulse)
        val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(33, 150, 243) }
        canvas.drawCircle(pinX, pinY, 6f, dot)
        val dotCenter = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(pinX, pinY, 2.5f, dotCenter)

        // City pill placed cleanly to the left of the pin so it doesn't cover islands or mainland coast
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = (w * 0.072f).coerceIn(11f, 20f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }
        val shortCity = cityName.take(18)
        val tagH = tagPaint.textSize + 12f
        val tagW = tagPaint.measureText(shortCity) + 18f
        val tagX = (pinX - tagW - 10f).coerceIn(ox, bounds.right - tagW - 6f)
        val tagY = (pinY - tagH / 2f).coerceIn(oy + 4f, bounds.bottom - tagH - 4f)
        val tagRect = RectF(tagX, tagY, tagX + tagW, tagY + tagH)
        val tagBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 22, 34, 62) }
        canvas.drawRoundRect(tagRect, tagH / 2f, tagH / 2f, tagBg)
        canvas.drawText(shortCity, tagRect.left + 9f, tagRect.centerY() + tagPaint.textSize * 0.35f, tagPaint)
    }
}
