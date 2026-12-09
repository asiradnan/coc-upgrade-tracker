package com.asiradnan.cocupgradetracker

import com.asiradnan.cocupgradetracker.data.TimeFormatters
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.util.Locale

class TimeFormattersTest {

    private val utc = ZoneId.of("UTC")

    @Test
    fun formatDurations_handlesDaysHoursMinutesSecondsAndZero() {
        assertEquals("Done", TimeFormatters.formatDuration(0L))
        assertEquals("2h 12m 0s", TimeFormatters.formatDuration(7920L))
        assertEquals("17h 5m 0s", TimeFormatters.formatDuration(61500L))
        assertEquals("2d 6h", TimeFormatters.formatCompactDuration(2 * 86400L + 6 * 3600L))
        assertEquals("45s", TimeFormatters.formatCompactDuration(45L))
        assertEquals("just now", TimeFormatters.formatRelativeAgo(30L))
        assertEquals("5m ago", TimeFormatters.formatRelativeAgo(300L))
    }

    @Test
    fun clockFormatting_respects12HourAnd24HourPreferences() {
        // 2026-12-09T18:18:00Z
        val epoch = 1796840280L
        assertEquals("6:18 PM", TimeFormatters.formatClockTimeOnly(epoch, is24Hour = false, zoneId = utc, locale = Locale.US))
        assertEquals("18:18", TimeFormatters.formatClockTimeOnly(epoch, is24Hour = true, zoneId = utc, locale = Locale.US))

        assertEquals("Today at 6:18 PM", TimeFormatters.formatPastedClockTime(epoch, epoch, is24Hour = false, zoneId = utc, locale = Locale.US))
        assertEquals("Today at 18:18", TimeFormatters.formatPastedClockTime(epoch, epoch, is24Hour = true, zoneId = utc, locale = Locale.US))

        // Same day -> no date label; Tomorrow -> "Tomorrow"; Dec 11 -> "Dec 11" (no weekday)
        val sameDay = TimeFormatters.formatFinishTimeParts(epoch + 3600L, epoch, is24Hour = false, zoneId = utc, locale = Locale.US)
        assertEquals(null, sameDay.dateLabel)
        assertEquals("7:18 PM", sameDay.timeText)

        val tomorrow = TimeFormatters.formatFinishTimeParts(epoch + 86400L, epoch, is24Hour = false, zoneId = utc, locale = Locale.US)
        assertEquals("Tomorrow", tomorrow.dateLabel)
        assertEquals("6:18 PM", tomorrow.timeText)

        val twoDaysLater = TimeFormatters.formatFinishTimeParts(epoch + 2 * 86400L, epoch, is24Hour = false, zoneId = utc, locale = Locale.US)
        assertEquals("Dec 11", twoDaysLater.dateLabel)
        assertEquals("6:18 PM", twoDaysLater.timeText)
    }
}
