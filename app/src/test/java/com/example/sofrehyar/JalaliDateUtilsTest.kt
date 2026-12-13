package com.example.sofrehyar

import com.example.sofrehyar.core.util.JalaliDateUtils
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.core.util.toFaDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class JalaliDateUtilsTest {

    @Test
    fun testGregorianToJalaliKnownDates() {
        // Nowruz: 2024-03-20 -> 1403/01/01
        val jalali1 = JalaliDateUtils.gregorianToJalali(2024, 3, 20)
        assertEquals(1403, jalali1.year)
        assertEquals(1, jalali1.month)
        assertEquals(1, jalali1.day)

        // 2026-11-04 -> 1405/08/13
        val jalali2 = JalaliDateUtils.gregorianToJalali(2026, 11, 4)
        assertEquals(1405, jalali2.year)
        assertEquals(8, jalali2.month)
        assertEquals(13, jalali2.day)
    }

    @Test
    fun testJalaliToGregorianKnownDates() {
        val greg = JalaliDateUtils.jalaliToGregorian(1403, 1, 1)
        assertEquals(2024, greg.year)
        assertEquals(3, greg.month)
        assertEquals(20, greg.day)
    }

    @Test
    fun testLeapYear() {
        // 1403 is a leap year in Jalali (366 days, Esfand has 30 days)
        assertTrue(JalaliDateUtils.isLeapJalali(1403))
        assertEquals(30, JalaliDateUtils.getDaysInJalaliMonth(1403, 12))

        // 1402 is not a leap year (Esfand has 29 days)
        assertFalse(JalaliDateUtils.isLeapJalali(1402))
        assertEquals(29, JalaliDateUtils.getDaysInJalaliMonth(1402, 12))
    }

    @Test
    fun testMonthDays() {
        // First 6 months have 31 days
        for (m in 1..6) {
            assertEquals(31, JalaliDateUtils.getDaysInJalaliMonth(1404, m))
        }
        // Months 7 to 11 have 30 days
        for (m in 7..11) {
            assertEquals(30, JalaliDateUtils.getDaysInJalaliMonth(1404, m))
        }
    }

    @Test
    fun testDigitConversions() {
        val persian = "۱۲۳۴۵۶۷۸۹۰"
        val converted = JalaliDateUtils.convertPersianToEnglishDigits(persian)
        assertEquals("1234567890", converted)

        assertEquals("۴۲", 42.toFa())
        assertEquals("۲", 2.0.toFa())
        assertEquals("۱.۵", 1.5.toFa())
        assertEquals("۱۴۰۵/۰۹/۰۶", "1405/09/06".toFaDigits())
    }

    @Test
    fun testCalculateDaysLeftWithLocalDate() {
        val today = LocalDate.of(2026, 11, 27)

        assertEquals(0, JalaliDateUtils.calculateDaysLeft("2026-11-27", today))
        assertEquals(-1, JalaliDateUtils.calculateDaysLeft("2026-11-26", today))
        assertEquals(6, JalaliDateUtils.calculateDaysLeft("2026-12-03", today))
        assertEquals(7, JalaliDateUtils.calculateDaysLeft("2026-12-04", today))
        assertEquals(14, JalaliDateUtils.calculateDaysLeft("2026-12-11", today))
        assertEquals(15, JalaliDateUtils.calculateDaysLeft("2026-12-12", today))
        assertEquals(3, JalaliDateUtils.calculateDaysLeft("2026-11-30T15:45:00", today))

        // Leap year calendar day difference
        assertEquals(
            2,
            JalaliDateUtils.calculateDaysLeft("2024-03-01", LocalDate.of(2024, 2, 28))
        )

        assertNull(JalaliDateUtils.calculateDaysLeft(null, today))
        assertNull(JalaliDateUtils.calculateDaysLeft("  ", today))
        assertNull(JalaliDateUtils.calculateDaysLeft("invalid-date", today))
    }

    @Test
    fun testFormatIsoDateToJalali() {
        assertEquals("1403/01/01", JalaliDateUtils.formatIsoDateToJalali("2024-03-20"))
        assertEquals("1405/08/13", JalaliDateUtils.formatIsoDateToJalali("2026-11-04T10:00:00"))
        assertNull(JalaliDateUtils.formatIsoDateToJalali(null))
        assertNull(JalaliDateUtils.formatIsoDateToJalali("not-a-date"))
    }
}
