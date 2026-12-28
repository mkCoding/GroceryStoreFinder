package com.example.grocerystorefinder.presentation.search

import org.junit.Assert.assertEquals
import org.junit.Test

class OpeningHoursFormatterTest {

    private fun check(raw: String, expected: String) =
        assertEquals(expected, formatOpeningHours(raw))

    @Test
    fun everyDay() {
        check("Mo-Su 06:00-23:00", "Every day: 6 AM – 11 PM")
        check("07:00 - 22:00", "Every day: 7 AM – 10 PM")
    }

    @Test
    fun severalRulesGoOnSeparateLines() {
        check("Mo-Sa 07:00-22:00; Su 07:00-21:00", "Mon–Sat: 7 AM – 10 PM\nSun: 7 AM – 9 PM")
        check("Mo-Fr 09:00-21:00;Sa-Su 10:00-18:00", "Mon–Fri: 9 AM – 9 PM\nSat–Sun: 10 AM – 6 PM")
    }

    @Test
    fun rulesSeparatedByCommas() {
        check(
            "Mo, We, Fr-Su 09:00-21:00, Tu, Th 08:30-21:00",
            "Mon, Wed, Fri–Sun: 9 AM – 9 PM\nTue, Thu: 8:30 AM – 9 PM"
        )
    }

    @Test
    fun midnightNoonAndAfterMidnight() {
        check("Mo-Su 06:00-24:00", "Every day: 6 AM – midnight")
        check("Mo-Su 05:00-01:00", "Every day: 5 AM – 1 AM")
        check("Su 12:00-17:30", "Sun: 12 PM – 5:30 PM")
        check("Fr 18:00-26:00", "Fri: 6 PM – 2 AM")
    }

    @Test
    fun open24Hours() {
        check("24/7", "Open 24 hours")
        check("Mo-Su 00:00-24:00", "Every day: Open 24 hours")
    }

    @Test
    fun splitHoursAndClosedDays() {
        check("Mo 08:00-12:00,13:00-18:00", "Mon: 8 AM – 12 PM, 1 PM – 6 PM")
        check("Mo-Sa 10:00-19:00,Su closed", "Mon–Sat: 10 AM – 7 PM\nSun: Closed")
        check("Mo-Su 08:00-22:00; PH off", "Every day: 8 AM – 10 PM\nHolidays: Closed")
    }

    @Test
    fun twentyFourHourTime() {
        assertEquals(
            "Mon–Sat: 07:00 – 22:30\nSun: 08:00 – 00:00",
            formatOpeningHours("Mo-Sa 07:00-22:30; Su 08:00-24:00", use24Hour = true)
        )
    }

    @Test
    fun unreadableHoursAreLeftAlone() {
        listOf(
            "Mo-Su 07:00-22:00; easter off; Dec 25 off",
            "08:00-21:00; easter 08:00-18:00",
            "Mo-Su 06:75-22:00",
            "sunrise-sunset",
            "off",
            ""
        ).forEach { check(it, it) }
    }
}
