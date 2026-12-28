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
        val h = heightPx.coerceIn(200, 1400)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val prefs = AppPreferences(context)
        val style = themeOverride ?: prefs.themeStyle
        val opacity = prefs.widgetOpacity
        val weather = WeatherRepository.getCachedOrDefault(context)
        val today = LocalDate.now()
        val lunar = LunarCalendar.fromSolar(today)
        val now = LocalTime.now()
        val pad = 8f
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

    private fun drawSonThuy(
        canvas: Canvas,
        rect: RectF,
        style: AppThemeStyle,
        weather: com.weatherclock.vn.core.WeatherData,
        today: LocalDate,
        lunar: com.weatherclock.vn.core.LunarDate,
        now: LocalTime
    ) {
        val radius = 38f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.rgb(245, 238, 224), Color.rgb(225, 214, 198), Color.rgb(206, 193, 178)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        // Subtle mountain silhouettes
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
        canvas.drawPath(m1, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 120, 108, 96)
        })
        val ribbon = Path().apply {
            moveTo(rect.left + rect.width() * 0.45f, rect.top + rect.height() * 0.68f)
            quadTo(rect.centerX() + 60f, rect.top + rect.height() * 0.50f, rect.right - 20f, rect.top + rect.height() * 0.64f)
            quadTo(rect.centerX() + 90f, rect.top + rect.height() * 0.68f, rect.left + rect.width() * 0.5f, rect.bottom - 30f)
            close()
        }
        canvas.drawPath(ribbon, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 204, 88, 72)
        })
        canvas.restore()

        // Golden decorative ring on right
        val rightCx = rect.left + rect.width() * 0.62f
        val ringCy = rect.centerY() - 4f
        val ringR = minOf(rect.width() * 0.21f, rect.height() * 0.34f)
        canvas.drawCircle(rightCx, ringCy, ringR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(135, 252, 246, 232)
        })
        canvas.drawCircle(rightCx, ringCy, ringR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 5f
            color = Color.rgb(218, 186, 122)
        })

        // Crane silhouette
        val crane = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = 4f
            this.style = Paint.Style.FILL_AND_STROKE
            strokeCap = Paint.Cap.ROUND
        }
        val cp = Path().apply {
            moveTo(rightCx - 20f, ringCy - 12f)
            quadTo(rightCx + 15f, ringCy - 56f, rightCx + 68f, ringCy - 40f)
            quadTo(rightCx + 28f, ringCy - 10f, rightCx + 52f, ringCy + 6f)
            quadTo(rightCx + 8f, ringCy - 2f, rightCx - 20f, ringCy - 12f)
            close()
        }
        canvas.drawPath(cp, crane)

        // Analog clock dial on left
        val dialCx = rect.left + rect.width() * 0.29f
        val dialCy = rect.centerY() - 4f
        val dialR = minOf(rect.width() * 0.22f, rect.height() * 0.35f)
        canvas.drawCircle(dialCx, dialCy, dialR + 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 236, 214, 166)
        })
        canvas.drawCircle(dialCx, dialCy, dialR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                dialCx, dialCy, dialR,
                Color.rgb(255, 252, 245),
                Color.rgb(214, 200, 172),
                Shader.TileMode.CLAMP
            )
        })
        canvas.drawCircle(dialCx, dialCy, dialR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.rgb(184, 148, 86)
        })

        // Clock numbers 12, 3, 6, 9 + ticks
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(72, 60, 48)
            textSize = dialR * 0.24f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("12", dialCx, dialCy - dialR * 0.66f, numPaint)
        canvas.drawText("6", dialCx, dialCy + dialR * 0.80f, numPaint)
        canvas.drawText("9", dialCx - dialR * 0.72f, dialCy + dialR * 0.08f, numPaint)
        canvas.drawText("3", dialCx + dialR * 0.72f, dialCy + dialR * 0.08f, numPaint)
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(120, 102, 82)
            strokeWidth = 2.5f
        }
        for (i in 0 until 12) {
            if (i % 3 == 0) continue
            val a = Math.toRadians(i * 30.0)
            canvas.drawLine(
                dialCx + (cos(a) * dialR * 0.80).toFloat(),
                dialCy + (sin(a) * dialR * 0.80).toFloat(),
                dialCx + (cos(a) * dialR * 0.91).toFloat(),
                dialCy + (sin(a) * dialR * 0.91).toFloat(),
                tickPaint
            )
        }

        // Hands
        val minAngle = Math.toRadians(now.minute * 6.0 - 90.0)
        val hrAngle = Math.toRadians(((now.hour % 12) + now.minute / 60.0) * 30.0 - 90.0)
        canvas.drawLine(
            dialCx, dialCy,
            dialCx + (cos(hrAngle) * dialR * 0.48).toFloat(),
            dialCy + (sin(hrAngle) * dialR * 0.48).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(52, 42, 34); strokeWidth = 6.5f; strokeCap = Paint.Cap.ROUND }
        )
        canvas.drawLine(
            dialCx, dialCy,
            dialCx + (cos(minAngle) * dialR * 0.70).toFloat(),
            dialCy + (sin(minAngle) * dialR * 0.70).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(82, 66, 52); strokeWidth = 4.2f; strokeCap = Paint.Cap.ROUND }
        )
        canvas.drawCircle(dialCx, dialCy, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(184, 72, 56) })

        // Digital pill
        val pill = RectF(rightCx - 66f, ringCy + 14f, rightCx + 66f, ringCy + 64f)
        canvas.drawRoundRect(pill, 25f, 25f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(196, 86, 68) })
        val timeText = now.format(DateTimeFormatter.ofPattern("HH:mm"))
        canvas.drawText(
            timeText,
            pill.centerX(),
            pill.centerY() + 11f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 31f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )

        // Header city & weather
        val darkText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(66, 52, 40)
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("📍 ${weather.cityName}", rect.left + 26f, rect.top + 42f, darkText)
        canvas.drawText(
            "${weather.currentTemp}°",
            rect.right - 28f, rect.top + 66f,
            Paint(darkText).apply { textSize = 54f; textAlign = Paint.Align.RIGHT }
        )
        canvas.drawText(
            weather.conditionText,
            rect.right - 28f, rect.top + 96f,
            Paint(darkText).apply { textSize = 20f; typeface = Typeface.DEFAULT; textAlign = Paint.Align.RIGHT }
        )

        // Footer dates
        val footerDay = "${LunarCalendar.dayOfWeekVietnamese(today).lowercase().replaceFirstChar { it.uppercase() }}, " +
            today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        canvas.drawText(footerDay, rect.left + 26f, rect.bottom - 52f, Paint(darkText).apply { textSize = 22f })
        canvas.drawText(
            "Âm lịch ${lunar.day}/${lunar.month} năm ${lunar.yearCanChi}",
            rect.left + 26f, rect.bottom - 24f,
            Paint(darkText).apply { textSize = 19f; typeface = Typeface.DEFAULT }
        )
        canvas.drawText(
            "Cao ${weather.maxTemp}° · Thấp ${weather.minTemp}°",
            rect.right - 26f, rect.bottom - 24f,
            Paint(darkText).apply { textSize = 19f; typeface = Typeface.DEFAULT; textAlign = Paint.Align.RIGHT }
        )

        // Subtle border
        canvas.drawRoundRect(rect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 3f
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
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 36f, style, opacity)
        val cx = rect.centerX()
        val cardW = rect.width() * 0.41f
        val cardH = rect.height() * 0.56f
        val cardTop = rect.top + rect.height() * 0.14f

        val hourRect = RectF(cx - cardW - 14f, cardTop, cx - 14f, cardTop + cardH)
        val minRect = RectF(cx + 14f, cardTop, cx + cardW + 14f, cardTop + cardH)

        // Draw flip cards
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
            canvas.drawRoundRect(cr, 28f, 28f, cardPaint)
            canvas.drawRoundRect(cr, 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE; strokeWidth = 2.5f; color = Color.argb(170, 255, 255, 255)
            })
            // Split line
            canvas.drawLine(cr.left + 8f, cr.centerY(), cr.right - 8f, cr.centerY(), Paint().apply {
                color = Color.argb(150, 0, 0, 0); strokeWidth = 3f
            })
            // Digit
            canvas.drawText(
                value, cr.centerX(), cr.centerY() + cardH * 0.24f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = cardH * 0.72f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            )
            // Label
            canvas.drawText(
                label, cr.centerX(), cr.bottom - 14f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(215, 240, 240, 255)
                    textSize = 20f
                    textAlign = Paint.Align.CENTER
                }
            )
        }

        // Bottom info strip
        val bottomY = rect.bottom - 38f
        val leftInfo = "${LunarCalendar.dayOfWeekVietnamese(today).lowercase().replaceFirstChar { it.uppercase() }}, ${today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}"
        val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(leftInfo, rect.left + 32f, bottomY - 12f, infoPaint)
        canvas.drawText(
            "Âm lịch ${lunar.day}/${lunar.month} · ${lunar.yearCanChi}",
            rect.left + 32f, bottomY + 14f,
            Paint(infoPaint).apply { textSize = 18f; typeface = Typeface.DEFAULT }
        )
        canvas.drawText(
            "📍 ${weather.cityName}",
            rect.right - 32f, bottomY - 14f,
            Paint(infoPaint).apply { textSize = 19f; textAlign = Paint.Align.RIGHT }
        )
        canvas.drawText(
            "${WeatherRepository.wmoEmoji(weather.weatherCode)} ${weather.currentTemp}° ${weather.conditionText}",
            rect.right - 32f, bottomY + 16f,
            Paint(infoPaint).apply { textSize = 23f; textAlign = Paint.Align.RIGHT }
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
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 36f, style, opacity)
        val calRect = RectF(rect.left + 28f, rect.top + 28f, rect.left + rect.width() * 0.30f, rect.top + rect.height() * 0.67f)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, calRect, 24f, 62)

        val headBar = RectF(calRect.left, calRect.top, calRect.right, calRect.top + 48f)
        canvas.drawRoundRect(headBar, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(214, 72, 42) })
        canvas.drawText(
            "THÁNG ${today.monthValue}", headBar.centerX(), headBar.centerY() + 9f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 20f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        )
        canvas.drawText(
            "${today.dayOfMonth}", calRect.centerX(), calRect.centerY() + 26f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 90f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        )
        canvas.drawText(
            LunarCalendar.dayOfWeekVietnamese(today).lowercase().replaceFirstChar { it.uppercase() },
            calRect.centerX(), calRect.bottom - 38f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 21f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        )
        canvas.drawText(
            lunar.solarTerm, calRect.centerX(), calRect.bottom - 14f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 224, 130); textSize = 17f; textAlign = Paint.Align.CENTER }
        )

        val rx = calRect.right + 28f
        canvas.drawText(
            "📍 ${weather.cityName}", rx, rect.top + 56f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 23f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        )
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")), rx, rect.top + 190f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 132f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        )
        canvas.drawText(
            "${lunar.day} tháng ${lunar.month} ÂL · ${lunar.yearCanChi}",
            rx, rect.top + 236f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(235, 255, 240, 210); textSize = 23f }
        )
        canvas.drawText(
            "${WeatherRepository.wmoEmoji(weather.weatherCode)} ${weather.currentTemp}°   ${weather.maxTemp}° / ${weather.minTemp}°",
            rx, rect.top + 286f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 36f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        )

        // 7-day forecast strip
        val stripRect = RectF(rect.left + 26f, rect.bottom - 108f, rect.right - 26f, rect.bottom - 24f)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, stripRect, 22f, 44)
        val colW = stripRect.width() / 7f
        weather.daily.take(7).forEachIndexed { i, day ->
            val cx = stripRect.left + colW * i + colW / 2f
            canvas.drawText(
                LunarCalendar.dayOfWeekShort(day.date), cx, stripRect.top + 28f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (i == 0) Color.rgb(255, 214, 102) else Color.WHITE
                    textSize = 20f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            )
            canvas.drawText(
                WeatherRepository.wmoEmoji(day.weatherCode), cx, stripRect.bottom - 18f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 32f; textAlign = Paint.Align.CENTER }
            )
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
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.rgb(12, 34, 78), Color.rgb(20, 62, 128), Color.rgb(10, 26, 56)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, 38f, 38f, bg)
        canvas.drawRoundRect(rect, 38f, 38f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 5f
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, Color.rgb(255, 215, 110), Color.rgb(110, 195, 255), Shader.TileMode.CLAMP)
        })

        // Luxury analog watch face
        val cx = rect.left + rect.width() * 0.28f
        val cy = rect.centerY()
        val r = minOf(rect.width() * 0.22f, rect.height() * 0.38f)
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r, Color.rgb(34, 68, 124), Color.rgb(10, 22, 46), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 6f; color = Color.rgb(245, 200, 100)
        })
        val minA = Math.toRadians(now.minute * 6.0 - 90.0)
        val hrA = Math.toRadians(((now.hour % 12) + now.minute / 60.0) * 30.0 - 90.0)
        canvas.drawLine(cx, cy, cx + (cos(hrA) * r * 0.48).toFloat(), cy + (sin(hrA) * r * 0.48).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 218, 122); strokeWidth = 8f; strokeCap = Paint.Cap.ROUND })
        canvas.drawLine(cx, cy, cx + (cos(minA) * r * 0.72).toFloat(), cy + (sin(minA) * r * 0.72).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; strokeWidth = 5f; strokeCap = Paint.Cap.ROUND })
        canvas.drawCircle(cx, cy, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 215, 110) })

        val rx = rect.left + rect.width() * 0.56f
        canvas.drawText(
            "${weather.currentTemp}°C", rx, rect.top + 96f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 224, 130); textSize = 68f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        )
        canvas.drawText(
            "${WeatherRepository.wmoEmoji(weather.weatherCode)} ${weather.conditionText}", rx, rect.top + 136f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 24f }
        )
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")), rx, rect.top + 224f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 72f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        )
        canvas.drawText(
            "${today.dayOfMonth}/${today.monthValue}/${today.year}  ·  ${lunar.day}/${lunar.month} ÂL", rx, rect.bottom - 52f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(185, 225, 255); textSize = 22f }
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
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, AppThemeStyle.TET_2027, 0.96f)
        GlassDrawableRenderer.drawLantern(canvas, rect.right - 34f, rect.top + 10f, 34f)

        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val creamText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 238, 200)
        }

        // Top section (always shown from 4x2 upward)
        canvas.drawText("📍 ${weather.cityName}", rect.left + 28f, rect.top + 44f, Paint(creamText).apply { textSize = 21f })
        val timeStr = now.format(DateTimeFormatter.ofPattern("HH:mm"))
        canvas.drawText(timeStr, rect.left + 28f, rect.top + 132f, Paint(whiteBold).apply { textSize = 96f })
        canvas.drawText(
            "${LunarCalendar.dayOfWeekShort(today)}, ${today.dayOfMonth} tháng ${today.monthValue}",
            rect.left + 28f, rect.top + 170f, Paint(creamText).apply { textSize = 23f }
        )
        val lunarPill = RectF(rect.left + 28f, rect.top + 186f, rect.left + 168f, rect.top + 224f)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, lunarPill, 19f, 58)
        canvas.drawText(
            "${lunar.day}/${lunar.month} ÂL", lunarPill.centerX(), lunarPill.centerY() + 8f,
            Paint(whiteBold).apply { textSize = 21f; textAlign = Paint.Align.CENTER }
        )

        // Right weather summary
        val rightX = rect.right - 140f
        canvas.drawText("${weather.currentTemp}°C", rightX, rect.top + 114f, Paint(whiteBold).apply { textSize = 54f; textAlign = Paint.Align.RIGHT })
        canvas.drawText(weather.conditionText, rightX, rect.top + 148f, Paint(creamText).apply { textSize = 21f; textAlign = Paint.Align.RIGHT })
        canvas.drawText(
            WeatherRepository.wmoEmoji(weather.weatherCode),
            rect.right - 72f, rect.top + 138f, Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 64f; textAlign = Paint.Align.CENTER }
        )
        canvas.drawText(
            "Thấp ${weather.minTemp}° · Cao ${weather.maxTemp}°",
            rect.right - 34f, rect.top + 184f, Paint(creamText).apply { textSize = 18f; textAlign = Paint.Align.RIGHT }
        )
        canvas.drawText(
            "💧 ${weather.rainProbability}%  AQI ${weather.aqi}",
            rect.right - 34f, rect.top + 214f, Paint(creamText).apply { textSize = 19f; textAlign = Paint.Align.RIGHT }
        )

        var nextY = rect.top + 244f

        // 4x3+: 7-day week strip with lunar dates
        if (cellsHeight >= 3) {
            val weekRect = RectF(rect.left + 24f, nextY, rect.right - 24f, nextY + 102f)
            GlassDrawableRenderer.drawSoftInnerPill(canvas, weekRect, 22f, 42)
            val monday = today.with(DayOfWeek.MONDAY)
            val colW = weekRect.width() / 7f
            for (i in 0 until 7) {
                val d = monday.plusDays(i.toLong())
                val ld = LunarCalendar.fromSolar(d)
                val cx = weekRect.left + colW * i + colW / 2f
                val isToday = d == today
                if (isToday) {
                    val hi = RectF(weekRect.left + colW * i + 6f, weekRect.top + 6f, weekRect.left + colW * (i + 1) - 6f, weekRect.bottom - 6f)
                    canvas.drawRoundRect(hi, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(228, 128, 48) })
                }
                canvas.drawText(LunarCalendar.dayOfWeekShort(d), cx, weekRect.top + 30f, Paint(creamText).apply { textSize = 19f; textAlign = Paint.Align.CENTER })
                canvas.drawText("${d.dayOfMonth}", cx, weekRect.top + 64f, Paint(whiteBold).apply { textSize = 27f; textAlign = Paint.Align.CENTER })
                canvas.drawText(ld.shortLabel, cx, weekRect.bottom - 14f, Paint(creamText).apply { textSize = 16f; textAlign = Paint.Align.CENTER })
            }
            nextY = weekRect.bottom + 20f
        }

        // 4x4+: Golden 2027 clock badge + Tết countdowns
        if (cellsHeight >= 4) {
            val upcoming = EventStore(context).getUpcomingEvents(if (cellsHeight >= 5) 4 else 2, today)
            val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(rect.left, nextY, rect.left, nextY + 120f, Color.rgb(255, 240, 145), Color.rgb(230, 148, 32), Shader.TileMode.CLAMP)
                textSize = 98f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            if (cellsHeight >= 5) {
                // Full-width hero "2027" + Chúc Mừng Năm Mới banner
                val heroCy = nextY + 62f
                canvas.drawText("2", rect.centerX() - 165f, heroCy + 34f, goldPaint)
                canvas.drawCircle(rect.centerX() - 48f, heroCy, 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(200, 38, 38) })
                canvas.drawCircle(rect.centerX() - 48f, heroCy, 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.style = Paint.Style.STROKE; strokeWidth = 5f; color = Color.rgb(255, 214, 90)
                })
                canvas.drawLine(rect.centerX() - 48f, heroCy, rect.centerX() - 48f, heroCy - 24f, Paint(whiteBold).apply { strokeWidth = 4f })
                canvas.drawLine(rect.centerX() - 48f, heroCy, rect.centerX() - 28f, heroCy + 8f, Paint(whiteBold).apply { strokeWidth = 4f })
                canvas.drawText("27", rect.centerX() + 18f, heroCy + 34f, goldPaint)

                val banner = RectF(rect.centerX() - 168f, nextY + 114f, rect.centerX() + 168f, nextY + 156f)
                canvas.drawRoundRect(banner, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(198, 42, 34) })
                canvas.drawText("Chúc Mừng Năm Mới", banner.centerX(), banner.centerY() + 8f,
                    Paint(whiteBold).apply { textSize = 23f; textAlign = Paint.Align.CENTER; color = Color.rgb(255, 232, 160) })
                nextY = banner.bottom + 18f

                val listRect = RectF(rect.left + 24f, nextY, rect.right - 24f, nextY + upcoming.size * 44f + 16f)
                GlassDrawableRenderer.drawSoftInnerPill(canvas, listRect, 22f, 40)
                upcoming.forEachIndexed { idx, (event, solarDate) ->
                    val ry = listRect.top + 38f + idx * 44f
                    val dLeft = ChronoUnit.DAYS.between(today, solarDate)
                    canvas.drawText("• ${event.title}", listRect.left + 20f, ry, Paint(whiteBold).apply { textSize = 20f })
                    val rightLabel = if (dLeft <= 0) "Hôm nay" else "${LunarCalendar.dayOfWeekShort(solarDate)} ${solarDate.dayOfMonth}/${solarDate.monthValue} (còn $dLeft ngày)"
                    canvas.drawText(rightLabel, listRect.right - 20f, ry, Paint(creamText).apply { textSize = 18f; textAlign = Paint.Align.RIGHT })
                }
                nextY = listRect.bottom + 18f
            } else {
                // Side-by-side 2027 + countdown card
                canvas.drawText("20", rect.left + 32f, nextY + 86f, goldPaint)
                canvas.drawText("27", rect.left + 32f, nextY + 166f, goldPaint)
                val box = RectF(rect.left + rect.width() * 0.42f, nextY + 6f, rect.right - 24f, nextY + 178f)
                GlassDrawableRenderer.drawSoftInnerPill(canvas, box, 22f, 42)
                upcoming.take(2).forEachIndexed { idx, (event, solarDate) ->
                    val ry = box.top + 48f + idx * 80f
                    val dLeft = ChronoUnit.DAYS.between(today, solarDate)
                    canvas.drawText(event.title, box.left + 20f, ry, Paint(whiteBold).apply { textSize = 24f })
                    canvas.drawText(
                        "${LunarCalendar.dayOfWeekShort(solarDate)} ${solarDate.dayOfMonth}/${solarDate.monthValue} · còn $dLeft ngày",
                        box.left + 20f, ry + 28f, Paint(creamText).apply { textSize = 19f }
                    )
                }
                nextY = box.bottom + 18f
            }
        }

        // 4x6+: 4-day weather forecast cards
        if (cellsHeight >= 6 && rect.bottom - nextY >= 120f) {
            val days = weather.daily.take(4)
            val gap = 14f
            val cardW = (rect.width() - 48f - gap * (days.size - 1)) / days.size
            val cardH = (rect.bottom - nextY - 22f).coerceAtMost(155f)
            days.forEachIndexed { i, day ->
                val l = rect.left + 24f + i * (cardW + gap)
                val cr = RectF(l, nextY, l + cardW, nextY + cardH)
                GlassDrawableRenderer.drawSoftInnerPill(canvas, cr, 22f, 44)
                val lbl = if (i == 0) "Nay" else LunarCalendar.dayOfWeekShort(day.date)
                canvas.drawText(lbl, cr.centerX(), cr.top + 30f, Paint(whiteBold).apply { textSize = 20f; textAlign = Paint.Align.CENTER })
                canvas.drawText(WeatherRepository.wmoEmoji(day.weatherCode), cr.centerX(), cr.centerY() + 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 40f; textAlign = Paint.Align.CENTER })
                canvas.drawText("${day.minTemp}°–${day.maxTemp}°", cr.centerX(), cr.bottom - 38f, Paint(creamText).apply { textSize = 18f; textAlign = Paint.Align.CENTER })
                canvas.drawText("💧 ${day.rainProbability}%", cr.centerX(), cr.bottom - 14f, Paint(creamText).apply { textSize = 16f; textAlign = Paint.Align.CENTER })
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
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, style, opacity)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

        canvas.drawText("📍 ${weather.cityName}", rect.centerX() + 40f, rect.top + 56f, Paint(whiteBold).apply { textSize = 23f })
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            rect.left + 32f, rect.top + 250f,
            Paint(whiteBold).apply { textSize = 128f }
        )
        // Orange day number + solar/lunar
        canvas.drawText("${today.dayOfMonth}", rect.left + 36f, rect.top + 382f, Paint(whiteBold).apply { color = Color.rgb(255, 198, 72); textSize = 90f })
        canvas.drawText(
            LunarCalendar.dayOfWeekVietnamese(today).lowercase().replaceFirstChar { it.uppercase() },
            rect.left + 150f, rect.top + 332f, Paint(whiteBold).apply { textSize = 26f }
        )
        canvas.drawText(
            "T${today.monthValue}/${today.year}",
            rect.left + 150f, rect.top + 362f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 240, 255); textSize = 22f }
        )
        canvas.drawText(
            "ÂL: ${lunar.day}/${lunar.month} · ${lunar.yearCanChi}",
            rect.left + 150f, rect.top + 390f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 232, 175); textSize = 19f }
        )

        // Vietnam Map on right
        val mapRect = RectF(rect.left + rect.width() * 0.56f, rect.top + 64f, rect.right - 16f, rect.bottom - 144f)
        VietnamMapRenderer.draw(canvas, mapRect, weather.cityName, weather.latitude, weather.longitude)

        // Bottom weather strip
        val bar = RectF(rect.left + 26f, rect.bottom - 126f, rect.right - 26f, rect.bottom - 26f)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, bar, 30f, 52)
        canvas.drawText(
            "${WeatherRepository.wmoEmoji(weather.weatherCode)} ${weather.currentTemp}°",
            bar.left + 26f, bar.centerY() + 18f, Paint(whiteBold).apply { textSize = 46f }
        )
        canvas.drawText(
            weather.conditionText, bar.left + 190f, bar.top + 36f, Paint(whiteBold).apply { textSize = 22f }
        )
        canvas.drawText(
            "${weather.maxTemp}°/${weather.minTemp}° · ẩm ${weather.humidity}%",
            bar.left + 190f, bar.top + 66f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 242, 255); textSize = 18f }
        )
        val slots = listOf("Sáng", "Trưa", "Chiều")
        slots.forEachIndexed { idx, label ->
            val sx = bar.right - 220f + idx * 84f
            val hTemp = weather.hourly.getOrNull(idx * 4)?.temperature ?: weather.currentTemp
            canvas.drawText(label, sx, bar.top + 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 17f; textAlign = Paint.Align.CENTER })
            canvas.drawText("${hTemp}°", sx, bar.bottom - 18f, Paint(whiteBold).apply { textSize = 23f; textAlign = Paint.Align.CENTER })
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
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.rgb(8, 18, 42), Color.rgb(18, 36, 78), Color.rgb(10, 14, 34)), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(rect, 38f, 38f, bg)
        // Neon cyber border
        canvas.drawRoundRect(rect, 38f, 38f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 5f
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, Color.rgb(0, 229, 255), Color.rgb(255, 64, 129), Shader.TileMode.CLAMP)
        })
        // HUD brackets
        val neon = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(0, 229, 255); strokeWidth = 5f; style = Paint.Style.STROKE }
        canvas.drawRect(rect.left + 44f, rect.top + 48f, rect.right - 44f, rect.bottom - 48f, neon.apply { alpha = 80 })
        // Center clock module
        val clockBox = RectF(rect.centerX() - 190f, rect.centerY() - 95f, rect.centerX() + 190f, rect.centerY() + 65f)
        canvas.drawRoundRect(clockBox, 26f, 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(185, 8, 28, 68) })
        canvas.drawRoundRect(clockBox, 26f, 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.rgb(0, 229, 255) })
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            clockBox.centerX(), clockBox.centerY() + 36f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 112f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
        )
        canvas.drawText(
            "ROBOT FUTURE HUD · ${weather.cityName.uppercase()}",
            rect.centerX(), rect.top + 96f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(0, 229, 255); textSize = 21f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) }
        )
        canvas.drawText(
            "${today.dayOfMonth}/${today.monthValue}/${today.year}  |  ÂL ${lunar.day}/${lunar.month}  |  ${weather.currentTemp}°C ${weather.conditionText}",
            rect.centerX(), rect.bottom - 88f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 200, 100); textSize = 21f; textAlign = Paint.Align.CENTER }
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
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, style, opacity)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        // Header weather + big clock
        canvas.drawText(
            "${WeatherRepository.wmoEmoji(weather.weatherCode)} ${weather.currentTemp}°C  ${weather.conditionText}",
            rect.left + 32f, rect.top + 66f, Paint(whiteBold).apply { textSize = 26f }
        )
        canvas.drawText(
            "📍 ${weather.cityName} · ${weather.maxTemp}°/${weather.minTemp}°",
            rect.left + 32f, rect.top + 98f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 240, 255); textSize = 19f }
        )
        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            rect.right - 32f, rect.top + 114f, Paint(whiteBold).apply { textSize = 96f; textAlign = Paint.Align.RIGHT }
        )
        canvas.drawText(
            LunarCalendar.dayOfWeekVietnamese(today),
            rect.right - 32f, rect.top + 150f, Paint(whiteBold).apply { textSize = 25f; color = Color.rgb(255, 218, 128); textAlign = Paint.Align.RIGHT }
        )
        // Divider
        canvas.drawLine(rect.left + 28f, rect.top + 178f, rect.right - 28f, rect.top + 178f, Paint().apply { color = Color.argb(90, 255, 255, 255); strokeWidth = 2f })
        // Big day on left + lunar
        canvas.drawText("${today.dayOfMonth}", rect.left + 110f, rect.top + 320f, Paint(whiteBold).apply { textSize = 132f; textAlign = Paint.Align.CENTER })
        canvas.drawText("ÂL ${lunar.day}/${lunar.month}", rect.left + 110f, rect.top + 360f, Paint(whiteBold).apply { textSize = 22f; color = Color.rgb(255, 224, 150); textAlign = Paint.Align.CENTER })
        canvas.drawText("Tháng ${today.monthValue} · ${today.year}", rect.left + 110f, rect.top + 392f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 18f; textAlign = Paint.Align.CENTER })

        // Grid on right
        val gridRect = RectF(rect.left + 210f, rect.top + 204f, rect.right - 24f, rect.bottom - 26f)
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
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 36f, style, opacity)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

        if (compact) {
            canvas.drawText(
                "Tháng ${today.monthValue} - ${today.year}",
                rect.centerX(), rect.top + 48f,
                Paint(whiteBold).apply { textSize = 26f; textAlign = Paint.Align.CENTER }
            )
            drawCalendarGrid(canvas, RectF(rect.left + 24f, rect.top + 66f, rect.right - 24f, rect.bottom - 22f), context, today, compact = true)
        } else {
            val leftW = rect.width() * 0.30f
            val cardRect = RectF(rect.left + 24f, rect.top + 24f, rect.left + leftW, rect.bottom - 24f)
            GlassDrawableRenderer.drawSoftInnerPill(canvas, cardRect, 24f, 48)
            val pill = RectF(cardRect.left + 20f, cardRect.top + 24f, cardRect.right - 20f, cardRect.top + 62f)
            canvas.drawRoundRect(pill, 19f, 19f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 133, 244) })
            canvas.drawText(LunarCalendar.dayOfWeekVietnamese(today), pill.centerX(), pill.centerY() + 8f,
                Paint(whiteBold).apply { textSize = 18f; textAlign = Paint.Align.CENTER })
            canvas.drawText("${today.dayOfMonth}", cardRect.centerX(), cardRect.centerY() + 22f,
                Paint(whiteBold).apply { textSize = 96f; textAlign = Paint.Align.CENTER })
            canvas.drawText("Tháng ${today.monthValue} - ${today.year}", cardRect.centerX(), cardRect.bottom - 76f,
                Paint(whiteBold).apply { textSize = 19f; textAlign = Paint.Align.CENTER })
            canvas.drawText("Âm lịch ${lunar.day}/${lunar.month}", cardRect.centerX(), cardRect.bottom - 48f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 224, 150); textSize = 18f; textAlign = Paint.Align.CENTER })
            canvas.drawText("Năm ${lunar.yearCanChi}", cardRect.centerX(), cardRect.bottom - 22f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 240, 255); textSize = 17f; textAlign = Paint.Align.CENTER })

            val rightRect = RectF(cardRect.right + 18f, rect.top + 24f, rect.right - 22f, rect.bottom - 24f)
            canvas.drawText("Tháng ${today.monthValue} - ${today.year}", rightRect.centerX(), rightRect.top + 28f,
                Paint(whiteBold).apply { textSize = 24f; textAlign = Paint.Align.CENTER })
            drawCalendarGrid(canvas, RectF(rightRect.left, rightRect.top + 44f, rightRect.right, rightRect.bottom), context, today, compact = false)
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
        val headerH = 26f
        val rowH = (bounds.height() - headerH) / 6f
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 255, 240, 210)
            textSize = if (compact) 15f else 18f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        headers.forEachIndexed { c, h ->
            canvas.drawText(h, bounds.left + colW * c + colW / 2f, bounds.top + 18f, headPaint)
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
                canvas.drawCircle(cx, cy, minOf(colW, rowH) * 0.44f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 133, 244) })
            }
            val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (d.dayOfWeek == DayOfWeek.SUNDAY) Color.rgb(255, 180, 160) else Color.WHITE
                textSize = if (compact) 17f else 21f
                textAlign = Paint.Align.CENTER
                typeface = if (d == today) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
            }
            canvas.drawText("$dayNum", cx, cy + if (compact) 4f else 2f, numPaint)
            if (!compact) {
                canvas.drawText(
                    ld.shortLabel, cx, cy + rowH * 0.34f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (ld.day == 1 || ld.day == 15) Color.rgb(255, 214, 102) else Color.argb(175, 255, 255, 255)
                        textSize = 13f; textAlign = Paint.Align.CENTER
                    }
                )
            }
            if (eventStore.hasEventOnDate(d) && d != today) {
                canvas.drawCircle(cx, cy + rowH * 0.40f, 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 214, 102) })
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
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, style, opacity)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        val pillW = if (wide) 180f else 148f
        val pill = RectF(rect.centerX() - pillW / 2f, rect.top + 32f, rect.centerX() + pillW / 2f, rect.top + 72f)
        canvas.drawRoundRect(pill, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 133, 244) })
        canvas.drawText(LunarCalendar.dayOfWeekVietnamese(today), pill.centerX(), pill.centerY() + 8f, Paint(whiteBold).apply { textSize = 21f })

        canvas.drawText("${today.dayOfMonth}", rect.centerX(), rect.centerY() + 34f, Paint(whiteBold).apply { textSize = if (wide) 118f else 108f })
        canvas.drawText("Tháng ${today.monthValue} · ${today.year}", rect.centerX(), rect.bottom - 78f, Paint(whiteBold).apply { textSize = 22f })
        canvas.drawText("Âm lịch: ${lunar.day}/${lunar.month}", rect.centerX(), rect.bottom - 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(125, 212, 255); textSize = 21f; textAlign = Paint.Align.CENTER })
        canvas.drawText("Năm ${lunar.yearCanChi}", rect.centerX(), rect.bottom - 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(245, 235, 215); textSize = 19f; textAlign = Paint.Align.CENTER })
    }

    private fun drawBattery(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context) {
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, style, opacity)
        val m = SystemInfoHelper.read(context)
        drawGaugeRing(canvas, rect.centerX(), rect.top + rect.height() * 0.34f, 68f, m.batteryPercent, Color.rgb(0, 230, 118), "PIN ${m.batteryPercent}%")
        val sub = if (m.isCharging) "Đang sạc · ${m.batteryTempC}°C" else "Nhiệt độ ${m.batteryTempC}°C"
        drawGaugeRing(canvas, rect.centerX(), rect.top + rect.height() * 0.72f, 52f, ((m.batteryTempC / 50f) * 100).toInt().coerceIn(10, 100), Color.rgb(255, 196, 0), sub)
    }

    private fun drawSystem(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context) {
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, style, opacity)
        val m = SystemInfoHelper.read(context)
        val lx = rect.left + rect.width() * 0.28f
        val rx = rect.left + rect.width() * 0.72f
        val ty = rect.top + rect.height() * 0.32f
        val by = rect.top + rect.height() * 0.72f
        drawGaugeRing(canvas, lx, ty, 52f, m.ramUsedPercent, Color.rgb(0, 230, 118), "RAM")
        drawGaugeRing(canvas, rx, ty, 52f, m.storageUsedPercent, Color.rgb(79, 195, 247), "ROM")
        drawGaugeRing(canvas, lx, by, 52f, m.cpuEstimatePercent, Color.rgb(255, 179, 0), "CPU")
        drawGaugeRing(canvas, rx, by, 52f, m.batteryPercent, Color.rgb(129, 199, 132), "PIN")
    }

    private fun drawGaugeRing(canvas: Canvas, cx: Float, cy: Float, r: Float, pct: Int, color: Int, label: String) {
        val oval = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawArc(oval, 0f, 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 10f; this.color = Color.argb(65, 255, 255, 255)
        })
        canvas.drawArc(oval, -90f, 3.6f * pct.coerceIn(0, 100), false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE; strokeWidth = 10f; strokeCap = Paint.Cap.ROUND; this.color = color
        })
        canvas.drawText("$pct%", cx, cy + 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE; textSize = 24f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        canvas.drawText(label, cx, cy + r + 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.argb(235, 255, 255, 255); textSize = 15f; textAlign = Paint.Align.CENTER
        })
    }

    private fun drawCountdownSingle(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context, today: LocalDate) {
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, style, opacity)
        val first = EventStore(context).getUpcomingEvents(1, today).firstOrNull()
        val title = first?.first?.title ?: "Tết Nguyên Đán"
        val target = first?.second ?: today.plusDays(40)
        val days = ChronoUnit.DAYS.between(today, target)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        canvas.drawText(title, rect.centerX(), rect.top + 56f, Paint(whiteBold).apply { textSize = 23f })
        canvas.drawText("$days", rect.centerX(), rect.centerY() + 34f, Paint(whiteBold).apply { textSize = 108f; color = Color.rgb(255, 224, 130) })
        canvas.drawText("ngày nữa", rect.centerX(), rect.bottom - 62f, Paint(whiteBold).apply { textSize = 22f })
        canvas.drawText(target.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), rect.centerX(), rect.bottom - 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(230, 238, 255); textSize = 18f; textAlign = Paint.Align.CENTER })
    }

    private fun drawCountdownList(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context, today: LocalDate) {
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, style, opacity)
        val events = EventStore(context).getUpcomingEvents(3, today)
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        events.forEachIndexed { idx, (ev, date) ->
            val y = rect.top + 64f + idx * 78f
            val days = ChronoUnit.DAYS.between(today, date)
            canvas.drawText(ev.title, rect.left + 32f, y, Paint(whiteBold).apply { textSize = 24f })
            canvas.drawText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), rect.left + 32f, y + 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(200, 255, 255, 255); textSize = 18f })
            canvas.drawText(if (days <= 0) "Hôm nay" else "$days ngày", rect.right - 32f, y + 12f, Paint(whiteBold).apply { textSize = 28f; color = Color.rgb(255, 224, 130); textAlign = Paint.Align.RIGHT })
            if (idx < events.lastIndex) {
                canvas.drawLine(rect.left + 28f, y + 42f, rect.right - 28f, y + 42f, Paint().apply { color = Color.argb(60, 255, 255, 255); strokeWidth = 1.5f })
            }
        }
    }

    private fun drawQrPayment(canvas: Canvas, rect: RectF, style: AppThemeStyle, opacity: Float, context: Context) {
        GlassDrawableRenderer.drawThemedCard(canvas, rect, 38f, style, opacity)
        val store = QrPaymentStore(context)
        val info = store.load()
        val qrSize = (rect.height() - 56f).toInt().coerceAtLeast(120)
        val qrBmp = store.loadQrBitmap(qrSize)
        val qrFrame = RectF(rect.left + 26f, rect.top + 26f, rect.left + 26f + qrSize, rect.top + 26f + qrSize)
        canvas.drawRoundRect(qrFrame, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawBitmap(qrBmp, null, RectF(qrFrame.left + 8f, qrFrame.top + 8f, qrFrame.right - 8f, qrFrame.bottom - 8f), Paint(Paint.ANTI_ALIAS_FLAG))

        val rx = qrFrame.right + 28f
        val bankPill = RectF(rx, rect.top + 38f, rect.right - 28f, rect.top + 86f)
        GlassDrawableRenderer.drawSoftInnerPill(canvas, bankPill, 16f, 65)
        canvas.drawText(info.bankName, bankPill.centerX(), bankPill.centerY() + 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 21f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        canvas.drawText(info.accountNumber, rx, rect.top + 136f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 33f; typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        })
        canvas.drawText(info.accountHolder, rx, rect.top + 178f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 232, 165); textSize = 24f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        canvas.drawText("Quét mã để chuyển khoản (${info.bankShortName})", rx, rect.bottom - 38f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 255, 255, 255); textSize = 18f
        })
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
        val radius = 38f
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) })
        val customPath = prefs.photoWidgetPath
        val customBmp = if (!customPath.isNullOrBlank() && File(customPath).exists()) BitmapFactory.decodeFile(customPath) else null
        if (customBmp != null) {
            canvas.drawBitmap(customBmp, null, rect, Paint(Paint.ANTI_ALIAS_FLAG))
        } else {
            // Warm artistic default gradient backdrop
            canvas.drawRect(rect, Paint().apply {
                shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.rgb(24, 92, 138), Color.rgb(198, 102, 58), Color.rgb(122, 42, 42)),
                    null, Shader.TileMode.CLAMP
                )
            })
            canvas.drawCircle(rect.right - 80f, rect.top + 90f, 110f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(80, 255, 215, 110) })
        }
        // Soft bottom scrim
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
            color = Color.WHITE; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, Color.argb(160, 0, 0, 0))
        }
        val startDate = runCatching { LocalDate.parse(prefs.photoWidgetStartDate) }.getOrDefault(LocalDate.of(2023, 8, 6))
        val daysCount = ChronoUnit.DAYS.between(startDate, today).coerceAtLeast(0)

        if (!wide) {
            canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), rect.centerX(), rect.top + 88f, Paint(whiteBold).apply { textSize = 68f; textAlign = Paint.Align.CENTER })
            canvas.drawText(today.format(DateTimeFormatter.ofPattern("dd/MM")), rect.centerX(), rect.top + 122f, Paint(whiteBold).apply { textSize = 22f; textAlign = Paint.Align.CENTER })
            canvas.drawText("ÂL ${lunar.day}/${lunar.month}", rect.centerX(), rect.bottom - 26f, Paint(whiteBold).apply { textSize = 20f; textAlign = Paint.Align.CENTER })
        } else if (!tall) {
            canvas.drawText(prefs.photoWidgetCaption, rect.left + 32f, rect.bottom - 60f, Paint(whiteBold).apply { textSize = 30f })
            canvas.drawText("Kỷ niệm · $daysCount ngày", rect.left + 32f, rect.bottom - 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 236, 190); textSize = 20f })
            canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), rect.right - 32f, rect.top + 84f, Paint(whiteBold).apply { textSize = 62f; textAlign = Paint.Align.RIGHT })
        } else {
            canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), rect.centerX(), rect.top + 110f, Paint(whiteBold).apply { textSize = 96f; textAlign = Paint.Align.CENTER })
            canvas.drawText(prefs.photoWidgetCaption, rect.centerX(), rect.bottom - 68f, Paint(whiteBold).apply { textSize = 32f; textAlign = Paint.Align.CENTER })
            canvas.drawText("$daysCount ngày bên nhau", rect.centerX(), rect.bottom - 34f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 236, 190); textSize = 22f; textAlign = Paint.Align.CENTER })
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
