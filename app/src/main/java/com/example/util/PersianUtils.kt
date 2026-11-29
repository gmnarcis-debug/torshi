package com.example.util

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val builder = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                builder.append(persianDigits[ch - '0'])
            } else if (ch == '.') {
                builder.append('٫')
            } else {
                builder.append(ch)
            }
        }
        return builder.toString()
    }

    fun Int.toPersian(): String = toPersianDigits(this.toString())

    fun formatQuantity(value: Double): String {
        if (value <= 0.0) return "به مقدار لازم"
        val roundedInt = value.roundToInt()
        if (abs(value - roundedInt) < 0.01) {
            return roundedInt.toPersian()
        }
        val quarters = (value * 4.0).roundToInt()
        if (abs(value - quarters / 4.0) < 0.02) {
            val whole = quarters / 4
            val rem = quarters % 4
            val fracStr = when (rem) {
                1 -> "۱/۴"
                2 -> "۱/۲"
                3 -> "۳/۴"
                else -> ""
            }
            return if (whole > 0 && fracStr.isNotEmpty()) {
                "${whole.toPersian()} و $fracStr"
            } else if (fracStr.isNotEmpty()) {
                fracStr
            } else {
                whole.toPersian()
            }
        }
        val formatted = String.format(Locale.US, "%.1f", value).trimEnd('0').trimEnd('.')
        return toPersianDigits(formatted)
    }

    /**
     * Scales an ingredient quantity by [targetJars] / [baseServings] and formats unit smartly
     * (e.g. >= 1000 گرم converts to کیلوگرم, >= 1000 میلی‌لیتر converts to لیتر).
     */
    fun formatScaledIngredient(
        baseQuantity: Double,
        unit: String,
        baseServings: Int,
        targetJars: Int
    ): String {
        if (baseQuantity <= 0.0) return unit.ifBlank { "به مقدار لازم" }
        val safeBase = if (baseServings <= 0) 1 else baseServings
        val scaled = baseQuantity * targetJars.toDouble() / safeBase.toDouble()

        return when {
            unit == "گرم" && scaled >= 1000.0 -> {
                "${formatQuantity(scaled / 1000.0)} کیلوگرم"
            }
            unit == "میلی‌لیتر" && scaled >= 1000.0 -> {
                "${formatQuantity(scaled / 1000.0)} لیتر"
            }
            else -> {
                "${formatQuantity(scaled)} $unit".trim()
            }
        }
    }

    data class JalaliDate(val year: Int, val month: Int, val day: Int, val monthName: String) {
        fun formatted(): String = "${day.toPersian()} $monthName ${year.toPersian()}"
    }

    private val jalaliMonthNames = arrayOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    fun currentJalaliDate(calendar: Calendar = Calendar.getInstance()): JalaliDate {
        return gregorianToJalali(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gDaysInMonth[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd, jalaliMonthNames[jm - 1])
    }

    fun seasonalPicklingTip(month: Int = currentJalaliDate().month): String = when (month) {
        in 1..3 -> "فصل بهار بهترین زمان برای تهیه ترشی گوجه سبز، غوره، کنگر و سیر تازه است."
        in 4..6 -> "تابستان فصل انبه، آلبالو، زرشک، بامیه، بادمجان و خیارشور خانگی ترد است."
        in 7..9 -> "پاییز زمان طلایی ترشی مخلوط، هفت‌بیجار، لیته، گل‌کلم، انار و سیرترشی است."
        else -> "زمستان بهترین فصل برای ترشی کلم، هویج، لبو، پوست مرکبات و کیمچی خانگی است."
    }
}
