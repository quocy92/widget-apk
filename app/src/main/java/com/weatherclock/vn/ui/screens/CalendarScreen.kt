package com.weatherclock.vn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.weatherclock.vn.core.CalendarEvent
import com.weatherclock.vn.core.CalendarEventType
import com.weatherclock.vn.core.EventStore
import com.weatherclock.vn.core.LunarCalendar
import com.weatherclock.vn.ui.components.ThemedCard
import com.weatherclock.vn.ui.theme.AppPalette
import com.weatherclock.vn.widgets.WidgetRefreshHelper
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun CalendarScreen(palette: AppPalette) {
    val context = LocalContext.current
    val eventStore = remember { EventStore(context) }
    val today = remember { LocalDate.now() }
    val scope = rememberCoroutineScope()

    var subTab by remember { mutableIntStateOf(0) } // 0 = Lịch ngày, 1 = Lịch tháng
    var selectedDate by remember { mutableStateOf(today) }
    var displayMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var showAddEvent by remember { mutableStateOf(false) }
    var eventVersion by remember { mutableIntStateOf(0) }

    val basePage = 500
    val pagerState = rememberPagerState(initialPage = basePage, pageCount = { 1000 })

    LaunchedEffect(pagerState.currentPage) {
        selectedDate = today.plusDays((pagerState.currentPage - basePage).toLong())
        displayMonth = YearMonth.from(selectedDate)
    }

    val upcoming = remember(eventVersion, today) {
        eventStore.getUpcomingEvents(5, today)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Segmented toggle: Lịch ngày / Lịch tháng
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = palette.cardBg.copy(alpha = 0.72f),
            border = BorderStroke(1.5.dp, palette.cardBorder)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("Lịch ngày", "Lịch tháng").forEachIndexed { idx, label ->
                    val active = subTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (active) palette.accent else Color.Transparent)
                            .clickable { subTab = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (active) Color.White else palette.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        // Action pills: Về hôm nay / Thêm sự kiện
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    selectedDate = today
                    displayMonth = YearMonth.from(today)
                    scope.launch { pagerState.animateScrollToPage(basePage) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.cardBg, contentColor = palette.textPrimary),
                border = BorderStroke(1.dp, palette.cardBorder),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Về hôm nay", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = { showAddEvent = true },
                colors = ButtonDefaults.buttonColors(containerColor = palette.cardBg, contentColor = palette.textPrimary),
                border = BorderStroke(1.dp, palette.cardBorder),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Thêm sự kiện", fontWeight = FontWeight.Bold)
            }
        }

        // Month header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { displayMonth = displayMonth.minusMonths(1) }) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Tháng trước", tint = Color.White)
            }
            Text(
                text = "Tháng ${displayMonth.monthValue} · ${displayMonth.year}",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            IconButton(onClick = { displayMonth = displayMonth.plusMonths(1) }) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Tháng sau", tint = Color.White)
            }
        }

        if (subTab == 0) {
            // Daily tear-off calendar block card with swipe
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val date = today.plusDays((page - basePage).toLong())
                DailyCalendarCard(date = date, palette = palette)
            }
            Text(
                text = "‹ vuốt để lật sang ngày khác ›",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp
            )
        } else {
            // Monthly calendar grid
            ThemedCard(palette = palette) {
                val headers = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
                Row(modifier = Modifier.fillMaxWidth()) {
                    headers.forEach { h ->
                        Text(
                            h,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = palette.textSecondary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                val firstDay = displayMonth.atDay(1)
                val offset = firstDay.dayOfWeek.value - 1
                val daysInMonth = displayMonth.lengthOfMonth()
                val totalCells = ((offset + daysInMonth + 6) / 7) * 7
                for (row in 0 until (totalCells / 7)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val idx = row * 7 + col
                            val dNum = idx - offset + 1
                            if (dNum !in 1..daysInMonth) {
                                Spacer(Modifier.weight(1f).height(52.dp))
                            } else {
                                val d = displayMonth.atDay(dNum)
                                val ld = LunarCalendar.fromSolar(d)
                                val isSelected = d == selectedDate
                                val isToday = d == today
                                val isSpecialLunar = ld.day == 1 || ld.day == 15
                                val hasEvent = remember(eventVersion, d) { eventStore.hasEventOnDate(d) }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isSelected -> palette.accent
                                                isSpecialLunar -> palette.accentSoft
                                                isToday -> palette.accent.copy(alpha = 0.2f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { selectedDate = d },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "$dNum",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (isSelected) Color.White else palette.textPrimary
                                        )
                                        Text(
                                            if (ld.day == 15) "Rằm 15" else ld.shortLabel,
                                            fontSize = 10.sp,
                                            color = when {
                                                isSelected -> Color.White.copy(alpha = 0.9f)
                                                isSpecialLunar -> palette.accent
                                                else -> palette.textSecondary
                                            }
                                        )
                                        if (hasEvent && !isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.accent)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "• Mùng 1   • Rằm   • Có sự kiện",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
            }

            // Selected day detail card
            val selLunar = LunarCalendar.fromSolar(selectedDate)
            ThemedCard(palette = palette) {
                Text(
                    text = "${LunarCalendar.dayOfWeekVietnamese(selectedDate).lowercase().replaceFirstChar { it.uppercase() }}, " +
                        selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Âm lịch: ${selLunar.day}/${selLunar.month}, năm ${selLunar.yearCanChi}",
                    color = palette.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    "Ngày ${selLunar.dayCanChi}, tháng ${selLunar.monthCanChi} · Tiết ${selLunar.solarTerm}",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Hợp việc: ${selLunar.goodFor}",
                    color = palette.textPrimary,
                    fontSize = 13.sp
                )
            }

            // Next holiday banner
            upcoming.firstOrNull()?.let { (ev, solarDate) ->
                val lDate = LunarCalendar.fromSolar(solarDate)
                ThemedCard(palette = palette) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("DỊP SẮP TỚI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            Text(ev.title, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
                            Text(
                                "${LunarCalendar.dayOfWeekVietnamese(solarDate).lowercase().replaceFirstChar { it.uppercase() }}, " +
                                    solarDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                                color = palette.textSecondary, fontSize = 13.sp
                            )
                            Text(
                                "${lDate.day} tháng ${lDate.month}, năm ${lDate.yearCanChi}",
                                color = palette.textSecondary, fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(palette.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.accent)
                        }
                    }
                }
            }

            // Upcoming events list
            ThemedCard(palette = palette) {
                Text("Sự kiện sắp tới", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary)
                Spacer(Modifier.height(8.dp))
                upcoming.forEach { (ev, solarDate) ->
                    val ld = LunarCalendar.fromSolar(solarDate)
                    val daysLeft = ChronoUnit.DAYS.between(today, solarDate)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.accentSoft,
                            modifier = Modifier.width(50.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("${solarDate.dayOfMonth}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = palette.textPrimary)
                                Text("Th${solarDate.monthValue}", fontSize = 11.sp, color = palette.textSecondary)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = palette.textPrimary)
                            Text(
                                "${ld.day} tháng ${ld.month}, năm ${ld.yearCanChi}",
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            if (daysLeft <= 0) "Hôm nay" else "còn $daysLeft ngày",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent
                        )
                    }
                }
            }
        }
    }

    if (showAddEvent) {
        AddEventDialog(
            initialDate = selectedDate,
            onDismiss = { showAddEvent = false },
            onSave = { event ->
                eventStore.addEvent(event)
                eventVersion++
                WidgetRefreshHelper.refreshAll(context)
                showAddEvent = false
            }
        )
    }
}

@Composable
private fun DailyCalendarCard(date: LocalDate, palette: AppPalette) {
    val lunar = LunarCalendar.fromSolar(date)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(2.dp, palette.cardBorder),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Scenic gradient header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF42A5F5), Color(0xFF81D4FA), Color(0xFFA5D6A7), Color(0xFF66BB6A))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Vạn Sự Như Ý",
                        color = Color(0xFFFFF8E1),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp
                    )
                    Text(
                        "PHÚ QUÝ · VINH HOA",
                        color = Color.White,
                        fontSize = 12.sp,
                        letterSpacing = 1.5.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top = 64.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("THÁNG ${date.monthValue}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${date.year}", color = Color(0xFFFFF59D), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                        Text(lunar.yearCanChi, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "${date.dayOfMonth}",
                    modifier = Modifier.align(Alignment.Center).padding(top = 28.dp),
                    fontSize = 104.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFD84315)
                )
                Text(
                    text = lunar.quote,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    color = Color(0xFF1B3A1B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            // Bottom cream info panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.cardBg)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.accent
                ) {
                    Text(
                        LunarCalendar.dayOfWeekVietnamese(date),
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("NĂM ${lunar.yearCanChi.uppercase()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                        Spacer(Modifier.height(4.dp))
                        Text("Tháng ${lunar.monthCanChi}", fontSize = 13.sp, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        Text("Ngày ${lunar.dayCanChi}", fontSize = 13.sp, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Giữ tâm an\nĐón ngày lành", fontSize = 12.sp, color = palette.textSecondary, textAlign = TextAlign.Center)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ÂM LỊCH", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                        Text("${lunar.day}", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = palette.accent)
                        Text("THÁNG ${lunar.month}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TIẾT KHÍ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                        Spacer(Modifier.height(6.dp))
                        Text(lunar.solarTerm, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = palette.textPrimary, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text("Con giáp:\n${lunar.zodiacAnimal}", fontSize = 12.sp, color = palette.textSecondary, textAlign = TextAlign.Center)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.accentSoft
                ) {
                    Text(
                        "Hợp việc: ${lunar.goodFor}",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AddEventDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (CalendarEvent) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var isLunar by remember { mutableStateOf(false) }
    var repeatYearly by remember { mutableStateOf(true) }
    var remindBefore by remember { mutableStateOf("Đúng ngày") }
    var dayText by remember { mutableStateOf(initialDate.dayOfMonth.toString()) }
    var monthText by remember { mutableStateOf(initialDate.monthValue.toString()) }
    var yearText by remember { mutableStateOf(initialDate.year.toString()) }
    var showError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFFAF1DF)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Sự kiện mới", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF5A2012))
                Text("Ngày giỗ, sinh nhật, kỷ niệm... sẽ được nhắc tự động", fontSize = 13.sp, color = Color(0xFF8C5336))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; showError = false },
                    label = { Text("Tên sự kiện (VD: Giỗ ông nội)") },
                    isError = showError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isLunar,
                        onClick = { isLunar = false },
                        label = { Text("Dương lịch") }
                    )
                    FilterChip(
                        selected = isLunar,
                        onClick = { isLunar = true },
                        label = { Text("Âm lịch") }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Ngày") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthText,
                        onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Tháng") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Năm") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lặp lại hàng năm", fontWeight = FontWeight.Bold, color = Color(0xFF5A2012))
                    Switch(checked = repeatYearly, onCheckedChange = { repeatYearly = it })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Đúng ngày", "Trước 1 ngày", "Trước 3 ngày").forEach { opt ->
                        FilterChip(
                            selected = remindBefore == opt,
                            onClick = { remindBefore = opt },
                            label = { Text(opt, fontSize = 11.sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) { Text("Hủy") }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                showError = true
                                return@Button
                            }
                            onSave(
                                CalendarEvent(
                                    title = title.trim(),
                                    type = if (isLunar) CalendarEventType.LUNAR else CalendarEventType.SOLAR,
                                    day = (dayText.toIntOrNull() ?: initialDate.dayOfMonth).coerceIn(1, 31),
                                    month = (monthText.toIntOrNull() ?: initialDate.monthValue).coerceIn(1, 12),
                                    year = (yearText.toIntOrNull() ?: initialDate.year).coerceIn(1900, 2100),
                                    repeatYearly = repeatYearly,
                                    remindBefore = remindBefore
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD94A22))
                    ) {
                        Text("Lưu sự kiện", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
