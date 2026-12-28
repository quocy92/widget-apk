package com.weatherclock.vn.widgets.providers

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews
import com.weatherclock.vn.MainActivity
import com.weatherclock.vn.R
import com.weatherclock.vn.core.AppPreferences
import com.weatherclock.vn.widgets.render.WidgetBitmapRenderer
import com.weatherclock.vn.widgets.render.WidgetKind
import kotlin.math.max
import kotlin.math.roundToInt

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
            val ids = mgr.getAppWidgetIds(ComponentName(context, this::class.java))
            onUpdate(context, mgr, ids)
        }
    }

    private fun updateSingleWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
        val (dpW, reportedH) = resolveExactWidgetDp(context, options)
        // Một số launcher báo chiều cao thấp hơn ô thật, làm widget bị lùn: bù theo cài đặt
        val isPortrait = context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
        val dpH = if (isPortrait) reportedH * AppPreferences(context).widgetHeightScale else reportedH

        val cellsW = ((dpW + 30f) / 70f).roundToInt().coerceIn(2, 6)
        val cellsH = ((dpH + 30f) / 70f).roundToInt().coerceIn(2, 6)

        // Render bitmap at the exact aspect ratio of the launcher slot (zero stretching!)
        val maxRenderSide = 1040f
        val aspect = (dpW / dpH.coerceAtLeast(1f)).coerceIn(0.4f, 4.0f)
        val targetW: Int
        val targetH: Int
        if (aspect >= 1f) {
            targetW = (dpW * 2.2f).coerceIn(480f, maxRenderSide).roundToInt()
            targetH = (targetW / aspect).coerceAtLeast(180f).roundToInt()
        } else {
            targetH = (dpH * 2.2f).coerceIn(480f, maxRenderSide).roundToInt()
            targetW = (targetH * aspect).coerceAtLeast(220f).roundToInt()
        }

        val bitmap = WidgetBitmapRenderer.render(
            context = context,
            kind = kind,
            widthPx = targetW,
            heightPx = targetH,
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

    private fun resolveExactWidgetDp(context: Context, options: Bundle): Pair<Float, Float> {
        val isLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            @Suppress("DEPRECATION")
            val sizes: ArrayList<SizeF>? = options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES)
            if (!sizes.isNullOrEmpty()) {
                val chosen = if (isLandscape) {
                    sizes.maxByOrNull { it.width }
                } else {
                    sizes.maxByOrNull { it.height }
                } ?: sizes.first()
                if (chosen.width > 40f && chosen.height > 40f) {
                    return chosen.width to chosen.height
                }
            }
        }

        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).toFloat()
        val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0).toFloat()
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0).toFloat()
        val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0).toFloat()

        val w = if (isLandscape) max(maxW, minW) else if (minW > 0f) minW else maxW
        val h = if (isLandscape) if (minH > 0f) minH else maxH else max(maxH, minH)

        if (w > 40f && h > 40f) {
            return w to h
        }
        return WidgetBitmapRenderer.defaultWidth(kind).toFloat() / 2f to
            WidgetBitmapRenderer.defaultHeight(kind).toFloat() / 2f
    }

    companion object {
        const val ACTION_REFRESH_WIDGETS = "com.weatherclock.vn.ACTION_REFRESH_WIDGETS"
        const val EXTRA_OPEN_TAB = "extra_open_tab"
    }
}
