package com.weatherclock.vn.core

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
    val jd: Int,
    val yearCanChi: String,
    val monthCanChi: String,
    val dayCanChi: String,
    val solarTerm: String,
    val goodFor: String,
    val quote: String,
    val zodiacAnimal: String
) {
    val shortLabel: String
        get() = if (day == 1) "$day/$month${if (isLeap) "N" else ""}" else day.toString()

    val fullLabel: String
        get() = "$day/${month}${if (isLeap) " (nhuận)" else ""}, năm $yearCanChi"
}

/**
 * Vietnamese Lunar Calendar implementation based on Hồ Ngọc Đức's astronomical algorithm (UTC+7).
 */
object LunarCalendar {

    private const val TZ = 7.0

    private val CAN = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    private val CHI = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    private val ZODIAC_ANIMALS = arrayOf("Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn", "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Heo")

    private val SOLAR_TERMS = arrayOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
        "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
        "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"
    )

    private val GOOD_FOR_LIST = arrayOf(
        "Xuất hành, Giá thú, Nhậm chức",
        "Cầu tài, Khai trương, Giao dịch",
        "Sửa chữa, Động thổ, Cúng tế",
        "Học tập, Ký kết, Gặp gỡ",
        "Dọn dẹp, An cư, Trồng cây",
        "Thăm hỏi, Hành thiện, Cầu an"
    )

    private val QUOTES = arrayOf(
        "Mỗi ngày an lành",
        "Giữ tâm an, đón ngày lành",
        "Vạn sự khởi đầu từ bình an",
        "Thuận hòa sinh phú quý",
        "Bình tĩnh trước mọi biến động",
        "Gieo yêu thương, gặt hạnh phúc",
        "Tâm sáng thì đường thông",
        "Chậm lại một nhịp để thấy đời đẹp"
    )

    private fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = floor((14 - mm) / 12.0).toInt()
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + floor((153 * m + 2) / 5.0).toInt() + 365 * y +
            floor(y / 4.0).toInt() - floor(y / 100.0).toInt() + floor(y / 400.0).toInt() - 32045
        if (jd < 2299161) {
            jd = dd + floor((153 * m + 2) / 5.0).toInt() + 365 * y + floor(y / 4.0).toInt() - 32083
        }
        return jd
    }

    private fun jdToDate(jd: Int): Triple<Int, Int, Int> {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = floor((4 * a + 3) / 146097.0).toInt()
            c = a - floor((b * 146097) / 4.0).toInt()
        } else {
            b = 0
            c = jd + 32082
        }
        val d = floor((4 * c + 3) / 1461.0).toInt()
        val e = c - floor((1461 * d) / 4.0).toInt()
        val m = floor((5 * e + 2) / 153.0).toInt()
        val day = e - floor((153 * m + 2) / 5.0).toInt() + 1
        val month = m + 3 - 12 * floor(m / 10.0).toInt()
        val year = b * 100 + d - 4800 + floor(m / 10.0).toInt()
        return Triple(day, month, year)
    }

    private fun getNewMoonDay(k: Int, timeZone: Double = TZ): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 = c1 - 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 = c1 + 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 = c1 - 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 = c1 - 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        val jdNew = jd1 + c1 - deltaT
        return floor(jdNew + 0.5 + timeZone / 24.0).toInt()
    }

    private fun getSunLongitudeDouble(jdn: Double, timeZone: Double = TZ): Double {
        val t = (jdn - 2451545.5 - timeZone / 24.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = l0 + dl
        l *= dr
        l -= PI * 2 * floor(l / (PI * 2))
        return l
    }

    private fun getSunLongitudeSector(dayNumber: Int, timeZone: Double = TZ): Int {
        return floor(getSunLongitudeDouble(dayNumber.toDouble(), timeZone) / PI * 6.0).toInt()
    }

    private fun getSunTermIndex(dayNumber: Int, timeZone: Double = TZ): Int {
        return floor(getSunLongitudeDouble(dayNumber + 0.5, timeZone) / PI * 12.0).toInt() % 24
    }

    private fun getLunarMonth11(yy: Int, timeZone: Double = TZ): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitudeSector(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    private fun getLeapMonthOffset(a11: Int, timeZone: Double = TZ): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    fun fromSolar(date: LocalDate): LunarDate = fromSolar(date.dayOfMonth, date.monthValue, date.year)

    fun fromSolar(dd: Int, mm: Int, yy: Int): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, TZ)
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, TZ)
        }
        var a11 = getLunarMonth11(yy, TZ)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, TZ)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, TZ)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, TZ)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12
        if (lunarMonth >= 11 && diff < 4) lunarYear -= 1

        val yearCan = (lunarYear + 6) % 10
        val yearChi = (lunarYear + 8) % 12
        val monthCan = ((lunarYear * 12) + lunarMonth + 3) % 10
        val monthChi = (lunarMonth + 1) % 12
        val dayCan = (dayNumber + 9) % 10
        val dayChi = (dayNumber + 1) % 12

        val solarTermIdx = getSunTermIndex(dayNumber, TZ)

        return LunarDate(
            day = lunarDay,
            month = lunarMonth,
            year = lunarYear,
            isLeap = lunarLeap,
            jd = dayNumber,
            yearCanChi = "${CAN[yearCan]} ${CHI[yearChi]}",
            monthCanChi = "${CAN[monthCan]} ${CHI[monthChi]}",
            dayCanChi = "${CAN[dayCan]} ${CHI[dayChi]}",
            solarTerm = SOLAR_TERMS[solarTermIdx],
            goodFor = GOOD_FOR_LIST[dayNumber % GOOD_FOR_LIST.size],
            quote = QUOTES[dayNumber % QUOTES.size],
            zodiacAnimal = ZODIAC_ANIMALS[yearChi]
        )
    }

    fun toSolar(lunarDay: Int, lunarMonth: Int, lunarYear: Int, isLeap: Boolean = false): LocalDate {
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, TZ)
            b11 = getLunarMonth11(lunarYear, TZ)
        } else {
            a11 = getLunarMonth11(lunarYear, TZ)
            b11 = getLunarMonth11(lunarYear + 1, TZ)
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        var off = lunarMonth - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11, TZ)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (isLeap && lunarMonth != leapMonth) {
                // requested leap month doesn't exist, fall back to regular
            } else if (isLeap || off >= leapOff) {
                off += 1
            }
        }
        val monthStart = getNewMoonDay(k + off, TZ)
        val (d, m, y) = jdToDate(monthStart + lunarDay - 1)
        return LocalDate.of(y, m, d)
    }

    fun dayOfWeekVietnamese(date: LocalDate): String = when (date.dayOfWeek.value) {
        1 -> "THỨ HAI"
        2 -> "THỨ BA"
        3 -> "THỨ TƯ"
        4 -> "THỨ NĂM"
        5 -> "THỨ SÁU"
        6 -> "THỨ BẢY"
        else -> "CHỦ NHẬT"
    }

    fun dayOfWeekShort(date: LocalDate): String = when (date.dayOfWeek.value) {
        1 -> "T2"
        2 -> "T3"
        3 -> "T4"
        4 -> "T5"
        5 -> "T6"
        6 -> "T7"
        else -> "CN"
    }

    fun nextOccurrenceSolar(month: Int, day: Int, from: LocalDate = LocalDate.now()): LocalDate {
        val thisYear = LocalDate.of(from.year, month, day.coerceAtMost(LocalDate.of(from.year, month, 1).lengthOfMonth()))
        return if (!thisYear.isBefore(from)) thisYear
        else LocalDate.of(from.year + 1, month, day.coerceAtMost(LocalDate.of(from.year + 1, month, 1).lengthOfMonth()))
    }

    fun nextOccurrenceLunar(lunarMonth: Int, lunarDay: Int, from: LocalDate = LocalDate.now()): LocalDate {
        val lunarNow = fromSolar(from)
        var candidate = toSolar(lunarDay, lunarMonth, lunarNow.year)
        if (candidate.isBefore(from)) {
            candidate = toSolar(lunarDay, lunarMonth, lunarNow.year + 1)
        }
        return candidate
    }

    fun daysUntil(target: LocalDate, from: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(from, target)

    fun yearCanChi(lunarYear: Int): String = "${CAN[(lunarYear + 6) % 10]} ${CHI[(lunarYear + 8) % 12]}"
}
