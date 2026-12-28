package com.weatherclock.vn.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatherclock.vn.BuildConfig
import com.weatherclock.vn.core.AppPreferences
import com.weatherclock.vn.core.AppThemeStyle
import com.weatherclock.vn.core.LocationHelper
import com.weatherclock.vn.ui.components.SectionBanner
import com.weatherclock.vn.ui.components.ThemedCard
import com.weatherclock.vn.ui.theme.AppPalette
import com.weatherclock.vn.widgets.WidgetRefreshHelper

@Composable
fun SettingsScreen(
    themeStyle: AppThemeStyle,
    palette: AppPalette,
    refreshTick: Int,
    onThemeSelected: (AppThemeStyle) -> Unit,
    onRequestLocation: () -> Unit,
    onRequestBackgroundLocation: () -> Unit,
    onRequestNotification: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    var autoUpdate by remember { mutableStateOf(prefs.autoCheckUpdates) }
    var wifiOnly by remember { mutableStateOf(prefs.wifiOnlyUpdate) }

    val hasLoc = remember(refreshTick) { LocationHelper.hasLocationPermission(context) }
    val hasBgLoc = remember(refreshTick) { LocationHelper.hasBackgroundLocationPermission(context) }
    val hasNotif = remember(refreshTick) { LocationHelper.hasNotificationPermission(context) }
    val pm = remember { context.getSystemService(Context.POWER_SERVICE) as PowerManager }
    val isBatteryUnrestricted = remember(refreshTick) { pm.isIgnoringBatteryOptimizations(context.packageName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionBanner("GIAO DIỆN", palette)

        AppThemeStyle.entries.forEach { option ->
            val selected = option == themeStyle
            ThemedCard(
                palette = palette,
                cornerRadius = 20,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(option.title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
                        Spacer(Modifier.height(2.dp))
                        Text(option.description, fontSize = 13.sp, color = palette.textSecondary)
                    }
                    Button(
                        onClick = {
                            onThemeSelected(option)
                            WidgetRefreshHelper.refreshAll(context)
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) palette.accent else palette.accentSoft,
                            contentColor = if (selected) Color.White else palette.textPrimary
                        )
                    ) {
                        Text(if (selected) "✓ Đang dùng" else "Chọn", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        SectionBanner("QUYỀN ỨNG DỤNG", palette)

        ThemedCard(palette = palette) {
            Text(
                "Cấp đủ quyền để thời tiết, vị trí và thông báo luôn cập nhật đúng.",
                fontSize = 13.sp,
                color = palette.textSecondary
            )
            Spacer(Modifier.height(12.dp))

            PermissionRow(
                title = "Vị trí",
                desc = "Thời tiết tự động theo vị trí hiện tại của bạn",
                granted = hasLoc,
                grantedText = "Đã cấp",
                missingText = "Chưa cấp",
                buttonText = if (hasLoc) null else "Cấp quyền",
                palette = palette,
                onClick = onRequestLocation
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = palette.cardBorder.copy(alpha = 0.5f))

            PermissionRow(
                title = "Vị trí chạy nền",
                desc = "Chọn \"Luôn cho phép\" để widget cập nhật vị trí khi đóng app",
                granted = hasBgLoc,
                grantedText = "Đã cấp",
                missingText = "Chưa cấp",
                buttonText = if (hasBgLoc) null else "Cấp quyền",
                palette = palette,
                onClick = onRequestBackgroundLocation
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = palette.cardBorder.copy(alpha = 0.5f))

            PermissionRow(
                title = "Thông báo",
                desc = "Nhắc sự kiện lịch và thông báo của app",
                granted = hasNotif,
                grantedText = "Đã cấp",
                missingText = "Chưa cấp",
                buttonText = if (hasNotif) null else "Cấp quyền",
                palette = palette,
                onClick = onRequestNotification
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = palette.cardBorder.copy(alpha = 0.5f))

            PermissionRow(
                title = "Không giới hạn pin",
                desc = "Tránh hệ thống dừng widget ở chế độ nền",
                granted = isBatteryUnrestricted,
                grantedText = "Không giới hạn",
                missingText = "Đang giới hạn",
                buttonText = "Mở cài đặt tối ưu pin",
                palette = palette,
                onClick = {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    runCatching { context.startActivity(intent) }
                        .onFailure { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                }
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.2.dp, palette.cardBorder)
            ) {
                Text("⚙️ Cài đặt ứng dụng hệ thống", color = palette.textPrimary, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(6.dp))
        SectionBanner("CẬP NHẬT ỨNG DỤNG", palette)

        ThemedCard(palette = palette) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Phiên bản đang dùng", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text("Bạn đang dùng bản mới nhất ✓", fontSize = 13.sp, color = palette.positive, fontWeight = FontWeight.SemiBold)
                }
                Text("v${BuildConfig.VERSION_NAME}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = palette.accent)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    Toast.makeText(context, "Đang dùng phiên bản mới nhất v${BuildConfig.VERSION_NAME}", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.2.dp, palette.cardBorder)
            ) {
                Text("Kiểm tra cập nhật", color = palette.textPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tự kiểm tra khi mở app", fontSize = 14.sp, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                Switch(
                    checked = autoUpdate,
                    onCheckedChange = {
                        autoUpdate = it
                        prefs.autoCheckUpdates = it
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Chỉ tải khi có Wi-Fi", fontSize = 14.sp, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                Switch(
                    checked = wifiOnly,
                    onCheckedChange = {
                        wifiOnly = it
                        prefs.wifiOnlyUpdate = it
                    }
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            "Đồng hồ Thời tiết · v${BuildConfig.VERSION_NAME}\nMã nguồn mở · Dự báo thời tiết Open-Meteo",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    desc: String,
    granted: Boolean,
    grantedText: String,
    missingText: String,
    buttonText: String?,
    palette: AppPalette,
    onClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
                Text(desc, fontSize = 12.sp, color = palette.textSecondary)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (granted) palette.positive.copy(alpha = 0.16f) else palette.warning.copy(alpha = 0.18f)
            ) {
                Text(
                    if (granted) "✓ $grantedText" else "⚠ $missingText",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (granted) palette.positive else palette.warning
                )
            }
        }
        if (buttonText != null) {
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.2.dp, palette.cardBorder)
            ) {
                Text(buttonText, color = palette.textPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
