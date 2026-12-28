package com.weatherclock.vn.widgets.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.weatherclock.vn.core.AppThemeStyle
import kotlin.math.cos
import kotlin.math.sin

object GlassDrawableRenderer {

    fun drawThemedCard(
        canvas: Canvas,
        rect: RectF,
        radius: Float,
        style: AppThemeStyle,
        opacity: Float = 0.9f
    ) {
        val alphaScale = opacity.coerceIn(0.35f, 1f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
        }

        when (style) {
            AppThemeStyle.TET_2027 -> {
                fillPaint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(
                        withAlpha(Color.rgb(176, 62, 34), alphaScale),
                        withAlpha(Color.rgb(142, 42, 24), alphaScale),
                        withAlpha(Color.rgb(112, 32, 20), alphaScale)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, fillPaint)
                drawTetCorners(canvas, rect, radius)
                borderPaint.strokeWidth = 2.6f
                borderPaint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    Color.argb(210, 255, 224, 150),
                    Color.argb(140, 255, 180, 100),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }

            AppThemeStyle.LIQUID_GLASS_3D -> {
                fillPaint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(
                        withAlpha(Color.rgb(58, 76, 128), alphaScale * 0.88f),
                        withAlpha(Color.rgb(42, 52, 92), alphaScale * 0.82f),
                        withAlpha(Color.rgb(28, 36, 68), alphaScale * 0.88f)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, fillPaint)
                // Inner top glossy sheen
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        rect.left, rect.top, rect.left, rect.top + rect.height() * 0.45f,
                        Color.argb(75, 255, 255, 255),
                        Color.argb(0, 255, 255, 255),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(rect, radius, radius, sheen)
                borderPaint.strokeWidth = 3.2f
                borderPaint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(
                        Color.argb(220, 255, 255, 255),
                        Color.argb(90, 180, 215, 255),
                        Color.argb(190, 195, 220, 255)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }

            AppThemeStyle.LIQUID_GLASS_WEBGL -> {
                fillPaint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(
                        withAlpha(Color.rgb(34, 48, 86), alphaScale * 0.72f),
                        withAlpha(Color.rgb(58, 42, 86), alphaScale * 0.68f),
                        withAlpha(Color.rgb(26, 62, 82), alphaScale * 0.72f)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, fillPaint)
                borderPaint.strokeWidth = 2.4f
                borderPaint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(
                        Color.argb(230, 125, 249, 255),
                        Color.argb(210, 255, 165, 230),
                        Color.argb(220, 255, 240, 160)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }

            AppThemeStyle.LIQUID_GLASS_SLAB -> {
                fillPaint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    withAlpha(Color.rgb(30, 38, 56), alphaScale * 0.74f),
                    withAlpha(Color.rgb(20, 26, 40), alphaScale * 0.78f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, fillPaint)
                // Side edge glowing bars
                val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    strokeWidth = 5f
                    strokeCap = Paint.Cap.ROUND
                    color = Color.argb(210, 225, 240, 255)
                }
                canvas.drawLine(rect.left + 3f, rect.top + radius, rect.left + 3f, rect.bottom - radius, edgePaint)
                canvas.drawLine(rect.right - 3f, rect.top + radius, rect.right - 3f, rect.bottom - radius, edgePaint)
                borderPaint.strokeWidth = 1.6f
                borderPaint.color = Color.argb(120, 255, 255, 255)
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }

            AppThemeStyle.LIQUID_GLASS_CLEAR -> {
                fillPaint.color = Color.argb((alphaScale * 55).toInt(), 255, 255, 255)
                canvas.drawRoundRect(rect, radius, radius, fillPaint)
                borderPaint.strokeWidth = 2.4f
                borderPaint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    Color.argb(220, 255, 255, 255),
                    Color.argb(110, 255, 255, 255),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, radius, radius, borderPaint)
            }
        }
    }

    fun drawSoftInnerPill(canvas: Canvas, rect: RectF, radius: Float, alpha: Int = 52) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(alpha, 255, 255, 255)
        }
        canvas.drawRoundRect(rect, radius, radius, p)
        val b = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
            color = Color.argb(minOf(255, alpha + 45), 255, 255, 255)
        }
        canvas.drawRoundRect(rect, radius, radius, b)
    }

    fun drawBlossom(canvas: Canvas, cx: Float, cy: Float, r: Float, petalColor: Int, centerColor: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = petalColor }
        for (i in 0 until 5) {
            val a = Math.toRadians(i * 72.0 - 90.0)
            val px = cx + (cos(a) * r * 0.62).toFloat()
            val py = cy + (sin(a) * r * 0.62).toFloat()
            canvas.drawCircle(px, py, r * 0.45f, p)
        }
        val cp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = centerColor }
        canvas.drawCircle(cx, cy, r * 0.28f, cp)
    }

    fun drawLantern(canvas: Canvas, cx: Float, topY: Float, size: Float) {
        val cord = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 213, 107)
            strokeWidth = 2f
        }
        canvas.drawLine(cx, topY, cx, topY + size * 0.45f, cord)
        val bodyRect = RectF(cx - size * 0.42f, topY + size * 0.45f, cx + size * 0.42f, topY + size * 1.25f)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, bodyRect.centerY(), size * 0.55f,
                Color.rgb(255, 138, 60),
                Color.rgb(198, 40, 40),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(bodyRect, body)
        val cap = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 202, 40) }
        canvas.drawRect(cx - size * 0.22f, bodyRect.top - 2f, cx + size * 0.22f, bodyRect.top + 4f, cap)
        canvas.drawRect(cx - size * 0.22f, bodyRect.bottom - 4f, cx + size * 0.22f, bodyRect.bottom + 2f, cap)
        // Tassel
        canvas.drawLine(cx, bodyRect.bottom + 2f, cx, bodyRect.bottom + size * 0.42f, cord)
    }

    private fun drawTetCorners(canvas: Canvas, rect: RectF, radius: Float) {
        canvas.save()
        val clip = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
        canvas.clipPath(clip)

        // Subtle peach blossom branches top-right
        val branch = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, 92, 52, 36)
            strokeWidth = 3f
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(rect.right + 10f, rect.top + 18f, rect.right - 135f, rect.top + 54f, branch)
        drawBlossom(canvas, rect.right - 34f, rect.top + 28f, 11f, Color.argb(235, 255, 182, 193), Color.rgb(255, 214, 0))
        drawBlossom(canvas, rect.right - 68f, rect.top + 40f, 9f, Color.argb(225, 255, 200, 210), Color.rgb(255, 214, 0))
        drawBlossom(canvas, rect.right - 102f, rect.top + 48f, 7f, Color.argb(200, 255, 190, 205), Color.rgb(255, 214, 0))

        // Golden apricot blossoms bottom-left
        drawBlossom(canvas, rect.left + 26f, rect.bottom - 24f, 10f, Color.argb(210, 255, 215, 64), Color.rgb(211, 47, 47))
        drawBlossom(canvas, rect.left + 52f, rect.bottom - 14f, 7f, Color.argb(180, 255, 224, 102), Color.rgb(211, 47, 47))
        canvas.restore()
    }

    fun withAlpha(color: Int, factor: Float): Int {
        val a = (255 * factor.coerceIn(0f, 1f)).toInt()
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
