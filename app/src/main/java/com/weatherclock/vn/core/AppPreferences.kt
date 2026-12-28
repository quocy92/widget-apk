package com.weatherclock.vn.core

import android.content.Context
import android.content.SharedPreferences

enum class AppThemeStyle(
    val id: String,
    val title: String,
    val description: String,
    val isDark: Boolean
) {
    LIQUID_GLASS_3D(
        id = "glass_3d",
        title = "Liquid Glass 3D",
        description = "Mặc định: kính dày, khối nổi, viền sáng rõ",
        isDark = true
    ),
    LIQUID_GLASS_WEBGL(
        id = "glass_webgl",
        title = "Liquid Glass WebGL",
        description = "Kính trong, mép khúc xạ mỏng, viền sáng mảnh",
        isDark = true
    ),
    LIQUID_GLASS_SLAB(
        id = "glass_slab",
        title = "Liquid Glass Slab",
        description = "Tấm kính trong, góc cong mượt, hai cạnh bên đèn nổi khối",
        isDark = true
    ),
    LIQUID_GLASS_CLEAR(
        id = "glass_clear",
        title = "Liquid Glass Clear",
        description = "Trong suốt 100%, viền kính mảnh cong 3D",
        isDark = true
    ),
    TET_2027(
        id = "tet_2027",
        title = "Tết 2027",
        description = "Nền ca rô đỏ, thẻ kem viền chỉ, hoa mai, hoa đào, dê Đinh Mùi",
        isDark = false
    );

    companion object {
        fun fromId(id: String?): AppThemeStyle =
            entries.firstOrNull { it.id == id } ?: TET_2027
    }
}

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var themeStyle: AppThemeStyle
        get() = AppThemeStyle.fromId(prefs.getString(KEY_THEME, AppThemeStyle.TET_2027.id))
        set(value) = prefs.edit().putString(KEY_THEME, value.id).apply()

    var autoCheckUpdates: Boolean
        get() = prefs.getBoolean(KEY_AUTO_UPDATE, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_UPDATE, value).apply()

    var wifiOnlyUpdate: Boolean
        get() = prefs.getBoolean(KEY_WIFI_ONLY, false)
        set(value) = prefs.edit().putBoolean(KEY_WIFI_ONLY, value).apply()

    var cityName: String
        get() = prefs.getString(KEY_CITY_NAME, "TP. Hồ Chí Minh") ?: "TP. Hồ Chí Minh"
        set(value) = prefs.edit().putString(KEY_CITY_NAME, value).apply()

    var latitude: Double
        get() = prefs.getFloat(KEY_LAT, 10.8231f).toDouble()
        set(value) = prefs.edit().putFloat(KEY_LAT, value.toFloat()).apply()

    var longitude: Double
        get() = prefs.getFloat(KEY_LON, 106.6297f).toDouble()
        set(value) = prefs.edit().putFloat(KEY_LON, value.toFloat()).apply()

    var widgetOpacity: Float
        get() = prefs.getFloat(KEY_WIDGET_OPACITY, 0.90f)
        set(value) = prefs.edit().putFloat(KEY_WIDGET_OPACITY, value.coerceIn(0.35f, 1.0f)).apply()

    var widgetHeightScale: Float
        get() = prefs.getFloat(KEY_WIDGET_HEIGHT, 1.35f)
        set(value) = prefs.edit().putFloat(KEY_WIDGET_HEIGHT, value.coerceIn(1.0f, 1.6f)).apply()

    var photoWidgetCaption: String
        get() = prefs.getString(KEY_PHOTO_CAPTION, "Gia đình mình ♥") ?: "Gia đình mình ♥"
        set(value) = prefs.edit().putString(KEY_PHOTO_CAPTION, value).apply()

    var photoWidgetStartDate: String
        get() = prefs.getString(KEY_PHOTO_START_DATE, "2023-08-06") ?: "2023-08-06"
        set(value) = prefs.edit().putString(KEY_PHOTO_START_DATE, value).apply()

    var photoWidgetPath: String?
        get() = prefs.getString(KEY_PHOTO_PATH, null)
        set(value) = prefs.edit().putString(KEY_PHOTO_PATH, value).apply()

    var cachedWeatherJson: String?
        get() = prefs.getString(KEY_WEATHER_CACHE, null)
        set(value) = prefs.edit().putString(KEY_WEATHER_CACHE, value).apply()

    companion object {
        private const val PREFS_NAME = "weather_clock_prefs"
        private const val KEY_THEME = "theme_style"
        private const val KEY_AUTO_UPDATE = "auto_check_update"
        private const val KEY_WIFI_ONLY = "wifi_only_update"
        private const val KEY_CITY_NAME = "city_name"
        private const val KEY_LAT = "latitude"
        private const val KEY_LON = "longitude"
        private const val KEY_WIDGET_OPACITY = "widget_opacity"
        private const val KEY_WIDGET_HEIGHT = "widget_height_scale"
        private const val KEY_PHOTO_CAPTION = "photo_caption"
        private const val KEY_PHOTO_START_DATE = "photo_start_date"
        private const val KEY_PHOTO_PATH = "photo_path"
        private const val KEY_WEATHER_CACHE = "weather_cache_json"
    }
}
