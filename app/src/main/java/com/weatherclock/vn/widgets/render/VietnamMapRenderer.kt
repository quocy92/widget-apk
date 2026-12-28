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
        0.26f to 0.05f, 0.42f to 0.03f, 0.56f to 0.09f, 0.54f to 0.17f,
        0.44f to 0.21f, 0.43f to 0.29f, 0.50f to 0.37f, 0.62f to 0.45f,
        0.66f to 0.55f, 0.67f to 0.66f, 0.59f to 0.76f, 0.50f to 0.82f,
        0.40f to 0.89f, 0.31f to 0.94f, 0.24f to 0.88f, 0.29f to 0.81f,
        0.42f to 0.75f, 0.47f to 0.68f, 0.50f to 0.56f, 0.47f to 0.45f,
        0.37f to 0.37f, 0.27f to 0.28f, 0.20f to 0.18f, 0.14f to 0.12f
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
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = Color.argb(95, 255, 190, 120)
        }
        canvas.drawPath(path, glow)

        // Crimson-coral gradient fill
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                ox, oy, ox + w, oy + h,
                intArrayOf(
                    Color.rgb(214, 62, 58),
                    Color.rgb(186, 42, 48),
                    Color.rgb(228, 88, 62)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, fill)

        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            color = Color.argb(235, 255, 232, 200)
        }
        canvas.drawPath(path, border)

        // Phú Quốc & Côn Đảo dots
        val islandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(228, 88, 62) }
        canvas.drawCircle(ox + w * 0.21f, oy + h * 0.84f, w * 0.018f, islandPaint)
        canvas.drawCircle(ox + w * 0.43f, oy + h * 0.90f, w * 0.013f, islandPaint)

        // Quần đảo Hoàng Sa & Trường Sa
        val archipelagoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 215, 130) }
        val hsCx = ox + w * 0.78f
        val hsCy = oy + h * 0.40f
        listOf(-6f to -4f, 4f to -6f, 0f to 3f, 8f to 2f, -4f to 7f).forEach { (dx, dy) ->
            canvas.drawCircle(hsCx + dx, hsCy + dy, 2.8f, archipelagoPaint)
        }
        val tsCx = ox + w * 0.80f
        val tsCy = oy + h * 0.70f
        listOf(-8f to -5f, 2f to -8f, 9f to -2f, -2f to 4f, 6f to 8f, -10f to 5f).forEach { (dx, dy) ->
            canvas.drawCircle(tsCx + dx, tsCy + dy, 2.8f, archipelagoPaint)
        }

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = (w * 0.068f).coerceAtLeast(11f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(4f, 0f, 1f, Color.argb(180, 0, 0, 0))
        }
        canvas.drawText("QUẦN ĐẢO", hsCx - w * 0.14f, hsCy - 14f, labelPaint)
        canvas.drawText("HOÀNG SA", hsCx - w * 0.14f, hsCy + 20f, labelPaint)
        canvas.drawText("QUẦN ĐẢO", tsCx - w * 0.14f, tsCy - 14f, labelPaint)
        canvas.drawText("TRƯỜNG SA", tsCx - w * 0.15f, tsCy + 22f, labelPaint)

        // Pin mapped from GPS coordinates
        val latNorm = (1f - ((latitude - 8.4) / (23.4 - 8.4)).toFloat()).coerceIn(0.08f, 0.90f)
        val lonNorm = ((longitude - 102.1) / (110.2 - 102.1)).toFloat().coerceIn(0.18f, 0.65f)
        val pinX = ox + (0.28f + lonNorm * 0.36f) * w
        val pinY = oy + (0.06f + latNorm * 0.82f) * h

        // Pin pulse ring
        val pulse = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 100, 220, 255) }
        canvas.drawCircle(pinX, pinY, 13f, pulse)
        val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(33, 150, 243) }
        canvas.drawCircle(pinX, pinY, 6.5f, dot)
        val dotCenter = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(pinX, pinY, 2.8f, dotCenter)

        // City tag pill
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = (w * 0.082f).coerceAtLeast(13f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val shortCity = cityName.take(18)
        val tagW = tagPaint.measureText(shortCity) + 18f
        val tagX = (pinX - tagW / 2f).coerceIn(ox + 2f, bounds.right - tagW - 2f)
        val tagY = (pinY + 14f).coerceAtMost(bounds.bottom - 26f)
        val tagRect = RectF(tagX, tagY, tagX + tagW, tagY + 24f)
        val tagBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(195, 22, 34, 62) }
        canvas.drawRoundRect(tagRect, 12f, 12f, tagBg)
        canvas.drawText(shortCity, tagRect.left + 9f, tagRect.bottom - 6f, tagPaint)
    }
}
