package com.weatherclock.vn.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.weatherclock.vn.widgets.providers.*
import com.weatherclock.vn.widgets.render.WidgetKind

object WidgetRefreshHelper {

    fun providerClassFor(kind: WidgetKind): Class<out BaseAppWidgetProvider> = when (kind) {
        WidgetKind.SON_THUY -> SonThuyWidgetProvider::class.java
        WidgetKind.GLASS_3D -> Glass3DClockWidgetProvider::class.java
        WidgetKind.WEATHER_CLOCK -> WeatherClockWidgetProvider::class.java
        WidgetKind.FUTURE_LUXURY -> FutureLuxuryWidgetProvider::class.java
        WidgetKind.TET_CLOCK -> TetClockWidgetProvider::class.java
        WidgetKind.VN_MAP -> VietnamMapWidgetProvider::class.java
        WidgetKind.ROBOT_FUTURE -> RobotFutureWidgetProvider::class.java
        WidgetKind.COMBINED_CALENDAR -> CombinedCalendarWidgetProvider::class.java
        WidgetKind.MONTHLY_CALENDAR -> MonthlyCalendarWidgetProvider::class.java
        WidgetKind.COMPACT_CALENDAR -> CompactCalendarWidgetProvider::class.java
        WidgetKind.TODAY_CARD -> TodayCardWidgetProvider::class.java
        WidgetKind.BATTERY -> BatteryWidgetProvider::class.java
        WidgetKind.SYSTEM -> SystemWidgetProvider::class.java
        WidgetKind.COUNTDOWN_SINGLE -> CountdownSingleWidgetProvider::class.java
        WidgetKind.COUNTDOWN_LIST -> CountdownListWidgetProvider::class.java
        WidgetKind.QR_PAYMENT -> QrPaymentWidgetProvider::class.java
        WidgetKind.PHOTO_2X2 -> Photo2x2WidgetProvider::class.java
        WidgetKind.PHOTO_4X2 -> Photo4x2WidgetProvider::class.java
        WidgetKind.PHOTO_4X4 -> Photo4x4WidgetProvider::class.java
    }

    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        WidgetKind.entries.forEach { kind ->
            val cls = providerClassFor(kind)
            val ids = manager.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }

    fun requestPin(context: Context, kind: WidgetKind): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val component = ComponentName(context, providerClassFor(kind))
        return manager.requestPinAppWidget(component, null, null)
    }
}
