package com.weatherclock.vn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatherclock.vn.core.WeatherData
import com.weatherclock.vn.core.WeatherRepository
import com.weatherclock.vn.ui.components.ThemedCard
import com.weatherclock.vn.ui.theme.AppPalette

@Composable
fun WeatherScreen(
    weather: WeatherData,
    isRefreshing: Boolean,
    palette: AppPalette,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero current weather
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${weather.currentTemp}°",
                    fontSize = 84.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(Modifier.width(12.dp))
                Text(WeatherRepository.wmoEmoji(weather.weatherCode), fontSize = 54.sp)
            }
            Text(
                weather.cityName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                weather.conditionText,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White.copy(alpha = 0.95f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Cao ${weather.maxTemp}° · Thấp ${weather.minTemp}° · Cảm giác ${weather.feelsLike}°",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        "Cập nhật: ${weather.updatedAt}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Button(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.cardBg, contentColor = palette.textPrimary)
                ) {
                    Text(if (isRefreshing) "Đang tải..." else "Làm mới", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Hourly forecast horizontal strip
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(weather.hourly) { item ->
                Surface(
                    modifier = Modifier.width(72.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.2.dp, palette.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(item.label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, maxLines = 1)
                        Text(WeatherRepository.wmoEmoji(item.weatherCode), fontSize = 24.sp)
                        Text("${item.temperature}°", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
                    }
                }
            }
        }

        // 24h temperature curve chart
        ThemedCard(palette = palette) {
            val minH = weather.hourly.minOfOrNull { it.temperature } ?: weather.minTemp
            val maxH = weather.hourly.maxOfOrNull { it.temperature } ?: weather.maxTemp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Xu hướng 24 giờ", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = palette.textPrimary)
                Text("${minH}° – ${maxH}°", fontSize = 13.sp, color = palette.textSecondary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            val points = weather.hourly.take(12)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .padding(horizontal = 8.dp)
            ) {
                if (points.size >= 2) {
                    val range = (maxH - minH).coerceAtLeast(1).toFloat()
                    val stepX = size.width / (points.size - 1)
                    val coords = points.mapIndexed { idx, p ->
                        val norm = (p.temperature - minH) / range
                        Offset(idx * stepX, size.height - 20f - norm * (size.height - 46f))
                    }
                    val path = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 0 until coords.lastIndex) {
                            val p0 = coords[i]
                            val p1 = coords[i + 1]
                            val cx = (p0.x + p1.x) / 2f
                            cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFFD9985A),
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                    coords.forEachIndexed { idx, pt ->
                        if (idx == 0 || idx == coords.size / 2 || idx == coords.lastIndex) {
                            drawCircle(color = Color.White, radius = 9f, center = pt)
                            drawCircle(color = Color(0xFFD9985A), radius = 6f, center = pt)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(0, 4, 8, points.lastIndex.coerceAtLeast(0)).distinct().forEach { idx ->
                    val label = points.getOrNull(idx)?.label ?: ""
                    Text(label, fontSize = 11.sp, color = palette.textSecondary)
                }
            }
        }

        // 7-day forecast
        Text(
            "Dự báo 7 ngày tới",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp
        )
        val weekMin = weather.daily.minOfOrNull { it.minTemp } ?: weather.minTemp
        val weekMax = weather.daily.maxOfOrNull { it.maxTemp } ?: weather.maxTemp
        val weekRange = (weekMax - weekMin).coerceAtLeast(1).toFloat()

        weather.daily.forEach { day ->
            ThemedCard(
                palette = palette,
                cornerRadius = 18,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(80.dp)) {
                        Text(day.dayLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.textPrimary)
                        Text(day.dateShort, fontSize = 12.sp, color = palette.textSecondary)
                    }
                    Column(
                        modifier = Modifier.width(46.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(WeatherRepository.wmoEmoji(day.weatherCode), fontSize = 22.sp)
                        if (day.rainProbability > 0) {
                            Text("${day.rainProbability}%", fontSize = 10.sp, color = palette.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("${day.minTemp}°", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.width(34.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(palette.textSecondary.copy(alpha = 0.2f))
                    ) {
                        val startFrac = ((day.minTemp - weekMin) / weekRange).coerceIn(0f, 0.9f)
                        val endFrac = ((day.maxTemp - weekMin) / weekRange).coerceIn(startFrac + 0.1f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(endFrac)
                                .padding(start = (startFrac * 100).dp.coerceAtMost(60.dp))
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF90CAF9), Color(0xFFFFB74D), Color(0xFFE65100))
                                    )
                                )
                        )
                    }
                    Text(
                        "${day.maxTemp}°",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(34.dp)
                    )
                }
            }
        }

        // Today details grid
        ThemedCard(palette = palette) {
            Text("THÔNG TIN HÔM NAY", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = palette.accent, letterSpacing = 0.6.sp)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                WeatherMetric("🌡️ Cảm nhận", "${weather.feelsLike}°", "Nhiệt độ cảm nhận", palette, Modifier.weight(1f))
                WeatherMetric("💧 Độ ẩm", "${weather.humidity}%", "Độ ẩm tương đối", palette, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                WeatherMetric("🌬️ Gió", "${weather.windSpeedKmh} km/h", weather.windDirectionLabel, palette, Modifier.weight(1f))
                WeatherMetric("☔ Khả năng mưa", "${weather.rainProbability}%", "Cao nhất hôm nay", palette, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.6f))
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(weather.sunrise, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = palette.textPrimary)
                    Text("Bình minh", fontSize = 12.sp, color = palette.textSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(weather.sunset, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = palette.textPrimary)
                    Text("Hoàng hôn", fontSize = 12.sp, color = palette.textSecondary)
                }
            }
        }

        Text(
            "Dữ liệu: Open-Meteo",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun WeatherMetric(
    label: String,
    value: String,
    subtitle: String,
    palette: AppPalette,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(end = 8.dp)) {
        Text(label, fontSize = 13.sp, color = palette.textSecondary, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
        Text(subtitle, fontSize = 11.sp, color = palette.textSecondary)
    }
}
