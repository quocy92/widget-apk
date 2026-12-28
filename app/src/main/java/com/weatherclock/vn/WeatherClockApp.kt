package com.weatherclock.vn

import android.app.Application
import com.weatherclock.vn.workers.WidgetUpdateWorker

class WeatherClockApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WidgetUpdateWorker.schedule(this)
    }
}
