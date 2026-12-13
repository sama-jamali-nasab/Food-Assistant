package com.example.sofrehyar.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Locale

data class JalaliDate(val year: Int, val month: Int, val day: Int)
data class GregorianDate(val year: Int, val month: Int, val day: Int)

object JalaliDateUtils {

    val jalaliMonths = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    fun isLeapJalali(jy: Int): Boolean {
        val (gY1, gM1, gD1) = jalaliToGregorian(jy, 1, 1)
        val (gY2, gM2, gD2) = jalaliToGregorian(jy + 1, 1, 1)
        val d1 = LocalDate.of(gY1, gM1, gD1)
        val d2 = LocalDate.of(gY2, gM2, gD2)
        return ChronoUnit.DAYS.between(d1, d2) == 366L
    }

    fun getDaysInJalaliMonth(year: Int, month: Int): Int {
        return when (month) {
            in 1..6 -> 31
            in 7..11 -> 30
            12 -> if (isLeapJalali(year)) 30 else 29
            else -> 29
        }
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gDaysInMonth = intArrayOf(0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val jDaysInMonth = intArrayOf(0, 31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        val gy2 = if (gy > 1600) gy - 1600 else gy - 979
        var gDayNo = 365 * gy2 + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400
        for (i in 1 until gm) {
            gDayNo += gDaysInMonth[i]
        }
        if (gm > 2 && ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0))) {
            gDayNo++
        }
        gDayNo += gd - 1

        var jDayNo = gDayNo - 79
        val jNp = jDayNo / 12053
        jDayNo %= 12053
        var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
        jDayNo %= 1461

        if (jDayNo >= 366) {
            jy += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }

        var jm = 0
        for (i in 1..11) {
            val days = jDaysInMonth[i]
            if (jDayNo < days) {
                jm = i
                break
            }
            jDayNo -= days
        }
        if (jm == 0) {
            jm = 12
        }
        val jd = jDayNo + 1
        return JalaliDate(jy, jm, jd)
    }

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): GregorianDate {
        val gDaysInMonth = intArrayOf(0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val jDaysInMonth = intArrayOf(0, 31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        val jy2 = jy - 979
        var jDayNo = 365 * jy2 + (jy2 / 33) * 8 + (jy2 % 33 + 3) / 4
        for (i in 1 until jm) {
            jDayNo += jDaysInMonth[i]
        }
        jDayNo += jd - 1

        var gDayNo = jDayNo + 79
        var gy = 1600 + 400 * (gDayNo / 146097)
        gDayNo %= 146097

        var leap = true
        if (gDayNo >= 36525) {
            gDayNo--
            gy += 100 * (gDayNo / 36524)
            gDayNo %= 36524

            if (gDayNo >= 365) {
                gDayNo++
            } else {
                leap = false
            }
        }

        gy += 4 * (gDayNo / 1461)
        gDayNo %= 1461

        if (gDayNo >= 366) {
            leap = false
            gDayNo--
            gy += gDayNo / 365
            gDayNo %= 365
        }

        var gm = 0
        for (i in 1..12) {
            val days = if (i == 2 && ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0))) 29 else gDaysInMonth[i]
            if (gDayNo < days) {
                gm = i
                break
            }
            gDayNo -= days
        }
        val gd = gDayNo + 1
        return GregorianDate(gy, gm, gd)
    }

    fun getJalaliFirstDayOfWeek(year: Int, month: Int): Int {
        val (gY, gM, gD) = jalaliToGregorian(year, month, 1)
        val cal = Calendar.getInstance().apply { set(gY, gM - 1, gD) }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    fun formatDate(millis: Long): String {
        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
        val gY = calendar.get(Calendar.YEAR)
        val gM = calendar.get(Calendar.MONTH) + 1
        val gD = calendar.get(Calendar.DAY_OF_MONTH)

        val (jY, jM, jD) = gregorianToJalali(gY, gM, gD)
        return String.format(Locale.US, "%04d/%02d/%02d", jY, jM, jD)
    }

    fun parseJalaliStringToMillis(jalaliStr: String): Long? {
        return try {
            val normalized = convertPersianToEnglishDigits(jalaliStr.trim())
            val parts = normalized.split("/").map { it.toInt() }
            if (parts.size == 3) {
                val (jy, jm, jd) = parts
                val (gy, gm, gd) = jalaliToGregorian(jy, jm, jd)
                val cal = Calendar.getInstance().apply {
                    set(gy, gm - 1, gd, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                cal.timeInMillis
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun convertPersianToEnglishDigits(input: String): String {
        return input
            .replace('۰', '0').replace('۱', '1').replace('۲', '2')
            .replace('۳', '3').replace('۴', '4').replace('۵', '5')
            .replace('۶', '6').replace('۷', '7').replace('۸', '8')
            .replace('۹', '9')
            .replace('٠', '0').replace('١', '1').replace('٢', '2')
            .replace('٣', '3').replace('٤', '4').replace('٥', '5')
            .replace('٦', '6').replace('٧', '7').replace('٨', '8')
            .replace('٩', '9')
            .replace('٫', '.')
    }

    fun calculateDaysLeft(expiryDateStr: String?, today: LocalDate = LocalDate.now()): Int? {
        val clean = expiryDateStr?.trim()?.substringBefore('T')?.takeIf { it.isNotBlank() } ?: return null
        return try {
            val expiryDate = LocalDate.parse(clean)
            ChronoUnit.DAYS.between(today, expiryDate).toInt()
        } catch (_: Exception) {
            null
        }
    }

    fun formatIsoDateToJalali(isoDateStr: String?): String? {
        val clean = isoDateStr?.trim()?.substringBefore('T')?.takeIf { it.isNotBlank() } ?: return null
        return try {
            val date = LocalDate.parse(clean)
            val (jY, jM, jD) = gregorianToJalali(date.year, date.monthValue, date.dayOfMonth)
            String.format(Locale.US, "%04d/%02d/%02d", jY, jM, jD)
        } catch (_: Exception) {
            null
        }
    }

    fun formatMillisToIsoDate(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate().toString()
    }

    fun toFa(num: Int): String = toFa(num.toString())

    fun toFa(value: Double): String {
        val formatted = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
        return toFa(formatted)
    }

    fun toFa(input: String): String =
        input.map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
}

fun Int.toFa(): String = JalaliDateUtils.toFa(this)

fun Double.toFa(): String = JalaliDateUtils.toFa(this)

fun String.toFaDigits(): String = JalaliDateUtils.toFa(this)
