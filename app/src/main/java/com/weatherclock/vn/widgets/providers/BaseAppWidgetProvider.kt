package com.weatherclock.vn.widgets.providers

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import com.weatherclock.vn.MainActivity
import com.weatherclock.vn.R
import com.weatherclock.vn.widgets.render.WidgetBitmapRenderer
import com.weatherclock.vn.widgets.render.WidgetKind

abstract class BaseAppWidgetProvider(
    private val kind: WidgetKind,
    private val targetTabIndex: Int = 0
) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateSingleWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGETS || intent.action == Intent.ACTION_BATTERY_CHANGED) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(android.content.ComponentName(context, this::class.java))
            onUpdate(context, mgr, ids)
        }
    }

    private fun updateSingleWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)

        val cellsW = if (minW > 0) ((minW + 30) / 70).coerceIn(2, 6) else WidgetBitmapRenderer.defaultCellsW(kind)
        val effectiveH = maxOf(minH, maxH)
        val cellsH = if (effectiveH > 0) ((effectiveH + 30) / 70).coerceIn(2, 6) else WidgetBitmapRenderer.defaultCellsH(kind)

        val renderW = if (minW > 0) (minW * 2.4f).toInt().coerceIn(280, 960) else WidgetBitmapRenderer.defaultWidth(kind)
        val renderH = when (kind) {
            WidgetKind.TET_CLOCK -> when {
                cellsHeightClamp(cellsH) <= 2 -> 250
                cellsHeightClamp(cellsH) == 3 -> 380
                cellsHeightClamp(cellsH) == 4 -> 580
                cellsHeightClamp(cellsH) == 5 -> 740
                else -> 920
            }
            else -> if (minH > 0) (minH * 2.4f).toInt().coerceIn(240, 1080) else WidgetBitmapRenderer.defaultHeight(kind)
        }

        val bitmap = WidgetBitmapRenderer.render(
            context = context,
            kind = kind,
            widthPx = renderW,
            heightPx = renderH,
            cellsWidth = cellsW,
            cellsHeight = cellsH
        )

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, targetTabIndex)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            kind.ordinal,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val views = RemoteViews(context.packageName, R.layout.widget_bitmap_container).apply {
            setImageViewBitmap(R.id.widget_image, bitmap)
            setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun cellsHeightClamp(cellsH: Int): Int = cellsH.coerceIn(2, 6)

    companion object {
        const val ACTION_REFRESH_WIDGETS = "com.weatherclock.vn.ACTION_REFRESH_WIDGETS"
        const val EXTRA_OPEN_TAB = "extra_open_tab"
    }
}
