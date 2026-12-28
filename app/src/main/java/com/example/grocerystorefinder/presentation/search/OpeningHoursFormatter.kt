package com.example.grocerystorefinder.presentation.search

private const val DAY = "(?:Mo|Tu|We|Th|Fr|Sa|Su|PH)"
private const val TIME_RANGE = """\d{1,2}:\d{2}\s*-\s*\d{1,2}:\d{2}"""

// One rule, for example "Mo-Fr 08:00-12:00,13:00-18:00", "Su off" or "06:00-23:00"
private val RULE = Regex(
    """(?:($DAY(?:\s*[-,]\s*$DAY)*)\s+)?($TIME_RANGE(?:\s*,\s*$TIME_RANGE)*|off|closed)"""
)
private val RULES = Regex("""${RULE.pattern}(?:\s*[;,]\s*${RULE.pattern})*\s*;?""")
private val TIMES = Regex("""(\d{1,2}):(\d{2})\s*-\s*(\d{1,2}):(\d{2})""")

private val DAY_NAMES = mapOf(
    "Mo" to "Mon", "Tu" to "Tue", "We" to "Wed", "Th" to "Thu",
    "Fr" to "Fri", "Sa" to "Sat", "Su" to "Sun", "PH" to "Holidays"
)

/**
 * Turns OpenStreetMap hours ("Mo-Sa 07:00-22:00; Su off") into readable text, one rule per line,
 * in 12-hour or 24-hour time.
 * The times are already local to the store, so no time zone conversion is needed.
 * Anything it can't fully read is returned unchanged rather than shown wrong.
 */
internal fun formatOpeningHours(raw: String, use24Hour: Boolean = false): String {
    val text = raw.trim()
    if (text == "24/7") return "Open 24 hours"
    if (!RULES.matches(text)) return raw

    val rules = RULE.findAll(text).toList()
    val lines = rules.map { rule ->
        val days = rule.groupValues[1]
        val hours = rule.groupValues[2]
        val isClosed = hours == "off" || hours == "closed"
        // Without days, a rule is only clear when it's the only one and gives times
        if (days.isEmpty() && (rules.size > 1 || isClosed)) return raw

        val hoursText = if (isClosed) "Closed" else formatTimes(hours, use24Hour) ?: return raw
        "${formatDays(days)}: $hoursText"
    }
    return lines.joinToString("\n")
}

private fun formatDays(days: String): String {
    val compact = days.filterNot { it.isWhitespace() }
    if (compact.isEmpty() || compact == "Mo-Su" || compact == "Su-Sa") return "Every day"
    return compact.split(",").joinToString(", ") { part ->
        part.split("-").joinToString("–") { DAY_NAMES.getValue(it) }
    }
}

private fun formatTimes(hours: String, use24Hour: Boolean): String? =
    TIMES.findAll(hours).toList().map { match ->
        val (openHour, openMinute, closeHour, closeMinute) =
            match.destructured.toList().map { it.toInt() }
        if (openHour == 0 && openMinute == 0 && closeHour == 24 && closeMinute == 0) {
            "Open 24 hours"
        } else {
            val open = formatTime(openHour, openMinute, use24Hour) ?: return null
            val close = formatTime(closeHour, closeMinute, use24Hour) ?: return null
            "$open – $close"
        }
    }.joinToString(", ")

private fun formatTime(hour: Int, minute: Int, use24Hour: Boolean): String? {
    // OpenStreetMap allows hours past 24 for closing after midnight, such as 26:00 for 2 AM
    if (hour > 48 || minute > 59) return null
    val hourOfDay = hour % 24
    val paddedMinute = minute.toString().padStart(2, '0')
    if (use24Hour) return "${hourOfDay.toString().padStart(2, '0')}:$paddedMinute"

    if (hourOfDay == 0 && minute == 0) return "midnight"
    val hour12 = if (hourOfDay % 12 == 0) 12 else hourOfDay % 12
    val minutes = if (minute == 0) "" else ":$paddedMinute"
    return "$hour12$minutes ${if (hourOfDay < 12) "AM" else "PM"}"
}
