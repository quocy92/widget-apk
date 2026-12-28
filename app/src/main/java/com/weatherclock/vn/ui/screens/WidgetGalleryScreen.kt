package com.weatherclock.vn.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.weatherclock.vn.core.AppPreferences
import com.weatherclock.vn.core.AppThemeStyle
import com.weatherclock.vn.ui.components.ThemedCard
import com.weatherclock.vn.ui.theme.AppPalette
import com.weatherclock.vn.widgets.WidgetRefreshHelper
import com.weatherclock.vn.widgets.render.WidgetBitmapRenderer
import com.weatherclock.vn.widgets.render.WidgetKind

private val WIDGET_CATEGORIES = listOf(
    "Đồng Hồ", "Mã QR", "Lịch Tháng", "Pin", "Đếm ngược", "Hệ thống", "Robot", "Ảnh Cá Nhân"
)

@Composable
fun WidgetGalleryScreen(
    themeStyle: AppThemeStyle,
    palette: AppPalette,
    refreshTick: Int,
    onPickPhotoImage: () -> Unit,
    onSettingsChanged: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    var selectedCategory by remember { mutableStateOf("Đồng Hồ") }
    var expandedKind by remember { mutableStateOf<WidgetKind?>(null) }
    var opacity by remember { mutableFloatStateOf(prefs.widgetOpacity) }
    var heightScale by remember { mutableFloatStateOf(prefs.widgetHeightScale) }
    var photoCaption by remember { mutableStateOf(prefs.photoWidgetCaption) }

    val widgets = remember(selectedCategory) {
        WidgetKind.entries.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Horizontal category filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(WIDGET_CATEGORIES) { cat ->
                val active = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (active) palette.accent else palette.cardBg,
                    border = BorderStroke(1.2.dp, if (active) Color.White.copy(alpha = 0.7f) else palette.cardBorder),
                    modifier = Modifier.clickable { selectedCategory = cat }
                ) {
                    Text(
                        cat,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        color = if (active) Color.White else palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Widget preview cards
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            widgets.forEach { kind ->
                val previewBitmap = remember(kind, themeStyle, opacity, refreshTick) {
                    WidgetBitmapRenderer.render(
                        context = context,
                        kind = kind,
                        widthPx = WidgetBitmapRenderer.defaultWidth(kind),
                        heightPx = WidgetBitmapRenderer.defaultHeight(kind),
                        cellsWidth = WidgetBitmapRenderer.defaultCellsW(kind),
                        cellsHeight = WidgetBitmapRenderer.defaultCellsH(kind),
                        themeOverride = themeStyle
                    )
                }
                val aspect = WidgetBitmapRenderer.defaultWidth(kind).toFloat() /
                    WidgetBitmapRenderer.defaultHeight(kind).toFloat()

                ThemedCard(palette = palette) {
                    Text(
                        text = kind.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (kind == WidgetKind.TET_CLOCK) {
                            "Xem trước (cỡ ${kind.ratioLabel}). Kéo giãn từ 4×2 tới 4×6, nội dung tự thêm bớt theo cỡ"
                        } else {
                            "Xem trước (widget thật, tỷ lệ ${kind.ratioLabel})"
                        },
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = kind.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(aspect.coerceIn(0.8f, 2.4f))
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.height(12.dp))

                    if (kind == WidgetKind.TET_CLOCK) {
                        Button(
                            onClick = {
                                val ok = WidgetRefreshHelper.requestPin(context, kind)
                                Toast.makeText(
                                    context,
                                    if (ok) "Đang mở hộp thoại thêm widget..." else "Nhấn giữ màn hình chính để thêm widget",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                        ) {
                            Text("Thêm Widget ra màn hình chính", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { expandedKind = if (expandedKind == kind) null else kind },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.2.dp, palette.cardBorder)
                            ) {
                                Text(
                                    "Tùy chỉnh · ${kind.title}",
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    fontSize = 13.sp
                                )
                            }
                            Button(
                                onClick = {
                                    val ok = WidgetRefreshHelper.requestPin(context, kind)
                                    Toast.makeText(
                                        context,
                                        if (ok) "Đang mở hộp thoại thêm widget..." else "Nhấn giữ màn hình chính để thêm widget",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                            ) {
                                Text("Thêm", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    AnimatedVisibility(visible = expandedKind == kind) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Độ mờ nền widget: ${(opacity * 100).toInt()}%",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Slider(
                                value = opacity,
                                onValueChange = { opacity = it },
                                onValueChangeFinished = {
                                    prefs.widgetOpacity = opacity
                                    WidgetRefreshHelper.refreshAll(context)
                                    onSettingsChanged()
                                },
                                valueRange = 0.35f..1.0f
                            )
                            Text(
                                "Chiều cao widget: ${(heightScale * 100).toInt()}% (chữ bị kéo cao thì giảm, widget còn lùn thì tăng)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Slider(
                                value = heightScale,
                                onValueChange = { heightScale = it },
                                onValueChangeFinished = {
                                    prefs.widgetHeightScale = heightScale
                                    WidgetRefreshHelper.refreshAll(context)
                                    onSettingsChanged()
                                },
                                valueRange = 1.0f..1.6f
                            )
                            if (kind.category == "Ảnh Cá Nhân") {
                                OutlinedTextField(
                                    value = photoCaption,
                                    onValueChange = { photoCaption = it },
                                    label = { Text("Dòng chữ trên ảnh") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = onPickPhotoImage) {
                                        Text("Chọn ảnh mới")
                                    }
                                    Button(onClick = {
                                        prefs.photoWidgetCaption = photoCaption
                                        WidgetRefreshHelper.refreshAll(context)
                                        onSettingsChanged()
                                        Toast.makeText(context, "Đã lưu chú thích ảnh", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Text("Lưu chữ")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
