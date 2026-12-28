package com.weatherclock.vn.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

enum class CalendarEventType {
    SOLAR, LUNAR
}

data class CalendarEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val type: CalendarEventType,
    val day: Int,
    val month: Int,
    val year: Int,
    val repeatYearly: Boolean = true,
    val remindBefore: String = "Đúng ngày",
    val isBuiltIn: Boolean = false
) {
    fun nextSolarDate(from: LocalDate = LocalDate.now()): LocalDate {
        return if (type == CalendarEventType.SOLAR) {
            if (repeatYearly) {
                LunarCalendar.nextOccurrenceSolar(month, day, from)
            } else {
                LocalDate.of(year, month, day.coerceAtMost(LocalDate.of(year, month, 1).lengthOfMonth()))
            }
        } else {
            if (repeatYearly) {
                LunarCalendar.nextOccurrenceLunar(month, day, from)
            } else {
                LunarCalendar.toSolar(day, month, year)
            }
        }
    }

    fun daysLeft(from: LocalDate = LocalDate.now()): Long =
        LunarCalendar.daysUntil(nextSolarDate(from), from)
}

class EventStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadUserEvents(): List<CalendarEvent> {
        val raw = prefs.getString(KEY_EVENTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CalendarEvent(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            title = o.optString("title", "Sự kiện"),
                            type = if (o.optString("type") == "LUNAR") CalendarEventType.LUNAR else CalendarEventType.SOLAR,
                            day = o.optInt("day", 1),
                            month = o.optInt("month", 1),
                            year = o.optInt("year", LocalDate.now().year),
                            repeatYearly = o.optBoolean("repeatYearly", true),
                            remindBefore = o.optString("remindBefore", "Đúng ngày"),
                            isBuiltIn = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveUserEvents(events: List<CalendarEvent>) {
        val arr = JSONArray()
        events.filterNot { it.isBuiltIn }.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("title", e.title)
                    put("type", e.type.name)
                    put("day", e.day)
                    put("month", e.month)
                    put("year", e.year)
                    put("repeatYearly", e.repeatYearly)
                    put("remindBefore", e.remindBefore)
                }
            )
        }
        prefs.edit().putString(KEY_EVENTS, arr.toString()).apply()
    }

    fun addEvent(event: CalendarEvent) {
        val current = loadUserEvents().toMutableList()
        current.add(event)
        saveUserEvents(current)
    }

    fun deleteEvent(id: String) {
        saveUserEvents(loadUserEvents().filterNot { it.id == id })
    }

    fun getUpcomingEvents(limit: Int = 8, from: LocalDate = LocalDate.now()): List<Pair<CalendarEvent, LocalDate>> {
        val all = buildBuiltInHolidays() + loadUserEvents()
        return all
            .map { it to it.nextSolarDate(from) }
            .filter { !it.second.isBefore(from) }
            .sortedBy { it.second }
            .take(limit)
    }

    fun hasEventOnDate(date: LocalDate): Boolean {
        val lunar = LunarCalendar.fromSolar(date)
        return (buildBuiltInHolidays() + loadUserEvents()).any { e ->
            if (e.type == CalendarEventType.SOLAR) {
                e.day == date.dayOfMonth && e.month == date.monthValue && (e.repeatYearly || e.year == date.year)
            } else {
                e.day == lunar.day && e.month == lunar.month && (e.repeatYearly || e.year == lunar.year)
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "weather_clock_events"
        private const val KEY_EVENTS = "user_events"

        fun buildBuiltInHolidays(): List<CalendarEvent> = listOf(
            CalendarEvent("tet_dl", "Tết Dương lịch", CalendarEventType.SOLAR, 1, 1, 2027, true, "Trước 1 ngày", true),
            CalendarEvent("ong_tao", "Ông Táo chầu trời", CalendarEventType.LUNAR, 23, 12, 2026, true, "Đúng ngày", true),
            CalendarEvent("giao_thua", "Giao thừa", CalendarEventType.LUNAR, 29, 12, 2026, true, "Đúng ngày", true),
            CalendarEvent("tet_nd", "Tết Nguyên Đán", CalendarEventType.LUNAR, 1, 1, 2027, true, "Trước 3 ngày", true),
            CalendarEvent("mung_2", "Mùng 2 Tết", CalendarEventType.LUNAR, 2, 1, 2027, true, "Đúng ngày", true),
            CalendarEvent("gio_to", "Giỗ Tổ Hùng Vương", CalendarEventType.LUNAR, 10, 3, 2027, true, "Trước 1 ngày", true),
            CalendarEvent("giai_phong", "Ngày Giải phóng 30/4", CalendarEventType.SOLAR, 30, 4, 2027, true, "Đúng ngày", true),
            CalendarEvent("quoc_te_ld", "Quốc tế Lao động 1/5", CalendarEventType.SOLAR, 1, 5, 2027, true, "Đúng ngày", true),
            CalendarEvent("quoc_khanh", "Quốc khánh 2/9", CalendarEventType.SOLAR, 2, 9, 2027, true, "Đúng ngày", true),
            CalendarEvent("trung_thu", "Tết Trung thu", CalendarEventType.LUNAR, 15, 8, 2027, true, "Đúng ngày", true),
            CalendarEvent("mung_1_next", "Mùng 1 âm lịch", CalendarEventType.LUNAR, 1, 12, 2026, true, "Đúng ngày", true),
            CalendarEvent("ram_next", "Ngày rằm", CalendarEventType.LUNAR, 15, 12, 2026, true, "Đúng ngày", true)
        )
    }
}
