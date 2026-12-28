package com.weatherclock.vn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.weatherclock.vn.core.AppThemeStyle
import com.weatherclock.vn.core.QrPaymentInfo
import com.weatherclock.vn.core.QrPaymentStore
import com.weatherclock.vn.ui.components.ThemedCard
import com.weatherclock.vn.ui.theme.AppPalette
import com.weatherclock.vn.widgets.WidgetRefreshHelper
import com.weatherclock.vn.widgets.render.WidgetBitmapRenderer
import com.weatherclock.vn.widgets.render.WidgetKind

@Composable
fun ClockScreen(
    themeStyle: AppThemeStyle,
    palette: AppPalette,
    refreshTick: Int,
    onPickQrImage: () -> Unit,
    onQrChanged: () -> Unit
) {
    val context = LocalContext.current
    val qrStore = remember { QrPaymentStore(context) }
    var qrInfo by remember(refreshTick) { mutableStateOf(qrStore.load()) }
    var showZoomQr by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    val widgetPreview = remember(themeStyle, refreshTick) {
        WidgetBitmapRenderer.render(context, WidgetKind.SON_THUY, 720, 480, 4, 3, themeStyle)
    }
    val qrBitmap = remember(qrInfo, refreshTick) {
        qrStore.loadQrBitmap(512)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Real widget preview card
        ThemedCard(palette = palette) {
            Text(
                text = "Xem trước (widget thật)",
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(Modifier.height(12.dp))
            Image(
                bitmap = widgetPreview.asImageBitmap(),
                contentDescription = "Xem trước Sơn Thủy Widget",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 2f)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // Mã QR nhận tiền card
        ThemedCard(palette = palette) {
            Text(
                text = "Mã QR nhận tiền",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = palette.textPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Text(
                    text = "${qrInfo.bankShortName} · ${qrInfo.bankName}",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    color = Color(0xFFB71C1C),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier
                    .size(220.dp)
                    .aspectRatio(1f)
                    .align(Alignment.CenterHorizontally)
                    .clickable { showZoomQr = true },
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, palette.cardBorder),
                shadowElevation = 4.dp
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "Mã QR nhận tiền",
                    modifier = Modifier
                        .fillMaxSize()
                        .aspectRatio(1f)
                        .padding(14.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Chạm vào mã để phóng to · Chọn ảnh QR sẽ tự quét & căn vuông",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = palette.textSecondary,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(14.dp))
            InfoRow("Ngân hàng:", qrInfo.bankName, palette)
            InfoRow("Chủ tài khoản:", qrInfo.accountHolder, palette)
            InfoRow("Số tài khoản:", qrInfo.accountNumber, palette)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPickQrImage,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, palette.cardBorder)
                ) {
                    Text("Đổi ảnh", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { showEditDialog = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, palette.cardBorder)
                ) {
                    Text("Sửa TT", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        qrStore.clearCustomImage()
                        qrInfo = qrStore.load()
                        WidgetRefreshHelper.refreshAll(context)
                        onQrChanged()
                    },
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, palette.cardBorder)
                ) {
                    Text("Xóa", color = palette.accent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showZoomQr) {
        Dialog(onDismissRequest = { showZoomQr = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(qrInfo.bankName, fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
                    Text("${qrInfo.accountHolder} · ${qrInfo.accountNumber}", fontSize = 13.sp, color = Color.DarkGray)
                    Spacer(Modifier.height(12.dp))
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR phóng to",
                        modifier = Modifier.size(260.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = { showZoomQr = false }) {
                        Text("Đóng")
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditQrDialog(
            initial = qrInfo,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                qrStore.save(updated)
                qrInfo = qrStore.load()
                WidgetRefreshHelper.refreshAll(context)
                onQrChanged()
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, palette: AppPalette) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = palette.textSecondary, fontSize = 14.sp)
        Text(value, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun EditQrDialog(
    initial: QrPaymentInfo,
    onDismiss: () -> Unit,
    onSave: (QrPaymentInfo) -> Unit
) {
    var bankName by remember { mutableStateOf(initial.bankName) }
    var bankShort by remember { mutableStateOf(initial.bankShortName) }
    var holder by remember { mutableStateOf(initial.accountHolder) }
    var number by remember { mutableStateOf(initial.accountNumber) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cập nhật thông tin QR", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text("Tên ngân hàng") }, singleLine = true)
                OutlinedTextField(value = bankShort, onValueChange = { bankShort = it }, label = { Text("Mã viết tắt (VD: TCB, VCB)") }, singleLine = true)
                OutlinedTextField(value = holder, onValueChange = { holder = it }, label = { Text("Chủ tài khoản") }, singleLine = true)
                OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Số tài khoản") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(initial.copy(bankName = bankName, bankShortName = bankShort, accountHolder = holder, accountNumber = number))
            }) { Text("Lưu") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
