package com.weatherclock.vn

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.weatherclock.vn.core.AppPreferences
import com.weatherclock.vn.core.LocationHelper
import com.weatherclock.vn.core.QrPaymentStore
import com.weatherclock.vn.core.WeatherRepository
import com.weatherclock.vn.ui.components.FloatingBottomNavBar
import com.weatherclock.vn.ui.components.ThemedBackdrop
import com.weatherclock.vn.ui.screens.CalendarScreen
import com.weatherclock.vn.ui.screens.ClockScreen
import com.weatherclock.vn.ui.screens.SettingsScreen
import com.weatherclock.vn.ui.screens.WeatherScreen
import com.weatherclock.vn.ui.screens.WidgetGalleryScreen
import com.weatherclock.vn.ui.theme.paletteFor
import com.weatherclock.vn.widgets.WidgetRefreshHelper
import com.weatherclock.vn.widgets.providers.BaseAppWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {

    private var requestedTab = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedTab.intValue = intent?.getIntExtra(BaseAppWidgetProvider.EXTRA_OPEN_TAB, 0) ?: 0

        setContent {
            MaterialTheme {
                DongHoThoiTietRoot(initialTab = requestedTab.intValue)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tab = intent.getIntExtra(BaseAppWidgetProvider.EXTRA_OPEN_TAB, -1)
        if (tab in 0..4) {
            requestedTab.intValue = tab
        }
    }
}

@Composable
private fun DongHoThoiTietRoot(initialTab: Int) {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    val qrStore = remember { QrPaymentStore(context) }
    val scope = rememberCoroutineScope()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var themeStyle by remember { mutableStateOf(prefs.themeStyle) }
    var weather by remember { mutableStateOf(WeatherRepository.getCachedOrDefault(context)) }
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    val palette = paletteFor(themeStyle)

    fun refreshWeatherAndWidgets(showToast: Boolean = false) {
        scope.launch {
            isRefreshing = true
            LocationHelper.updateCityFromLastKnownLocation(context)
            weather = WeatherRepository.fetchLatestWeather(context)
            WidgetRefreshHelper.refreshAll(context)
            refreshTick++
            isRefreshing = false
            if (showToast) {
                Toast.makeText(context, "Đã cập nhật thời tiết", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Initial weather fetch & periodic UI minute tick for clock previews
    LaunchedEffect(Unit) {
        refreshWeatherAndWidgets(showToast = false)
        while (true) {
            delay(60_000L)
            refreshTick++
        }
    }

    val qrImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) { qrStore.importQrImage(uri) }
                WidgetRefreshHelper.refreshAll(context)
                refreshTick++
                val msg = when {
                    result == null -> "Không đọc được ảnh đã chọn"
                    result.scannedSuccessfully && result.autoFilledFields.isNotEmpty() ->
                        "Đã quét QR & tự điền: ${result.autoFilledFields.joinToString(", ")}"
                    result.scannedSuccessfully ->
                        "Đã quét & căn vuông mã QR"
                    else ->
                        "Đã căn vuông ảnh QR (chưa nhận diện được mã VietQR, bạn có thể bấm Sửa TT)"
                }
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    val photoWidgetPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val dir = File(context.filesDir, "photos").apply { mkdirs() }
                val dest = File(dir, "personal_widget.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                prefs.photoWidgetPath = dest.absolutePath
                WidgetRefreshHelper.refreshAll(context)
                refreshTick++
                Toast.makeText(context, "Đã cập nhật ảnh widget cá nhân", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshWeatherAndWidgets(showToast = true)
    }

    val bgLocationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        refreshTick++
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        refreshTick++
    }

    ThemedBackdrop(style = themeStyle, palette = palette) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            when (selectedTab) {
                0 -> ClockScreen(
                    themeStyle = themeStyle,
                    palette = palette,
                    refreshTick = refreshTick,
                    onPickQrImage = { qrImagePicker.launch("image/*") },
                    onQrChanged = { refreshTick++ }
                )

                1 -> CalendarScreen(palette = palette)

                2 -> WeatherScreen(
                    weather = weather,
                    isRefreshing = isRefreshing,
                    palette = palette,
                    onRefresh = { refreshWeatherAndWidgets(showToast = true) }
                )

                3 -> WidgetGalleryScreen(
                    themeStyle = themeStyle,
                    palette = palette,
                    refreshTick = refreshTick,
                    onPickPhotoImage = { photoWidgetPicker.launch("image/*") },
                    onSettingsChanged = { refreshTick++ }
                )

                4 -> SettingsScreen(
                    themeStyle = themeStyle,
                    palette = palette,
                    refreshTick = refreshTick,
                    onThemeSelected = { style ->
                        themeStyle = style
                        prefs.themeStyle = style
                        refreshTick++
                    },
                    onRequestLocation = {
                        locationPermLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onRequestBackgroundLocation = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            bgLocationPermLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        }
                    },
                    onRequestNotification = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }

            FloatingBottomNavBar(
                selectedTab = selectedTab,
                palette = palette,
                onSelect = { selectedTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
