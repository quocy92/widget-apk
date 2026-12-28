package com.weatherclock.vn.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatherclock.vn.core.AppThemeStyle
import com.weatherclock.vn.ui.theme.AppPalette

@Composable
fun ThemedBackdrop(
    style: AppThemeStyle,
    palette: AppPalette,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
        if (style == AppThemeStyle.TET_2027) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 34.dp.toPx()
                val lineColor = Color(0xFFFFD8A8).copy(alpha = 0.08f)
                var x = 0f
                while (x < size.width) {
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(x, 0f),
                        size = androidx.compose.ui.geometry.Size(step / 2f, size.height)
                    )
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(0f, y),
                        size = androidx.compose.ui.geometry.Size(size.width, step / 2f)
                    )
                    y += step
                }
                // Subtle golden glow orbs
                drawCircle(
                    color = Color(0xFFFFC107).copy(alpha = 0.14f),
                    radius = 160.dp.toPx(),
                    center = Offset(size.width * 0.15f, size.height * 0.12f)
                )
                drawCircle(
                    color = Color(0xFFFFAB91).copy(alpha = 0.14f),
                    radius = 180.dp.toPx(),
                    center = Offset(size.width * 0.90f, size.height * 0.80f)
                )
            }
        }
        content()
    }
}

@Composable
fun ThemedCard(
    palette: AppPalette,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius.dp),
        color = palette.cardBg,
        border = BorderStroke(1.5.dp, palette.cardBorder),
        shadowElevation = if (palette.isDark) 0.dp else 4.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun SectionBanner(
    title: String,
    palette: AppPalette,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.cardBg,
            border = BorderStroke(1.5.dp, palette.cardBorder)
        ) {
            Text(
                text = title,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                color = palette.accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                letterSpacing = 0.8.sp
            )
        }
    }
}

data class NavTabItem(
    val index: Int,
    val label: String,
    val icon: ImageVector
)

val APP_NAV_TABS = listOf(
    NavTabItem(0, "Đồng hồ", Icons.Rounded.Schedule),
    NavTabItem(1, "Lịch", Icons.Rounded.CalendarMonth),
    NavTabItem(2, "Thời tiết", Icons.Rounded.WbSunny),
    NavTabItem(3, "Widget", Icons.Rounded.AutoAwesome),
    NavTabItem(4, "Cài đặt", Icons.Rounded.Settings)
)

@Composable
fun FloatingBottomNavBar(
    selectedTab: Int,
    palette: AppPalette,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(26.dp),
        color = palette.navBg,
        border = BorderStroke(1.5.dp, palette.cardBorder),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            APP_NAV_TABS.forEach { tab ->
                val selected = tab.index == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) palette.navActiveBg else Color.Transparent)
                        .clickable { onSelect(tab.index) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) palette.navActiveText else palette.navInactiveText,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.navActiveText else palette.navInactiveText,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
