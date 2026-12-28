package com.weatherclock.vn.widgets.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.weatherclock.vn.core.AppPreferences
import com.weatherclock.vn.core.AppThemeStyle
import com.weatherclock.vn.core.EventStore
import com.weatherclock.vn.core.LunarCalendar
import com.weatherclock.vn.core.QrPaymentStore
import com.weatherclock.vn.core.SystemInfoHelper
import com.weatherclock.vn.core.WeatherRepository
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class WidgetKind(
    val title: String,
    val ratioLabel: String,
    val category: String
) {
    SON_THUY("Sơn Thủy Widget", "4×3", "Đồng Hồ"),
    GLASS_3D("Đồng hồ 3D Glass", "4×3", "Đồng Hồ"),
    WEATHER_CLOCK("Đồng hồ Thời Tiết", "4×3", "Đồng Hồ"),
    FUTURE_LUXURY("Future Luxury", "4×3", "Đồng Hồ"),
    TET_CLOCK("Đồng hồ Tết 2027", "4×4", "Đồng Hồ"),
    VN_MAP("Đồng hồ Bản Đồ VN", "4×4", "Đồng Hồ"),
    ROBOT_FUTURE("Robot Future", "4×4", "Robot"),
    COMBINED_CALENDAR("Lịch Tổng Hợp", "4×5", "Lịch Tháng"),
    MONTHLY_CALENDAR("Lịch Tháng", "4×3", "Lịch Tháng"),
    COMPACT_CALENDAR("Lịch Tháng gọn", "3×2", "Lịch Tháng"),
    TODAY_CARD("Ngày Hôm Nay", "2×2", "Lịch Tháng"),
    BATTERY("Pin thiết bị", "2×2", "Pin"),
    SYSTEM("Hệ thống", "2×2", "Hệ thống"),
    COUNTDOWN_SINGLE("Đếm ngược", "2×2", "Đếm ngược"),
    COUNTDOWN_LIST("Đếm ngược - danh sách", "4×2", "Đếm ngược"),
    QR_PAYMENT("Mã QR nhận tiền", "4×2", "Mã QR"),
    PHOTO_2X2("Ảnh Cá Nhân (2×2)", "2×2", "Ảnh Cá Nhân"),
    PHOTO_4X2("Ảnh Cá Nhân (4×2)", "4×2", "Ảnh Cá Nhân"),
    PHOTO_4X4("Ảnh Cá Nhân (4×4)", "4×4", "Ảnh Cá Nhân")
}

object WidgetBitmapRenderer {

    private val FONT_BOLD: Typeface = Typeface.create("sans-serif", Typeface.BOLD)
    private val FONT_MEDIUM: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val FONT_REGULAR: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    private val FONT_SERIF_BOLD: Typeface = Typeface.create("serif", Typeface.BOLD)

    fun render(
        context: Context,
        kind: WidgetKind,
        widthPx: Int = defaultWidth(kind),
        heightPx: Int = defaultHeight(kind),
        cellsWidth: Int = defaultCellsW(kind),
        cellsHeight: Int = defaultCellsH(kind),
        themeOverride: AppThemeStyle? = null
    ): Bitmap {
        val w = widthPx.coerceIn(220, 1100)
        val h = heightPx.coerceIn(180, 1280)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val prefs = AppPreferences(context)
        val style = themeOverride ?: prefs.themeStyle
        val opacity = prefs.widgetOpacity
        val weather = WeatherRepository.getCachedOrDefault(context)
        val today = LocalDate.now()
        val lunar = LunarCalendar.fromSolar(today)
        val now = LocalTime.now()
        val pad = min(w, h) * 0.015f
        val rect = RectF(pad, pad, w - pad, h - pad)

        when (kind) {
            WidgetKind.SON_THUY -> drawSonThuy(canvas, rect, style, weather, today, lunar, now)
            WidgetKind.GLASS_3D -> drawGlass3D(canvas, rect, style, opacity, weather, today, lunar, now)
            WidgetKind.WEATHER_CLOCK -> drawWeatherClock(canvas, rect, style, opacity, weather, today, lunar, now)
            WidgetKind.FUTURE_LUXURY -> drawFutureLuxury(canvas, rect, weather, today, lunar, now)
            WidgetKind.TET_CLOCK -> drawTetResponsive(canvas, rect, cellsHeight, context, weather, today, lunar, now)
            WidgetKind.VN_MAP -> drawVietnamMapClock(canvas, rect, style, opacity, weather, today, lunar, now)
            WidgetKind.ROBOT_FUTURE -> drawRobotFuture(canvas, rect, weather, today, lunar, now)
            WidgetKind.COMBINED_CALENDAR -> drawCombinedCalendar(canvas, rect, style, opacity, context, weather, today, lunar, now)
            WidgetKind.MONTHLY_CALENDAR -> drawMonthlyCalendar(canvas, rect, style, opacity, context, today, lunar, compact = false)
            WidgetKind.COMPACT_CALENDAR -> drawMonthlyCalendar(canvas, rect, style, opacity, context, today, lunar, compact = true)
            WidgetKind.TODAY_CARD -> drawTodayCard(canvas, rect, style, opacity, today, lunar, cellsWidth >= 3)
            WidgetKind.BATTERY -> drawBattery(canvas, rect, style, opacity, context)
            WidgetKind.SYSTEM -> drawSystem(canvas, rect, style, opacity, context)
            WidgetKind.COUNTDOWN_SINGLE -> drawCountdownSingle(canvas, rect, style, opacity, context, today)
            WidgetKind.COUNTDOWN_LIST -> drawCountdownList(canvas, rect, style, opacity, context, today)
            WidgetKind.QR_PAYMENT -> drawQrPayment(canvas, rect, style, opacity, context)
            WidgetKind.PHOTO_2X2 -> drawPhotoWidget(canvas, rect, prefs, now, today, lunar, wide = false, tall = false)
            WidgetKind.PHOTO_4X2 -> drawPhotoWidget(canvas, rect, prefs, now, today, lunar, wide = true, tall = false)
            WidgetKind.PHOTO_4X4 -> drawPhotoWidget(canvas, rect, prefs, now, today, lunar, wide = true, tall = true)
        }
        return bmp
    }

    private fun drawPinIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawCircle(cx, cy - r * 0.25f, r * 0.65f, p)
        val tip = Path().apply {
            moveTo(cx - r * 0.45f, cy)
            lineTo(cx + r * 0.45f, cy)
            lineTo(cx, cy + r * 0.95f)
            close()
        }
        canvas.drawPath(tip, p)
        canvas.drawCircle(cx, cy - r * 0.25f, r * 0.26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.WHITE })
    }

    private fun drawDropletIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val p = Path().apply {
            moveTo(cx, cy - r)
            cubicTo(cx + r * 0.9f, cy, cx + r * 0.85f, cy + r * 0.85f, cx, cy + r)
            cubicTo(cx - r * 0.85f, cy + r * 0.85f, cx - r * 0.9f, cy, cx, cy - r)
            close()
        }
        canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun drawSonThuy(
        canvas: Canvas,
        rect: RectF,
        style: AppThemeStyle,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val u = min(rect.width(), rect.height())
        val radius = u * 0.08f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.rgb(245, 238, 224), Color.rgb(225, 214, 198), Color.rgb(206, 193, 178)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) })
        val m1 = Path().apply {
            moveTo(rect.left, rect.bottom)
            lineTo(rect.left + rect.width() * 0.2f, rect.top + rect.height() * 0.56f)
            lineTo(rect.left + rect.width() * 0.45f, rect.top + rect.height() * 0.72f)
            lineTo(rect.left + rect.width() * 0.72f, rect.top + rect.height() * 0.44f)
            lineTo(rect.right, rect.top + rect.height() * 0.65f)
            lineTo(rect.right, rect.bottom)
            close()
        }
        canvas.drawPath(m1, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(65, 120, 108, 96) })
        val ribbon = Path().apply {
            moveTo(rect.left + rect.width() * 0.45f, rect.top + rect.height() * 0.68f)
            quadTo(rect.centerX() + rect.width() * 0.09f, rect.top + rect.height() * 0.50f, rect.right - 20f, rect.top + rect.height() * 0.64f)
            quadTo(rect.centerX() + rect.width() * 0.14f, rect.top + rect.height() * 0.68f, rect.left + rect.width() * 0.5f, rect.bottom - 24f)
            close()
        }
        canvas.drawPath(ribbon, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(145, 204, 88, 72) })
        canvas.restore()

        // Golden decorative ring on right
        val rightCx = rect.left + rect.width() * 0.62f
        val ringCy = rect.centerY() - rect.height() * 0.01f
        val ringR = min(rect.width() * 0.20f, rect.height() * 0.33f)
        canvas.drawCircle(rightCx, ringCy, ringR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(135, 252, 246, 232) })
        canvas.drawCircle(rightCx, ringCy, ringR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = u * 0.011f; color = Color.rgb(218, 186, 122)
        })

        // Crane silhouette
        val crane = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = 4f
            this.style = Paint.Style.FILL_AND_STROKE
            strokeCap = Paint.Cap.ROUND
        }
        val cp = Path().apply {
            moveTo(rightCx - ringR * 0.22f, ringCy - ringR * 0.10f)
            quadTo(rightCx + ringR * 0.16f, ringCy - ringR * 0.58f, rightCx + ringR * 0.72f, ringCy - ringR * 0.40f)
            quadTo(rightCx + ringR * 0.28f, ringCy - ringR * 0.08f, rightCx + ringR * 0.54f, ringCy + ringR * 0.08f)
            quadTo(rightCx + ringR * 0.08f, ringCy - ringR * 0.02f, rightCx - ringR * 0.22f, ringCy - ringR * 0.10f)
            close()
        }
        canvas.drawPath(cp, crane)

        // Analog clock dial on left
        val dialCx = rect.left + rect.width() * 0.29f
        val dialCy = rect.centerY() - rect.height() * 0.01f
        val dialR = min(rect.width() * 0.21f, rect.height() * 0.34f)
        canvas.drawCircle(dialCx, dialCy, dialR + u * 0.012f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(180, 236, 214, 166) })
        canvas.drawCircle(dialCx, dialCy, dialR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(dialCx, dialCy, dialR, Color.rgb(255, 252, 245), Color.rgb(214, 200, 172), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(dialCx, dialCy, dialR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = u * 0.009f; color = Color.rgb(184, 148, 86)
        })

        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(72, 60, 48); textSize = dialR * 0.25f; textAlign = Paint.Align.CENTER; typeface = FONT_SERIF_BOLD
        }
        canvas.drawText("12", dialCx, dialCy - dialR * 0.64f, numPaint)
        canvas.drawText("6", dialCx, dialCy + dialR * 0.80f, numPaint)
        canvas.drawText("9", dialCx - dialR * 0.72f, dialCy + dialR * 0.09f, numPaint)
        canvas.drawText("3", dialCx + dialR * 0.72f, dialCy + dialR * 0.09f, numPaint)
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(120, 102, 82); strokeWidth = u * 0.005f }
        for (i in 0 until 12) {
            if (i % 3 == 0) continue
            val a = Math.toRadians(i * 30.0)
            canvas.drawLine(
                dialCx + (cos(a) * dialR * 0.80).toFloat(), dialCy + (sin(a) * dialR * 0.80).toFloat(),
                dialCx + (cos(a) * dialR * 0.91).toFloat(), dialCy + (sin(a) * dialR * 0.91).toFloat(),
                tickPaint
            )
        }

        val minAngle = Math.toRadians(now.minute * 6.0 - 90.0)
        val hrAngle = Math.toRadians(((now.hour % 12) + now.minute / 60.0) * 30.0 - 90.0)
        canvas.drawLine(dialCx, dialCy, dialCx + (cos(hrAngle) * dialR * 0.48).toFloat(), dialCy + (sin(hrAngle) * dialR * 0.48).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(52, 42, 34); strokeWidth = dialR * 0.065f; strokeCap = Paint.Cap.ROUND })
        canvas.drawLine(dialCx, dialCy, dialCx + (cos(minAngle) * dialR * 0.70).toFloat(), dialCy + (sin(minAngle) * dialR * 0.70).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(82, 66, 52); strokeWidth = dialR * 0.042f; strokeCap = Paint.Cap.ROUND })
        canvas.drawCircle(dialCx, dialCy, dialR * 0.06f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(184, 72, 56) })

        // Digital pill
        val pillW = u * 0.28f
        val pillH = u * 0.11f
        val pill = RectF(rightCx - pillW / 2f, ringCy + ringR * 0.12f, rightCx + pillW / 2f, ringCy + ringR * 0.12f + pillH)
        canvas.drawRoundRect(pill, pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(196, 86, 68) })
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            pill.centerX(), pill.centerY() + pillH * 0.22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = pillH * 0.62f; textAlign = Paint.Align.CENTER; typeface = FONT_BOLD }
        )

        // Header city & weather
        val darkText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 52, 40); textSize = u * 0.05f; typeface = FONT_MEDIUM }
        drawPinIcon(canvas, rect.left + u * 0.068f, rect.top + u * 0.072f, u * 0.02f, Color.rgb(196, 72, 56))
        canvas.drawText(weather.cityName, rect.left + u * 0.105f, rect.top + u * 0.088f, darkText)
        canvas.drawText(
            "${weather.currentTemp}°", rect.right - u * 0.06f, rect.top + u * 0.145f,
            Paint(darkText).apply { textSize = u * 0.12f; textAlign = Paint.Align.RIGHT; typeface = FONT_BOLD }
        )
        canvas.drawText(
            weather.conditionText, rect.right - u * 0.06f, rect.top + u * 0.20f,
            Paint(darkText).apply { textSize = u * 0.044f; typeface = FONT_REGULAR; textAlign = Paint.Align.RIGHT }
        )

        val footerDay = "${LunarCalendar.dayOfWeekVietnamese(today).lowercase().replaceFirstChar { it.uppercase() }}, " +
            today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        canvas.drawText(footerDay, rect.left + u * 0.055f, rect.bottom - u * 0.105f, Paint(darkText).apply { textSize = u * 0.047f; typeface = FONT_BOLD })
        canvas.drawText(
            "Âm lịch ${lunar.day}/${lunar.month} năm ${lunar.yearCanChi}",
            rect.left + u * 0.055f, rect.bottom - u * 0.05f,
            Paint(darkText).apply { textSize = u * 0.041f; typeface = FONT_REGULAR }
        )
        canvas.drawText(
            "Cao ${weather.maxTemp}° · Thấp ${weather.minTemp}°",
            rect.right - u * 0.055f, rect.bottom - u * 0.05f,
            Paint(darkText).apply { textSize = u * 0.041f; typeface = FONT_REGULAR; textAlign = Paint.Align.RIGHT }
        )

        canvas.drawRoundRect(rect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 3f
            color = if (style == AppThemeStyle.TET_2027) Color.argb(210, 218, 178, 108) else Color.argb(210, 255, 255, 255)
        })
    }

    private fun drawGlass3D(
        canvas: Canvas,
        rect: RectF,
        style: AppThemeStyle,
        opacity: Float,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val u = min(rect.width(), rect.height())
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.075f, style, opacity)
        val cx = rect.centerX()
        val gap = rect.width() * 0.02f
        val cardW = rect.width() * 0.41f
        val cardH = rect.height() * 0.56f
        val cardTop = rect.top + rect.height() * 0.13f

        val hourRect = RectF(cx - cardW - gap, cardTop, cx - gap, cardTop + cardH)
        val minRect = RectF(cx + gap, cardTop, cx + cardW + gap, cardTop + cardH)

        listOf(
            hourRect to String.format("%02d", now.hour) to "Giờ",
            minRect to String.format("%02d", now.minute) to "Phút"
        ).forEach { (pair, label) ->
            val (cr, value) = pair
            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cr.left, cr.top, cr.left, cr.bottom,
                    intArrayOf(Color.rgb(92, 92, 104), Color.rgb(68, 70, 82), Color.rgb(52, 54, 66)),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(cr, u * 0.06f, u * 0.06f, cardPaint)
            canvas.drawRoundRect(cr, u * 0.06f, u * 0.06f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE; strokeWidth = 2.5f; color = Color.argb(170, 255, 255, 255)
            })
            canvas.drawLine(cr.left + 8f, cr.centerY(), cr.right - 8f, cr.centerY(), Paint().apply {
                color = Color.argb(150, 0, 0, 0); strokeWidth = 3f
            })
            canvas.drawText(
                value, cr.centerX(), cr.centerY() + cardH * 0.22f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE; textSize = min(cardH * 0.68f, cardW * 0.68f); textAlign = Paint.Align.CENTER; typeface = FONT_BOLD
                }
            )
            canvas.drawText(
                label, cr.centerX(), cr.bottom - cardH * 0.06f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 240, 240, 255); textSize = u * 0.042f; textAlign = Paint.Align.CENTER; typeface = FONT_MEDIUM }
            )
        }

        val bottomY = rect.bottom - u * 0.08f
        val leftInfo = "${LunarCalendar.dayOfWeekVietnamese(today).lowercase().replaceFirstChar { it.uppercase() }}, ${today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}"
        val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = u * 0.046f; typeface = FONT_BOLD }
        canvas.drawText(leftInfo, rect.left + u * 0.065f, bottomY - u * 0.025f, infoPaint)
        canvas.drawText(
            "Âm lịch ${lunar.day}/${lunar.month} · ${lunar.yearCanChi}",
            rect.left + u * 0.065f, bottomY + u * 0.032f,
            Paint(infoPaint).apply { textSize = u * 0.039f; typeface = FONT_REGULAR }
        )
        drawPinIcon(canvas, rect.right - u * 0.065f - infoPaint.measureText(weather.cityName) - u * 0.03f, bottomY - u * 0.04f, u * 0.017f, Color.rgb(255, 138, 128))
        canvas.drawText(
            weather.cityName, rect.right - u * 0.065f, bottomY - u * 0.025f,
            Paint(infoPaint).apply { textSize = u * 0.042f; textAlign = Paint.Align.RIGHT }
        )
        val wText = "${weather.currentTemp}° ${weather.conditionText}"
        val wPaint = Paint(infoPaint).apply { textSize = u * 0.048f; textAlign = Paint.Align.RIGHT }
        canvas.drawText(wText, rect.right - u * 0.065f, bottomY + u * 0.034f, wPaint)
        WeatherIconRenderer.draw(
            canvas,
            rect.right - u * 0.065f - wPaint.measureText(wText) - u * 0.042f,
            bottomY + u * 0.018f,
            u * 0.065f,
            weather.weatherCode
        )
    }

    private fun drawWeatherClock(
        canvas: Canvas,
        rect: RectF,
        style: AppThemeStyle,
        opacity: Float,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val u = min(rect.width(), rect.height())
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.075f, style, opacity)
        val pad = u * 0.055f

        val calRect = RectF(rect.left + pad, rect.top + pad, rect.left + rect.width() * 0.30f, rect.top + rect.height() * 0.67f)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, calRect, u * 0.05f, 62)

        val headBar = RectF(calRect.left, calRect.top, calRect.right, calRect.top + calRect.height() * 0.19f)
        canvas.drawRoundRect(headBar, u * 0.045f, u * 0.045f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(214, 72, 42) })
        canvas.drawText(
            "THÁNG ${today.monthValue}", headBar.centerX(), headBar.centerY() + headBar.height() * 0.22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = headBar.height() * 0.44f; textAlign = Paint.Align.CENTER; typeface = FONT_BOLD }
        )
        canvas.drawText(
            "${today.dayOfMonth}", calRect.centerX(), calRect.centerY() + calRect.height() * 0.11f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = min(calRect.width() * 0.56f, calRect.height() * 0.38f); textAlign = Paint.Align.CENTER; typeface = FONT_BOLD }
        )
        canvas.drawText(
            LunarCalendar.dayOfWeekVietnamese(today).lowercase().replaceFirstChar { it.uppercase() },
            calRect.centerX(), calRect.bottom - calRect.height() * 0.15f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = u * 0.044f; textAlign = Paint.Align.CENTER; typeface = FONT_BOLD }
        )
        canvas.drawText(
            lunar.solarTerm, calRect.centerX(), calRect.bottom - calRect.height() * 0.05f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 224, 130); textSize = u * 0.036f; textAlign = Paint.Align.CENTER; typeface = FONT_MEDIUM }
        )

        val rx = calRect.right + pad
        drawPinIcon(canvas, rx + u * 0.015f, rect.top + pad + u * 0.025f, u * 0.018f, Color.rgb(255, 138, 128))
        canvas.drawText(
            weather.cityName, rx + u * 0.048f, rect.top + pad + u * 0.042f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = u * 0.048f; typeface = FONT_BOLD }
        )
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")), rx, rect.top + rect.height() * 0.41f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = min(rect.width() * 0.18f, rect.height() * 0.28f); typeface = FONT_BOLD }
        )
        canvas.drawText(
            "${lunar.day} tháng ${lunar.month} ÂL · ${lunar.yearCanChi}",
            rx, rect.top + rect.height() * 0.505f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(235, 255, 240, 210); textSize = u * 0.045f; typeface = FONT_REGULAR }
        )
        WeatherIconRenderer.draw(canvas, rx + u * 0.045f, rect.top + rect.height() * 0.595f, u * 0.09f, weather.weatherCode)
        canvas.drawText(
            "${weather.currentTemp}°   ${weather.maxTemp}° / ${weather.minTemp}°",
            rx + u * 0.11f, rect.top + rect.height() * 0.62f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = u * 0.072f; typeface = FONT_BOLD }
        )

        // 7-day forecast strip with vector icons (NO emoji tofu!)
        val stripH = rect.height() * 0.20f
        val stripRect = RectF(rect.left + pad, rect.bottom - pad - stripH, rect.right - pad, rect.bottom - pad)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, stripRect, u * 0.046f, 44)
        val colW = stripRect.width() / 7f
        weather.daily.take(7).forEachIndexed { i, day ->
            val cx = stripRect.left + colW * i + colW / 2f
            canvas.drawText(
                LunarCalendar.dayOfWeekShort(day.date), cx, stripRect.top + stripRect.height() * 0.34f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (i == 0) Color.rgb(255, 214, 102) else Color.WHITE
                    textSize = u * 0.042f; textAlign = Paint.Align.CENTER; typeface = FONT_BOLD
                }
            )
            WeatherIconRenderer.draw(canvas, cx, stripRect.top + stripRect.height() * 0.68f, min(colW * 0.65f, stripRect.height() * 0.50f), day.weatherCode)
        }
    }

    private fun drawFutureLuxury(
        canvas: Canvas,
        rect: RectF,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val u = min(rect.width(), rect.height())
        val radius = u * 0.08f
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.rgb(12, 34, 78), Color.rgb(20, 62, 128), Color.rgb(10, 26, 56)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radius, radius, bg)
        canvas.drawRoundRect(rect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = u * 0.011f
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, Color.rgb(255, 215, 110), Color.rgb(110, 195, 255), Shader.TileMode.CLAMP)
        })

        // Luxury analog watch face — PERFECT circle guaranteed!
        val cx = rect.left + rect.width() * 0.28f
        val cy = rect.centerY()
        val r = min(rect.width() * 0.22f, rect.height() * 0.39f)
        // Outer metallic halo
        canvas.drawCircle(cx, cy, r + u * 0.015f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = u * 0.008f; color = Color.argb(120, 120, 200, 255)
        })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r, Color.rgb(42, 82, 148), Color.rgb(10, 22, 46), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = r * 0.048f; color = Color.rgb(245, 200, 100)
        })
        canvas.drawCircle(cx, cy, r * 0.90f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 1.5f; color = Color.argb(90, 255, 224, 150)
        })

        // 12 luxury tick marks
        for (i in 0 until 12) {
            val a = Math.toRadians(i * 30.0)
            val isMajor = i % 3 == 0
            val inner = if (isMajor) r * 0.72f else r * 0.80f
            val outer = r * 0.89f
            canvas.drawLine(
                cx + (cos(a) * inner).toFloat(), cy + (sin(a) * inner).toFloat(),
                cx + (cos(a) * outer).toFloat(), cy + (sin(a) * outer).toFloat(),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (isMajor) Color.rgb(255, 222, 130) else Color.argb(180, 210, 228, 255)
                    strokeWidth = if (isMajor) r * 0.032f else r * 0.016f
                    strokeCap = Paint.Cap.ROUND
                }
            )
        }
        val dialNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 234, 168); textSize = r * 0.20f; textAlign = Paint.Align.CENTER; typeface = FONT_SERIF_BOLD
        }
        canvas.drawText("12", cx, cy - r * 0.50f, dialNumPaint)
        canvas.drawText("6", cx, cy + r * 0.65f, dialNumPaint)
        canvas.drawText("9", cx - r * 0.56f, cy + r * 0.07f, dialNumPaint)
        canvas.drawText("3", cx + r * 0.56f, cy + r * 0.07f, dialNumPaint)

        val minA = Math.toRadians(now.minute * 6.0 - 90.0)
        val hrA = Math.toRadians(((now.hour % 12) + now.minute / 60.0) * 30.0 - 90.0)
        canvas.drawLine(cx, cy, cx + (cos(hrA) * r * 0.45).toFloat(), cy + (sin(hrA) * r * 0.45).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 218, 122); strokeWidth = r * 0.052f; strokeCap = Paint.Cap.ROUND })
        canvas.drawLine(cx, cy, cx + (cos(minA) * r * 0.68).toFloat(), cy + (sin(minA) * r * 0.68).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; strokeWidth = r * 0.034f; strokeCap = Paint.Cap.ROUND })
        canvas.drawCircle(cx, cy, r * 0.058f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 215, 110) })

        val rx = rect.left + rect.width() * 0.55f
        canvas.drawText(
            "${weather.currentTemp}°C", rx, rect.top + rect.height() * 0.25f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 224, 130); textSize = u * 0.14f; typeface = FONT_BOLD }
        )
        WeatherIconRenderer.draw(canvas, rx + u * 0.036f, rect.top + rect.height() * 0.34f, u * 0.078f, weather.weatherCode)
        canvas.drawText(
            weather.conditionText, rx + u * 0.095f, rect.top + rect.height() * 0.36f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = u * 0.052f; typeface = FONT_MEDIUM }
        )
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")), rx, rect.top + rect.height() * 0.60f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = u * 0.16f; typeface = FONT_BOLD }
        )
        canvas.drawText(
            "${today.dayOfMonth}/${today.monthValue}/${today.year}  ·  ${lunar.day}/${lunar.month} ÂL",
            rx, rect.bottom - rect.height() * 0.12f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(185, 225, 255); textSize = u * 0.046f; typeface = FONT_MEDIUM }
        )
    }

    private fun drawTetResponsive(
        canvas: Canvas,
        rect: RectF,
        cellsHeight: Int,
        context: Context,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val w = rect.width()
        val h = rect.height()
        val pad = w * 0.038f
        GlassDrawableRenderer.drawThemedCard(canvas, rect, min(w, h) * 0.065f, AppThemeStyle.TET_2027, 0.96f)
        GlassDrawableRenderer.drawLantern(canvas, rect.right - pad * 1.15f, rect.top + 8f, w * 0.048f)

        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = FONT_BOLD }
        val creamText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 238, 200); typeface = FONT_MEDIUM }

        // Top section (scales smoothly from width!)
        val topH = min(h * if (cellsHeight <= 2) 0.90f else 0.25f, w * 0.34f)
        drawPinIcon(canvas, rect.left + pad + w * 0.015f, rect.top + pad * 0.9f, w * 0.014f, Color.rgb(255, 198, 128))
        canvas.drawText(weather.cityName, rect.left + pad + w * 0.042f, rect.top + pad * 1.05f, Paint(creamText).apply { textSize = w * 0.033f })
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            rect.left + pad, rect.top + topH * 0.56f,
            Paint(whiteBold).apply { textSize = min(w * 0.145f, topH * 0.44f) }
        )
        canvas.drawText(
            "${LunarCalendar.dayOfWeekShort(today)}, ${today.dayOfMonth} tháng ${today.monthValue}",
            rect.left + pad, rect.top + topH * 0.74f,
            Paint(creamText).apply { textSize = w * 0.034f }
        )
        val lunarPill = RectF(rect.left + pad, rect.top + topH * 0.80f, rect.left + pad + w * 0.22f, rect.top + topH * 0.97f)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, lunarPill, lunarPill.height() / 2f, 58)
        canvas.drawText(
            "${lunar.day}/${lunar.month} ÂL", lunarPill.centerX(), lunarPill.centerY() + lunarPill.height() * 0.24f,
            Paint(whiteBold).apply { textSize = w * 0.032f; textAlign = Paint.Align.CENTER }
        )

        // Right weather summary with vector icon
        WeatherIconRenderer.draw(canvas, rect.right - pad - w * 0.08f, rect.top + topH * 0.46f, min(w * 0.12f, topH * 0.44f), weather.weatherCode)
        val infoRight = rect.right - pad - w * 0.17f
        canvas.drawText("${weather.currentTemp}°C", infoRight, rect.top + topH * 0.48f, Paint(whiteBold).apply { textSize = w * 0.082f; textAlign = Paint.Align.RIGHT })
        canvas.drawText(weather.conditionText, infoRight, rect.top + topH * 0.65f, Paint(creamText).apply { textSize = w * 0.031f; textAlign = Paint.Align.RIGHT })
        canvas.drawText(
            "Thấp ${weather.minTemp}° · Cao ${weather.maxTemp}°",
            rect.right - pad, rect.top + topH * 0.82f, Paint(creamText).apply { textSize = w * 0.028f; textAlign = Paint.Align.RIGHT }
        )
        val aqiStr = "${weather.rainProbability}%  AQI ${weather.aqi}"
        val aqiPaint = Paint(creamText).apply { textSize = w * 0.029f; textAlign = Paint.Align.RIGHT }
        canvas.drawText(aqiStr, rect.right - pad, rect.top + topH * 0.96f, aqiPaint)
        drawDropletIcon(canvas, rect.right - pad - aqiPaint.measureText(aqiStr) - w * 0.02f, rect.top + topH * 0.93f, w * 0.011f, Color.rgb(100, 195, 255))

        var nextY = rect.top + topH + h * 0.024f

        // 4x3+: 7-day week strip
        if (cellsHeight >= 3 && rect.bottom - nextY > h * 0.12f) {
            val weekH = min(w * 0.155f, (rect.bottom - nextY) * 0.22f)
            val weekRect = RectF(rect.left + pad, nextY, rect.right - pad, nextY + weekH)
            GlassDrawableRenderer.drawSoftInnerPill(canvas, weekRect, weekH * 0.22f, 42)
            val monday = today.with(DayOfWeek.MONDAY)
            val colW = weekRect.width() / 7f
            for (i in 0 until 7) {
                val d = monday.plusDays(i.toLong())
                val ld = LunarCalendar.fromSolar(d)
                val cx = weekRect.left + colW * i + colW / 2f
                if (d == today) {
                    val hi = RectF(weekRect.left + colW * i + 4f, weekRect.top + 4f, weekRect.left + colW * (i + 1) - 4f, weekRect.bottom - 4f)
                    canvas.drawRoundRect(hi, weekH * 0.16f, weekH * 0.16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(228, 128, 48) })
                }
                canvas.drawText(LunarCalendar.dayOfWeekShort(d), cx, weekRect.top + weekH * 0.30f, Paint(creamText).apply { textSize = weekH * 0.20f; textAlign = Paint.Align.CENTER })
                canvas.drawText("${d.dayOfMonth}", cx, weekRect.top + weekH * 0.63f, Paint(whiteBold).apply { textSize = weekH * 0.28f; textAlign = Paint.Align.CENTER })
                canvas.drawText(ld.shortLabel, cx, weekRect.bottom - weekH * 0.12f, Paint(creamText).apply { textSize = weekH * 0.17f; textAlign = Paint.Align.CENTER })
            }
            nextY = weekRect.bottom + h * 0.022f
        }

        // 4x4+: Golden 2027 clock badge + Tết countdowns
        if (cellsHeight >= 4 && rect.bottom - nextY > h * 0.18f) {
            val upcoming = EventStore(context).getUpcomingEvents(if (cellsHeight >= 5) 4 else 2, today)
            val goldSize = min(w * 0.145f, h * 0.11f)
            val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(rect.left, nextY, rect.left, nextY + goldSize * 1.2f, Color.rgb(255, 240, 145), Color.rgb(230, 148, 32), Shader.TileMode.CLAMP)
                textSize = goldSize; typeface = FONT_BOLD
            }
            if (cellsHeight >= 5) {
                val heroCy = nextY + goldSize * 0.52f
                val clockR = goldSize * 0.42f
                canvas.drawText("2", rect.centerX() - clockR * 2.75f, heroCy + goldSize * 0.34f, Paint(goldPaint).apply { textAlign = Paint.Align.CENTER })
                val cCx = rect.centerX() - clockR * 0.95f
                canvas.drawCircle(cCx, heroCy, clockR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(200, 38, 38) })
                canvas.drawCircle(cCx, heroCy, clockR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.style = Paint.Style.STROKE; strokeWidth = clockR * 0.12f; color = Color.rgb(255, 214, 90)
                })
                canvas.drawLine(cCx, heroCy, cCx, heroCy - clockR * 0.56f, Paint(whiteBold).apply { strokeWidth = clockR * 0.10f; strokeCap = Paint.Cap.ROUND })
                canvas.drawLine(cCx, heroCy, cCx + clockR * 0.46f, heroCy + clockR * 0.18f, Paint(whiteBold).apply { strokeWidth = clockR * 0.08f; strokeCap = Paint.Cap.ROUND })
                canvas.drawText("27", rect.centerX() + clockR * 1.25f, heroCy + goldSize * 0.34f, Paint(goldPaint).apply { textAlign = Paint.Align.CENTER })

                val bannerH = w * 0.068f
                val bannerW = w * 0.54f
                val banner = RectF(rect.centerX() - bannerW / 2f, heroCy + clockR + h * 0.016f, rect.centerX() + bannerW / 2f, heroCy + clockR + h * 0.016f + bannerH)
                canvas.drawRoundRect(banner, bannerH / 2f, bannerH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(198, 42, 34) })
                canvas.drawText("Chúc Mừng Năm Mới", banner.centerX(), banner.centerY() + bannerH * 0.22f,
                    Paint(whiteBold).apply { textSize = bannerH * 0.52f; textAlign = Paint.Align.CENTER; color = Color.rgb(255, 232, 160) })
                nextY = banner.bottom + h * 0.02f

                val rowH = min(w * 0.068f, (rect.bottom - nextY) * 0.14f)
                val listRect = RectF(rect.left + pad, nextY, rect.right - pad, nextY + upcoming.size * rowH + 14f)
                GlassDrawableRenderer.drawSoftInnerPill(canvas, listRect, w * 0.03f, 40)
                upcoming.forEachIndexed { idx, (event, solarDate) ->
                    val ry = listRect.top + rowH * 0.72f + idx * rowH
                    val dLeft = ChronoUnit.DAYS.between(today, solarDate)
                    canvas.drawText("• ${event.title}", listRect.left + w * 0.03f, ry, Paint(whiteBold).apply { textSize = rowH * 0.44f })
                    val rightLabel = if (dLeft <= 0) "Hôm nay" else "${LunarCalendar.dayOfWeekShort(solarDate)} ${solarDate.dayOfMonth}/${solarDate.monthValue} (còn $dLeft ngày)"
                    canvas.drawText(rightLabel, listRect.right - w * 0.03f, ry, Paint(creamText).apply { textSize = rowH * 0.40f; textAlign = Paint.Align.RIGHT })
                }
                nextY = listRect.bottom + h * 0.02f
            } else {
                canvas.drawText("20", rect.left + pad, nextY + goldSize * 0.9f, goldPaint)
                canvas.drawText("27", rect.left + pad, nextY + goldSize * 1.75f, goldPaint)
                val box = RectF(rect.left + w * 0.42f, nextY + 6f, rect.right - pad, nextY + goldSize * 1.85f)
                GlassDrawableRenderer.drawSoftInnerPill(canvas, box, w * 0.03f, 42)
                upcoming.take(2).forEachIndexed { idx, (event, solarDate) ->
                    val ry = box.top + box.height() * (0.34f + idx * 0.46f)
                    val dLeft = ChronoUnit.DAYS.between(today, solarDate)
                    canvas.drawText(event.title, box.left + w * 0.03f, ry, Paint(whiteBold).apply { textSize = w * 0.038f })
                    canvas.drawText("${LunarCalendar.dayOfWeekShort(solarDate)} ${solarDate.dayOfMonth}/${solarDate.monthValue} · còn $dLeft ngày",
                        box.left + w * 0.03f, ry + w * 0.042f, Paint(creamText).apply { textSize = w * 0.030f })
                }
                nextY = box.bottom + h * 0.02f
            }
        }

        // 4x6+: 4-day weather forecast cards with crisp vector icons (NO overlap!)
        val availForecastH = rect.bottom - nextY - pad * 0.7f
        if (cellsHeight >= 6 && availForecastH >= w * 0.17f) {
            val days = weather.daily.take(4)
            val gap = w * 0.022f
            val cardW = (rect.width() - pad * 2f - gap * (days.size - 1)) / days.size
            val cardH = min(availForecastH, w * 0.24f)
            days.forEachIndexed { i, day ->
                val l = rect.left + pad + i * (cardW + gap)
                val cr = RectF(l, nextY, l + cardW, nextY + cardH)
                GlassDrawableRenderer.drawSoftInnerPill(canvas, cr, cardW * 0.16f, 44)
                val lbl = if (i == 0) "Nay" else LunarCalendar.dayOfWeekShort(day.date)
                canvas.drawText(lbl, cr.centerX(), cr.top + cardH * 0.22f, Paint(whiteBold).apply { textSize = cardH * 0.155f; textAlign = Paint.Align.CENTER })
                WeatherIconRenderer.draw(canvas, cr.centerX(), cr.top + cardH * 0.48f, min(cardW * 0.42f, cardH * 0.34f), day.weatherCode)
                canvas.drawText("${day.minTemp}°–${day.maxTemp}°", cr.centerX(), cr.bottom - cardH * 0.21f, Paint(creamText).apply { textSize = cardH * 0.14f; textAlign = Paint.Align.CENTER })
                val rainStr = "${day.rainProbability}%"
                val rainPaint = Paint(creamText).apply { textSize = cardH * 0.125f; textAlign = Paint.Align.CENTER }
                canvas.drawText(rainStr, cr.centerX() + cardW * 0.05f, cr.bottom - cardH * 0.06f, rainPaint)
                drawDropletIcon(canvas, cr.centerX() - rainPaint.measureText(rainStr) / 2f - cardW * 0.03f, cr.bottom - cardH * 0.10f, cardH * 0.04f, Color.rgb(100, 195, 255))
            }
        }
    }

    private fun drawVietnamMapClock(
        canvas: Canvas,
        rect: RectF,
        style: AppThemeStyle,
        opacity: Float,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val u = min(rect.width(), rect.height())
        val pad = u * 0.048f
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.07f, style, opacity)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = FONT_BOLD }

        drawPinIcon(canvas, rect.centerX() + rect.width() * 0.05f, rect.top + pad * 1.6f, u * 0.017f, Color.rgb(255, 138, 128))
        canvas.drawText(weather.cityName, rect.centerX() + rect.width() * 0.085f, rect.top + pad * 1.8f, Paint(whiteBold).apply { textSize = u * 0.04f })

        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            rect.left + pad, rect.top + rect.height() * 0.39f,
            Paint(whiteBold).apply { textSize = min(rect.width() * 0.19f, rect.height() * 0.24f) }
        )

        val dayY = rect.top + rect.height() * 0.59f
        val bigDayPaint = Paint(whiteBold).apply { color = Color.rgb(255, 198, 72); textSize = u * 0.145f }
        canvas.drawText("${today.dayOfMonth}", rect.left + pad, dayY, bigDayPaint)
        val dateTextX = rect.left + pad + bigDayPaint.measureText("${today.dayOfMonth}") + u * 0.03f
        canvas.drawText(
            LunarCalendar.dayOfWeekVietnamese(today).lowercase().replaceFirstChar { it.uppercase() },
            dateTextX, dayY - u * 0.08f, Paint(whiteBold).apply { textSize = u * 0.044f }
        )
        canvas.drawText(
            "T${today.monthValue}/${today.year}",
            dateTextX, dayY - u * 0.032f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 240, 255); textSize = u * 0.038f; typeface = FONT_REGULAR }
        )
        canvas.drawText(
            "ÂL: ${lunar.day}/${lunar.month} · ${lunar.yearCanChi}",
            dateTextX, dayY + u * 0.014f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 232, 175); textSize = u * 0.034f; typeface = FONT_MEDIUM }
        )

        // Vietnam Map with generous right margin so Hoàng Sa / Trường Sa never clip
        val barH = rect.height() * 0.18f
        val mapRect = RectF(rect.left + rect.width() * 0.52f, rect.top + rect.height() * 0.11f, rect.right - pad * 0.8f, rect.bottom - barH - pad * 1.4f)
        VietnamMapRenderer.draw(canvas, mapRect, weather.cityName, weather.latitude, weather.longitude)

        // Bottom weather strip
        val bar = RectF(rect.left + pad, rect.bottom - barH - pad * 0.8f, rect.right - pad, rect.bottom - pad * 0.8f)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, bar, barH * 0.28f, 52)
        WeatherIconRenderer.draw(canvas, bar.left + barH * 0.48f, bar.centerY(), barH * 0.62f, weather.weatherCode)
        canvas.drawText(
            "${weather.currentTemp}°",
            bar.left + barH * 0.90f, bar.centerY() + barH * 0.19f, Paint(whiteBold).apply { textSize = barH * 0.48f }
        )
        val descX = bar.left + bar.width() * 0.27f
        canvas.drawText(weather.conditionText, descX, bar.top + barH * 0.40f, Paint(whiteBold).apply { textSize = barH * 0.24f })
        canvas.drawText(
            "${weather.maxTemp}°/${weather.minTemp}° · ẩm ${weather.humidity}%",
            descX, bar.top + barH * 0.72f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 242, 255); textSize = barH * 0.20f; typeface = FONT_REGULAR }
        )
        val slots = listOf("Sáng", "Trưa", "Chiều")
        slots.forEachIndexed { idx, label ->
            val sx = bar.right - bar.width() * (0.31f - idx * 0.12f)
            val hTemp = weather.hourly.getOrNull(idx * 4)?.temperature ?: weather.currentTemp
            canvas.drawText(label, sx, bar.top + barH * 0.36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = barH * 0.19f; textAlign = Paint.Align.CENTER; typeface = FONT_MEDIUM })
            canvas.drawText("${hTemp}°", sx, bar.bottom - barH * 0.20f, Paint(whiteBold).apply { textSize = barH * 0.27f; textAlign = Paint.Align.CENTER })
        }
    }

    private fun drawRobotFuture(
        canvas: Canvas,
        rect: RectF,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val u = min(rect.width(), rect.height())
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.rgb(8, 18, 42), Color.rgb(18, 36, 78), Color.rgb(10, 14, 34)), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(rect, u * 0.07f, u * 0.07f, bg)
        canvas.drawRoundRect(rect, u * 0.07f, u * 0.07f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 5f
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, Color.rgb(0, 229, 255), Color.rgb(255, 64, 129), Shader.TileMode.CLAMP)
        })
        val neon = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(0, 229, 255); strokeWidth = 4f; this.style = Paint.Style.STROKE; alpha = 85 }
        canvas.drawRect(rect.left + u * 0.07f, rect.top + u * 0.08f, rect.right - u * 0.07f, rect.bottom - u * 0.08f, neon)

        val clockBox = RectF(rect.centerX() - rect.width() * 0.34f, rect.centerY() - rect.height() * 0.16f, rect.centerX() + rect.width() * 0.34f, rect.centerY() + rect.height() * 0.14f)
        canvas.drawRoundRect(clockBox, u * 0.05f, u * 0.05f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(185, 8, 28, 68) })
        canvas.drawRoundRect(clockBox, u * 0.05f, u * 0.05f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.rgb(0, 229, 255) })
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            clockBox.centerX(), clockBox.centerY() + clockBox.height() * 0.24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = min(clockBox.width() * 0.30f, clockBox.height() * 0.68f); textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
        )
        canvas.drawText(
            "ROBOT FUTURE · ${weather.cityName.uppercase()}",
            rect.centerX(), rect.top + rect.height() * 0.20f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(0, 229, 255); textSize = u * 0.038f; textAlign = Paint.Align.CENTER; typeface = FONT_BOLD }
        )
        canvas.drawText(
            "${today.dayOfMonth}/${today.monthValue}/${today.year}  |  ÂL ${lunar.day}/${lunar.month}  |  ${weather.currentTemp}°C ${weather.conditionText}",
            rect.centerX(), rect.bottom - rect.height() * 0.16f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 200, 100); textSize = u * 0.036f; textAlign = Paint.Align.CENTER; typeface = FONT_MEDIUM }
        )
    }

    private fun drawCombinedCalendar(
        canvas: Canvas,
        rect: RectF,
        style: AppThemeStyle,
        opacity: Float,
        context: Context,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val u = min(rect.width(), rect.height())
        val pad = u * 0.048f
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.068f, style, opacity)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = FONT_BOLD }
        WeatherIconRenderer.draw(canvas, rect.left + pad + u * 0.036f, rect.top + pad + u * 0.04f, u * 0.075f, weather.weatherCode)
        canvas.drawText(
            "${weather.currentTemp}°C  ${weather.conditionText}",
            rect.left + pad + u * 0.092f, rect.top + pad + u * 0.055f, Paint(whiteBold).apply { textSize = u * 0.044f }
        )
        canvas.drawText(
            "${weather.cityName} · ${weather.maxTemp}°/${weather.minTemp}°",
            rect.left + pad, rect.top + pad + u * 0.115f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 240, 255); textSize = u * 0.034f; typeface = FONT_REGULAR }
        )
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            rect.right - pad, rect.top + rect.height() * 0.155f, Paint(whiteBold).apply { textSize = u * 0.15f; textAlign = Paint.Align.RIGHT }
        )
        canvas.drawText(
            LunarCalendar.dayOfWeekVietnamese(today),
            rect.right - pad, rect.top + rect.height() * 0.21f, Paint(whiteBold).apply { textSize = u * 0.042f; color = Color.rgb(255, 218, 128); textAlign = Paint.Align.RIGHT }
        )
        val divY = rect.top + rect.height() * 0.25f
        canvas.drawLine(rect.left + pad, divY, rect.right - pad, divY, Paint().apply { color = Color.argb(90, 255, 255, 255); strokeWidth = 2f })

        val leftCx = rect.left + rect.width() * 0.17f
        canvas.drawText("${today.dayOfMonth}", leftCx, divY + rect.height() * 0.24f, Paint(whiteBold).apply { textSize = u * 0.20f; textAlign = Paint.Align.CENTER })
        canvas.drawText("ÂL ${lunar.day}/${lunar.month}", leftCx, divY + rect.height() * 0.305f, Paint(whiteBold).apply { textSize = u * 0.038f; color = Color.rgb(255, 224, 150); textAlign = Paint.Align.CENTER })
        canvas.drawText("Tháng ${today.monthValue} · ${today.year}", leftCx, divY + rect.height() * 0.355f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = u * 0.032f; textAlign = Paint.Align.CENTER; typeface = FONT_REGULAR })

        val gridRect = RectF(rect.left + rect.width() * 0.33f, divY + pad * 0.7f, rect.right - pad, rect.bottom - pad)
        drawCalendarGrid(canvas, gridRect, context, today, compact = true)
    }

    private fun drawMonthlyCalendar(
        canvas: Canvas,
        rect: RectF,
        style: AppThemeStyle,
        opacity: Float,
        context: Context,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        compact: Boolean
    ) {
        val u = min(rect.width(), rect.height())
        val pad = u * 0.055f
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.08f, style, opacity)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = FONT_BOLD }

        if (compact) {
            canvas.drawText(
                "Tháng ${today.monthValue} - ${today.year}",
                rect.centerX(), rect.top + pad + u * 0.06f,
                Paint(whiteBold).apply { textSize = u * 0.072f; textAlign = Paint.Align.CENTER }
            )
            drawCalendarGrid(canvas, RectF(rect.left + pad, rect.top + pad + u * 0.11f, rect.right - pad, rect.bottom - pad * 0.8f), context, today, compact = true)
        } else {
            val leftW = rect.width() * 0.30f
            val cardRect = RectF(rect.left + pad, rect.top + pad, rect.left + leftW, rect.bottom - pad)
            GlassDrawableRenderer.drawSoftInnerPill(canvas, cardRect, u * 0.055f, 48)
            val pill = RectF(cardRect.left + cardRect.width() * 0.1f, cardRect.top + cardRect.height() * 0.07f, cardRect.right - cardRect.width() * 0.1f, cardRect.top + cardRect.height() * 0.21f)
            canvas.drawRoundRect(pill, pill.height() / 2f, pill.height() / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 133, 244) })
            canvas.drawText(LunarCalendar.dayOfWeekVietnamese(today), pill.centerX(), pill.centerY() + pill.height() * 0.22f,
                Paint(whiteBold).apply { textSize = pill.height() * 0.42f; textAlign = Paint.Align.CENTER })
            canvas.drawText("${today.dayOfMonth}", cardRect.centerX(), cardRect.centerY() + cardRect.height() * 0.08f,
                Paint(whiteBold).apply { textSize = min(cardRect.width() * 0.54f, cardRect.height() * 0.32f); textAlign = Paint.Align.CENTER })
            canvas.drawText("Tháng ${today.monthValue} - ${today.year}", cardRect.centerX(), cardRect.bottom - cardRect.height() * 0.20f,
                Paint(whiteBold).apply { textSize = u * 0.041f; textAlign = Paint.Align.CENTER })
            canvas.drawText("Âm lịch ${lunar.day}/${lunar.month}", cardRect.centerX(), cardRect.bottom - cardRect.height() * 0.12f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 224, 150); textSize = u * 0.038f; textAlign = Paint.Align.CENTER; typeface = FONT_MEDIUM })
            canvas.drawText("Năm ${lunar.yearCanChi}", cardRect.centerX(), cardRect.bottom - cardRect.height() * 0.05f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 240, 255); textSize = u * 0.035f; textAlign = Paint.Align.CENTER; typeface = FONT_REGULAR })

            val rightRect = RectF(cardRect.right + pad * 0.8f, rect.top + pad, rect.right - pad, rect.bottom - pad)
            canvas.drawText("Tháng ${today.monthValue} - ${today.year}", rightRect.centerX(), rightRect.top + u * 0.06f,
                Paint(whiteBold).apply { textSize = u * 0.054f; textAlign = Paint.Align.CENTER })
            drawCalendarGrid(canvas, RectF(rightRect.left, rightRect.top + u * 0.105f, rightRect.right, rightRect.bottom), context, today, compact = false)
        }
    }

    private fun drawCalendarGrid(
        canvas: Canvas,
        bounds: RectF,
        context: Context,
        today: LocalDate,
        compact: Boolean
    ) {
        val headers = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        val colW = bounds.width() / 7f
        val headerH = bounds.height() * 0.12f
        val rowH = (bounds.height() - headerH) / 6f
        val cellRef = min(colW, rowH)
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 255, 240, 210); textSize = cellRef * 0.34f; textAlign = Paint.Align.CENTER; typeface = FONT_BOLD
        }
        headers.forEachIndexed { c, h ->
            canvas.drawText(h, bounds.left + colW * c + colW / 2f, bounds.top + headerH * 0.72f, headPaint)
        }
        val ym = YearMonth.from(today)
        val firstDay = ym.atDay(1)
        val startOffset = firstDay.dayOfWeek.value - 1
        val eventStore = EventStore(context)
        for (i in 0 until 42) {
            val dayNum = i - startOffset + 1
            if (dayNum < 1 || dayNum > ym.lengthOfMonth()) continue
            val d = ym.atDay(dayNum)
            val ld = LunarCalendar.fromSolar(d)
            val row = i / 7
            val col = i % 7
            val cx = bounds.left + colW * col + colW / 2f
            val cy = bounds.top + headerH + rowH * row + rowH / 2f
            if (d == today) {
                canvas.drawCircle(cx, cy, cellRef * 0.46f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 133, 244) })
            }
            val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (d.dayOfWeek == DayOfWeek.SUNDAY) Color.rgb(255, 180, 160) else Color.WHITE
                textSize = cellRef * if (compact) 0.44f else 0.40f
                textAlign = Paint.Align.CENTER
                typeface = if (d == today) FONT_BOLD else FONT_MEDIUM
            }
            canvas.drawText("$dayNum", cx, cy + if (compact) numPaint.textSize * 0.35f else numPaint.textSize * 0.14f, numPaint)
            if (!compact) {
                canvas.drawText(
                    ld.shortLabel, cx, cy + rowH * 0.34f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (ld.day == 1 || ld.day == 15) Color.rgb(255, 214, 102) else Color.argb(180, 255, 255, 255)
                        textSize = cellRef * 0.24f; textAlign = Paint.Align.CENTER; typeface = FONT_REGULAR
                    }
                )
            }
            if (eventStore.hasEventOnDate(d) && d != today) {
                canvas.drawCircle(cx, cy + rowH * 0.42f, (cellRef * 0.06f).coerceAtLeast(2f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 214, 102) })
            }
        }
    }

    private fun drawTodayCard(
        canvas: Canvas,
        rect: RectF,
        style: AppThemeStyle,
        opacity: Float,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        wide: Boolean
    ) {
        val u = min(rect.width(), rect.height())
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.10f, style, opacity)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = FONT_BOLD; textAlign = Paint.Align.CENTER }
        val pillW = if (wide) u * 0.62f else u * 0.50f
        val pillH = u * 0.125f
        val pill = RectF(rect.centerX() - pillW / 2f, rect.top + u * 0.095f, rect.centerX() + pillW / 2f, rect.top + u * 0.095f + pillH)
        canvas.drawRoundRect(pill, pillH / 2f, pillH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 133, 244) })
        canvas.drawText(LunarCalendar.dayOfWeekVietnamese(today), pill.centerX(), pill.centerY() + pillH * 0.23f, Paint(whiteBold).apply { textSize = pillH * 0.50f })

        canvas.drawText("${today.dayOfMonth}", rect.centerX(), rect.centerY() + u * 0.11f, Paint(whiteBold).apply { textSize = u * 0.34f })
        canvas.drawText("Tháng ${today.monthValue} · ${today.year}", rect.centerX(), rect.bottom - u * 0.22f, Paint(whiteBold).apply { textSize = u * 0.068f })
        canvas.drawText("Âm lịch: ${lunar.day}/${lunar.month}", rect.centerX(), rect.bottom - u * 0.135f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(125, 212, 255); textSize = u * 0.062f; textAlign = Paint.Align.CENTER; typeface = FONT_MEDIUM })
        canvas.drawText("Năm ${lunar.yearCanChi}", rect.centerX(), rect.bottom - u * 0.058f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(245, 235, 215); textSize = u * 0.055f; textAlign = Paint.Align.CENTER; typeface = FONT_REGULAR })
    }

    private fun drawBattery(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context) {
        val u = min(rect.width(), rect.height())
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.10f, style, opacity)
        val m = SystemInfoHelper.read(context)
        drawGaugeRing(canvas, rect.centerX(), rect.top + rect.height() * 0.33f, u * 0.19f, m.batteryPercent, Color.rgb(0, 230, 118), "PIN ${m.batteryPercent}%")
        val sub = if (m.isCharging) "Đang sạc · ${m.batteryTempC}°C" else "Nhiệt độ ${m.batteryTempC}°C"
        drawGaugeRing(canvas, rect.centerX(), rect.top + rect.height() * 0.72f, u * 0.145f, ((m.batteryTempC / 50f) * 100).toInt().coerceIn(10, 100), Color.rgb(255, 196, 0), sub)
    }

    private fun drawSystem(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context) {
        val u = min(rect.width(), rect.height())
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.10f, style, opacity)
        val m = SystemInfoHelper.read(context)
        val lx = rect.left + rect.width() * 0.28f
        val rx = rect.left + rect.width() * 0.72f
        val ty = rect.top + rect.height() * 0.29f
        val by = rect.top + rect.height() * 0.71f
        val gr = u * 0.145f
        drawGaugeRing(canvas, lx, ty, gr, m.ramUsedPercent, Color.rgb(0, 230, 118), "RAM")
        drawGaugeRing(canvas, rx, ty, gr, m.storageUsedPercent, Color.rgb(79, 195, 247), "ROM")
        drawGaugeRing(canvas, lx, by, gr, m.cpuEstimatePercent, Color.rgb(255, 179, 0), "CPU")
        drawGaugeRing(canvas, rx, by, gr, m.batteryPercent, Color.rgb(129, 199, 132), "PIN")
    }

    private fun drawGaugeRing(canvas: Canvas, cx: Float, cy: Float, r: Float, pct: Int, color: Int, label: String) {
        val oval = RectF(cx - r, cy - r, cx + r, cy + r)
        val stroke = (r * 0.19f).coerceAtLeast(6f)
        canvas.drawArc(oval, 0f, 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = stroke; this.color = Color.argb(65, 255, 255, 255)
        })
        canvas.drawArc(oval, -90f, 3.6f * pct.coerceIn(0, 100), false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = stroke; strokeCap = Paint.Cap.ROUND; this.color = color
        })
        canvas.drawText("$pct%", cx, cy + r * 0.16f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE; textSize = r * 0.48f; textAlign = Paint.Align.CENTER; typeface = FONT_BOLD
        })
        canvas.drawText(label, cx, cy + r + r * 0.42f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.argb(235, 255, 255, 255); textSize = r * 0.30f; textAlign = Paint.Align.CENTER; typeface = FONT_MEDIUM
        })
    }

    private fun drawCountdownSingle(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context, today: LocalDate) {
        val u = min(rect.width(), rect.height())
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.10f, style, opacity)
        val first = EventStore(context).getUpcomingEvents(1, today).firstOrNull()
        val title = first?.first?.title ?: "Tết Nguyên Đán"
        val target = first?.second ?: today.plusDays(40)
        val days = ChronoUnit.DAYS.between(today, target)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = FONT_BOLD; textAlign = Paint.Align.CENTER }
        canvas.drawText(title, rect.centerX(), rect.top + u * 0.16f, Paint(whiteBold).apply { textSize = u * 0.068f })
        canvas.drawText("$days", rect.centerX(), rect.centerY() + u * 0.10f, Paint(whiteBold).apply { textSize = u * 0.32f; color = Color.rgb(255, 224, 130) })
        canvas.drawText("ngày nữa", rect.centerX(), rect.bottom - u * 0.18f, Paint(whiteBold).apply { textSize = u * 0.065f })
        canvas.drawText(target.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), rect.centerX(), rect.bottom - u * 0.085f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(230, 238, 255); textSize = u * 0.052f; textAlign = Paint.Align.CENTER; typeface = FONT_REGULAR })
    }

    private fun drawCountdownList(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context, today: LocalDate) {
        val u = min(rect.width(), rect.height())
        val pad = u * 0.08f
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.12f, style, opacity)
        val events = EventStore(context).getUpcomingEvents(3, today)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = FONT_BOLD }
        val rowH = (rect.height() - pad * 1.4f) / 3f
        events.forEachIndexed { idx, (ev, date) ->
            val y = rect.top + pad + rowH * idx + rowH * 0.45f
            val days = ChronoUnit.DAYS.between(today, date)
            canvas.drawText(ev.title, rect.left + pad * 1.2f, y, Paint(whiteBold).apply { textSize = rowH * 0.30f })
            canvas.drawText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), rect.left + pad * 1.2f, y + rowH * 0.30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(200, 255, 255, 255); textSize = rowH * 0.22f; typeface = FONT_REGULAR })
            canvas.drawText(if (days <= 0) "Hôm nay" else "$days ngày", rect.right - pad * 1.2f, y + rowH * 0.14f, Paint(whiteBold).apply { textSize = rowH * 0.34f; color = Color.rgb(255, 224, 130); textAlign = Paint.Align.RIGHT })
            if (idx < events.lastIndex) {
                canvas.drawLine(rect.left + pad, y + rowH * 0.48f, rect.right - pad, y + rowH * 0.48f, Paint().apply { color = Color.argb(60, 255, 255, 255); strokeWidth = 1.5f })
            }
        }
    }

    private fun drawQrPayment(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context) {
        val u = min(rect.width(), rect.height())
        val pad = u * 0.085f
        GlassDrawableRenderer.drawThemedCard(canvas, rect, u * 0.12f, style, opacity)
        val store = QrPaymentStore(context)
        val info = store.load()

        // STRICT 1:1 square QR frame vertically centered!
        val qrSize = (rect.height() - pad * 2f).toInt().coerceAtLeast(110)
        val qrBmp = store.loadQrBitmap(qrSize)
        val qrLeft = rect.left + pad
        val qrTop = rect.centerY() - qrSize / 2f
        val qrFrame = RectF(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize)
        canvas.drawRoundRect(qrFrame, u * 0.065f, u * 0.065f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        val innerPad = qrSize * 0.05f
        canvas.drawBitmap(
            qrBmp, null,
            RectF(qrFrame.left + innerPad, qrFrame.top + innerPad, qrFrame.right - innerPad, qrFrame.bottom - innerPad),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        )

        val rx = qrFrame.right + pad
        val availW = (rect.right - pad - rx).coerceAtLeast(80f)
        val bankPillH = u * 0.155f
        val bankPill = RectF(rx, rect.top + pad * 1.1f, rect.right - pad, rect.top + pad * 1.1f + bankPillH)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, bankPill, bankPillH * 0.34f, 68)
        canvas.drawText(
            info.bankName.take(22), bankPill.centerX(), bankPill.centerY() + bankPillH * 0.18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = min(u * 0.072f, availW * 0.068f); textAlign = Paint.Align.CENTER; typeface = FONT_BOLD
            }
        )
        canvas.drawText(
            info.accountNumber, rx, bankPill.bottom + u * 0.17f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = min(u * 0.11f, availW * 0.10f); typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
        )
        canvas.drawText(
            info.accountHolder.take(24), rx, bankPill.bottom + u * 0.32f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(255, 232, 165); textSize = min(u * 0.082f, availW * 0.076f); typeface = FONT_BOLD
            }
        )
        canvas.drawText(
            "Quét mã để chuyển khoản (${info.bankShortName})", rx, rect.bottom - pad * 1.1f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(220, 255, 255, 255); textSize = min(u * 0.062f, availW * 0.055f); typeface = FONT_REGULAR }
        )
    }

    private fun drawPhotoWidget(
        canvas: Canvas,
        rect: RectF,
        prefs: AppPreferences,
        now: LocalTime,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        wide: Boolean,
        tall: Boolean
    ) {
        val u = min(rect.width(), rect.height())
        val radius = u * 0.10f
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) })
        val customPath = prefs.photoWidgetPath
        val customBmp = if (!customPath.isNullOrBlank() && File(customPath).exists()) BitmapFactory.decodeFile(customPath) else null
        if (customBmp != null) {
            // Center-crop image so it fills cleanly without stretching
            val srcAspect = customBmp.width.toFloat() / customBmp.height.coerceAtLeast(1)
            val dstAspect = rect.width() / rect.height().coerceAtLeast(1f)
            val srcRect = if (srcAspect > dstAspect) {
                val cropW = (customBmp.height * dstAspect).toInt()
                val left = (customBmp.width - cropW) / 2
                android.graphics.Rect(left, 0, left + cropW, customBmp.height)
            } else {
                val cropH = (customBmp.width / dstAspect).toInt()
                val top = (customBmp.height - cropH) / 2
                android.graphics.Rect(0, top, customBmp.width, top + cropH)
            }
            canvas.drawBitmap(customBmp, srcRect, rect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        } else {
            canvas.drawRect(rect, Paint().apply {
                shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.rgb(24, 92, 138), Color.rgb(198, 102, 58), Color.rgb(122, 42, 42)),
                    null, Shader.TileMode.CLAMP
                )
            })
            canvas.drawCircle(rect.right - u * 0.22f, rect.top + u * 0.25f, u * 0.3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(80, 255, 215, 110) })
        }
        canvas.drawRect(rect, Paint().apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.left, rect.bottom,
                intArrayOf(Color.argb(90, 0, 0, 0), Color.argb(20, 0, 0, 0), Color.argb(150, 0, 0, 0)),
                null, Shader.TileMode.CLAMP
            )
        })
        canvas.restore()

        canvas.drawRoundRect(rect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.argb(210, 255, 255, 255)
        })

        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; typeface = FONT_BOLD; setShadowLayer(6f, 0f, 2f, Color.argb(160, 0, 0, 0))
        }
        val startDate = runCatching { LocalDate.parse(prefs.photoWidgetStartDate) }.getOrDefault(LocalDate.of(2023, 8, 6))
        val daysCount = ChronoUnit.DAYS.between(startDate, today).coerceAtLeast(0)

        if (!wide) {
            canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), rect.centerX(), rect.top + u * 0.26f, Paint(whiteBold).apply { textSize = u * 0.21f; textAlign = Paint.Align.CENTER })
            canvas.drawText(today.format(DateTimeFormatter.ofPattern("dd/MM")), rect.centerX(), rect.top + u * 0.36f, Paint(whiteBold).apply { textSize = u * 0.068f; textAlign = Paint.Align.CENTER })
            canvas.drawText("ÂL ${lunar.day}/${lunar.month}", rect.centerX(), rect.bottom - u * 0.08f, Paint(whiteBold).apply { textSize = u * 0.062f; textAlign = Paint.Align.CENTER })
        } else if (!tall) {
            canvas.drawText(prefs.photoWidgetCaption, rect.left + u * 0.11f, rect.bottom - u * 0.20f, Paint(whiteBold).apply { textSize = u * 0.11f })
            canvas.drawText("Kỷ niệm · $daysCount ngày", rect.left + u * 0.11f, rect.bottom - u * 0.09f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 236, 190); textSize = u * 0.072f; typeface = FONT_MEDIUM })
            canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), rect.right - u * 0.11f, rect.top + u * 0.28f, Paint(whiteBold).apply { textSize = u * 0.22f; textAlign = Paint.Align.RIGHT })
        } else {
            canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), rect.centerX(), rect.top + u * 0.20f, Paint(whiteBold).apply { textSize = u * 0.18f; textAlign = Paint.Align.CENTER })
            canvas.drawText(prefs.photoWidgetCaption, rect.centerX(), rect.bottom - u * 0.13f, Paint(whiteBold).apply { textSize = u * 0.062f; textAlign = Paint.Align.CENTER })
            canvas.drawText("$daysCount ngày bên nhau", rect.centerX(), rect.bottom - u * 0.062f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 236, 190); textSize = u * 0.044f; textAlign = Paint.Align.CENTER; typeface = FONT_MEDIUM })
        }
    }

    fun defaultWidth(kind: WidgetKind): Int = when (kind) {
        WidgetKind.TODAY_CARD, WidgetKind.BATTERY, WidgetKind.SYSTEM, WidgetKind.COUNTDOWN_SINGLE, WidgetKind.PHOTO_2X2 -> 360
        WidgetKind.COMPACT_CALENDAR -> 540
        else -> 720
    }

    fun defaultHeight(kind: WidgetKind): Int = when (kind) {
        WidgetKind.TODAY_CARD, WidgetKind.BATTERY, WidgetKind.SYSTEM, WidgetKind.COUNTDOWN_SINGLE, WidgetKind.PHOTO_2X2 -> 360
        WidgetKind.COMPACT_CALENDAR -> 360
        WidgetKind.COUNTDOWN_LIST, WidgetKind.QR_PAYMENT, WidgetKind.PHOTO_4X2 -> 300
        WidgetKind.SON_THUY, WidgetKind.GLASS_3D, WidgetKind.WEATHER_CLOCK, WidgetKind.FUTURE_LUXURY, WidgetKind.MONTHLY_CALENDAR -> 480
        WidgetKind.VN_MAP, WidgetKind.ROBOT_FUTURE, WidgetKind.PHOTO_4X4, WidgetKind.TET_CLOCK -> 640
        WidgetKind.COMBINED_CALENDAR -> 760
    }

    fun defaultCellsW(kind: WidgetKind): Int = when (kind) {
        WidgetKind.TODAY_CARD, WidgetKind.BATTERY, WidgetKind.SYSTEM, WidgetKind.COUNTDOWN_SINGLE, WidgetKind.PHOTO_2X2 -> 2
        WidgetKind.COMPACT_CALENDAR -> 3
        else -> 4
    }

    fun defaultCellsH(kind: WidgetKind): Int = when (kind) {
        WidgetKind.TODAY_CARD, WidgetKind.BATTERY, WidgetKind.SYSTEM, WidgetKind.COUNTDOWN_SINGLE, WidgetKind.PHOTO_2X2,
        WidgetKind.COMPACT_CALENDAR, WidgetKind.COUNTDOWN_LIST, WidgetKind.QR_PAYMENT, WidgetKind.PHOTO_4X2 -> 2
        WidgetKind.SON_THUY, WidgetKind.GLASS_3D, WidgetKind.WEATHER_CLOCK, WidgetKind.FUTURE_LUXURY, WidgetKind.MONTHLY_CALENDAR -> 3
        WidgetKind.VN_MAP, WidgetKind.ROBOT_FUTURE, WidgetKind.PHOTO_4X4, WidgetKind.TET_CLOCK -> 4
        WidgetKind.COMBINED_CALENDAR -> 5
    }
}
