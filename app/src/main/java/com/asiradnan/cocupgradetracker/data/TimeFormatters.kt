package com.asiradnan.cocupgradetracker.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max

data class FinishTimeParts(
    val dateLabel: String?,
    val timeText: String
)

object TimeFormatters {
    private fun shortTimeFormatter(is24Hour: Boolean, locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm a", locale)

    private fun exactTimeFormatter(is24Hour: Boolean, locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm:ss" else "h:mm:ss a", locale)

    private fun exactDateFormatter(locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEE, MMM d", locale)

    private fun monthDayFormatter(locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d", locale)

    private fun monthDayYearFormatter(locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d, yyyy", locale)

    private fun fullDateTimeFormatter(is24Hour: Boolean, locale: Locale): DateTimeFormatter =
        DateTimeFormatter.ofPattern(
            if (is24Hour) "EEE, MMM d • HH:mm" else "EEE, MMM d • h:mm a",
            locale
        )

    fun formatDuration(seconds: Long): String {
        if (seconds <= 0L) return "Done"
        val days = seconds / 86400
        val hours = (seconds % 86400) / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60

        return buildString {
            if (days > 0) append("${days}d ")
            if (hours > 0 || days > 0) append("${hours}h ")
            if (minutes > 0 || hours > 0 || days > 0) append("${minutes}m ")
            append("${secs}s")
        }.trim()
    }

    fun formatCompactDuration(seconds: Long): String {
        if (seconds <= 0L) return "Done"
        val days = seconds / 86400
        val hours = (seconds % 86400) / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60

        return when {
            days > 0 -> if (hours > 0) "${days}d ${hours}h" else "${days}d ${minutes}m"
            hours > 0 -> if (minutes > 0) "${hours}h ${minutes}m" else "${hours}h"
            minutes > 0 -> "${minutes}m ${secs}s"
            else -> "${secs}s"
        }
    }

    fun formatClockTimeOnly(
        epochSeconds: Long,
        is24Hour: Boolean = false,
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): String {
        val zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), zoneId)
        val formatted = zdt.format(shortTimeFormatter(is24Hour, locale))
        return if (is24Hour) formatted else formatted.uppercase(locale)
    }

    fun formatFinishTimeParts(
        finishEpochSeconds: Long,
        nowEpochSeconds: Long,
        is24Hour: Boolean = false,
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): FinishTimeParts {
        val finishZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(finishEpochSeconds), zoneId)
        val nowZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(nowEpochSeconds), zoneId)
        val finishDate: LocalDate = finishZdt.toLocalDate()
        val today: LocalDate = nowZdt.toLocalDate()

        val rawTime = finishZdt.format(shortTimeFormatter(is24Hour, locale))
        val timePart = if (is24Hour) rawTime else rawTime.uppercase(locale)
        val dateLabel = when (finishDate) {
            today -> null
            today.plusDays(1) -> "Tomorrow"
            else -> finishZdt.format(monthDayFormatter(locale))
        }
        return FinishTimeParts(dateLabel = dateLabel, timeText = timePart)
    }

    fun formatShortClockTime(
        finishEpochSeconds: Long,
        nowEpochSeconds: Long,
        is24Hour: Boolean = false,
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): String {
        val parts = formatFinishTimeParts(finishEpochSeconds, nowEpochSeconds, is24Hour, zoneId, locale)
        return if (parts.dateLabel != null) "${parts.dateLabel}, ${parts.timeText}" else parts.timeText
    }

    fun formatExactFinishTime(
        finishEpochSeconds: Long,
        nowEpochSeconds: Long,
        is24Hour: Boolean = false,
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): String {
        val finishZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(finishEpochSeconds), zoneId)
        val nowZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(nowEpochSeconds), zoneId)
        val finishDate: LocalDate = finishZdt.toLocalDate()
        val today: LocalDate = nowZdt.toLocalDate()

        val rawTime = finishZdt.format(shortTimeFormatter(is24Hour, locale))
        val timePart = if (is24Hour) rawTime else rawTime.uppercase(locale)
        return when (finishDate) {
            today -> "Today at $timePart"
            today.plusDays(1) -> "Tomorrow at $timePart (${finishZdt.format(monthDayFormatter(locale))})"
            else -> "${finishZdt.format(exactDateFormatter(locale))} at $timePart"
        }
    }

    fun formatExactSecondsFinishTime(
        finishEpochSeconds: Long,
        nowEpochSeconds: Long,
        is24Hour: Boolean = false,
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): String {
        val finishZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(finishEpochSeconds), zoneId)
        val nowZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(nowEpochSeconds), zoneId)
        val finishDate: LocalDate = finishZdt.toLocalDate()
        val today: LocalDate = nowZdt.toLocalDate()

        val rawTime = finishZdt.format(exactTimeFormatter(is24Hour, locale))
        val timePart = if (is24Hour) rawTime else rawTime.uppercase(locale)
        return when (finishDate) {
            today -> "Today at $timePart"
            today.plusDays(1) -> "Tomorrow at $timePart"
            else -> "${finishZdt.format(exactDateFormatter(locale))} at $timePart"
        }
    }

    fun formatRelativeAgo(elapsedSeconds: Long): String {
        val safeSec = max(0L, elapsedSeconds)
        return when {
            safeSec < 60L -> "just now"
            safeSec < 3600L -> "${safeSec / 60L}m ago"
            safeSec < 86400L -> "${safeSec / 3600L}h ago"
            else -> "${safeSec / 86400L}d ago"
        }
    }

    fun formatPastedClockTime(
        pastedAtEpochSeconds: Long,
        nowEpochSeconds: Long,
        is24Hour: Boolean = false,
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): String {
        if (pastedAtEpochSeconds <= 0L) return ""
        val pastedZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(pastedAtEpochSeconds), zoneId)
        val nowZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(nowEpochSeconds), zoneId)
        val pastedDate = pastedZdt.toLocalDate()
        val today = nowZdt.toLocalDate()
        val rawClock = pastedZdt.format(shortTimeFormatter(is24Hour, locale))
        val clockStr = if (is24Hour) rawClock else rawClock.uppercase(locale)

        return when {
            pastedDate == today -> "Today at $clockStr"
            pastedDate == today.minusDays(1) -> "Yesterday at $clockStr"
            pastedDate.year == today.year -> "${pastedZdt.format(monthDayFormatter(locale))} at $clockStr"
            else -> "${pastedZdt.format(monthDayYearFormatter(locale))} at $clockStr"
        }
    }

    fun formatFullDateTime(
        epochSeconds: Long,
        is24Hour: Boolean = false,
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): String {
        val zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), zoneId)
        val formatted = zdt.format(fullDateTimeFormatter(is24Hour, locale))
        return if (is24Hour) formatted else formatted.uppercase(locale)
    }
}
