package com.weatherclock.vn.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.weatherclock.vn.widgets.WidgetRefreshHelper
import com.weatherclock.vn.workers.WidgetUpdateWorker

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED -> {
                WidgetUpdateWorker.schedule(context)
                WidgetRefreshHelper.refreshAll(context)
            }
        }
    }
}
