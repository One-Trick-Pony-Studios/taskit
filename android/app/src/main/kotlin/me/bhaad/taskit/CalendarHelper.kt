package me.bhaad.taskit

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.util.Log
import java.text.SimpleDateFormat
import java.util.*

object CalendarHelper {
    private const val TAG = "CalendarHelper"

    val WORD_NUMBERS = mapOf(
        // English
        "one" to 1, "two" to 2, "three" to 3, "four" to 4, "five" to 5,
        "six" to 6, "seven" to 7, "eight" to 8, "nine" to 9, "ten" to 10,
        "eleven" to 11, "twelve" to 12,
        // Spanish
        "una" to 1, "uno" to 1, "dos" to 2, "tres" to 3, "cuatro" to 4, "cinco" to 5,
        "seis" to 6, "siete" to 7, "ocho" to 8, "nueve" to 9, "diez" to 10,
        "once" to 11, "doce" to 12,
        // German
        "eins" to 1, "ein" to 1, "zwei" to 2, "drei" to 3, "vier" to 4, "fünf" to 5,
        "fuenf" to 5, "sechs" to 6, "sieben" to 7, "acht" to 8, "neun" to 9,
        "zehn" to 10, "elf" to 11, "zwölf" to 12, "zwoelf" to 12,
        // French
        "un" to 1, "une" to 1, "deux" to 2, "trois" to 3, "quatre" to 4, "cinq" to 5,
        "six" to 6, "sept" to 7, "huit" to 8, "neuf" to 9, "dix" to 10,
        "onze" to 11, "douze" to 12,
        // Hindi
        "एक" to 1, "दो" to 2, "तीन" to 3, "चार" to 4, "पाँच" to 5, "पांच" to 5,
        "छह" to 6, "सात" to 7, "आठ" to 8, "नौ" to 9, "दस" to 10,
        "ग्यारह" to 11, "बारह" to 12
    )

    private val WORD_NUMBER_REGEX_PART = WORD_NUMBERS.keys.joinToString("|")
    // Unicode-aware word boundaries so non-ASCII scripts (e.g., Devanagari, accented Latin) match reliably
    private const val WB_START = """(?<![\p{L}\p{M}\p{N}_])"""
    private const val WB_END = """(?![\p{L}\p{M}\p{N}_])"""

    fun parseTextForEventDetails(text: String?): Triple<String, Long?, Long?> {
        if (text.isNullOrBlank()) return Triple("TaskIt Task", null, null)

        val lower = text.lowercase(Locale.getDefault())
        val calendar = Calendar.getInstance()
        var explicitEndCalendar: Calendar? = null
        var dateMatched = false
        var timeMatched = false
        val matchedSnippets = mutableListOf<String>()

        // ------------------------------------------------------------------
        // Pass 0: Full date-time block (e.g. "Sun Oct 05 2025 at 05:00 am")
        // ------------------------------------------------------------------
        val fullDateTimeFormats = listOf(
            "EEE MMM dd yyyy 'at' hh:mm a",
            "EEE MMM d yyyy 'at' hh:mm a",
            "dd MMM yyyy 'at' hh:mm a",
            "d MMM yyyy 'at' hh:mm a",
            "d MMMM yyyy 'at' hh:mm a",
            "dd-MM-yyyy 'at' HH:mm",
            "dd/MM/yyyy 'at' HH:mm",
            "yyyy-MM-dd 'at' HH:mm",
            "yyyy-MM-dd'T'HH:mm"
        )
        val fullDateTimeRegex = Regex(
            """\b(?:(?:Sun|Mon|Tue|Wed|Thu|Fri|Sat)\s+)?(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\s+\d{1,2}\s+\d{4}\s+at\s+\d{1,2}[:.]\d{2}\s*(?:am|pm)?|\b\d{1,2}\s+(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\s+\d{4}\s+at\s+\d{1,2}[:.]\d{2}\s*(?:am|pm)?|\b\d{1,2}[-/]\d{1,2}[-/]\d{4}\s+at\s+\d{1,2}:\d{2}\b|\b\d{4}-\d{2}-\d{2}(?:\s+at\s+|T)\d{2}:\d{2}\b""",
            RegexOption.IGNORE_CASE
        )

        fullDateTimeRegex.findAll(text).forEach { match ->
            for (format in fullDateTimeFormats) {
                try {
                    val sdf = SimpleDateFormat(format, Locale.ENGLISH).apply { isLenient = false }
                    val parsed = sdf.parse(match.value)
                    if (parsed != null) {
                        calendar.time = parsed
                        dateMatched = true
                        timeMatched = true
                        matchedSnippets.add(match.value)
                        break
                    }
                } catch (_: Exception) {}
            }
            if (dateMatched && timeMatched) return@forEach
        }

        // ------------------------------------------------------------------
        // Pass 1: Time range & Time extraction
        // ------------------------------------------------------------------
        if (!timeMatched) {
            // A. Time range check (e.g. "2pm to 3:30pm", "2 - 4 pm", "from 10:00 to 11:30 am")
            val timeRangeRegex = Regex(
                """\b(?:from\s+)?(\d{1,2}(?:[:.]\d{2})?\s*(?:am|pm)?)\s*(?:-|to|until|till)\s*(\d{1,2}(?:[:.]\d{2})?\s*(am|pm))\b""",
                RegexOption.IGNORE_CASE
            )
            val rangeMatch = timeRangeRegex.find(lower)
            if (rangeMatch != null) {
                val startRaw = rangeMatch.groupValues[1].trim()
                val endRaw = rangeMatch.groupValues[2].trim()
                val endAmPm = rangeMatch.groupValues[3].trim().lowercase()

                val startParsed = parseTimeComponents(startRaw, defaultAmPm = endAmPm)
                val endParsed = parseTimeComponents(endRaw, defaultAmPm = endAmPm)

                if (startParsed != null && endParsed != null) {
                    calendar.set(Calendar.HOUR_OF_DAY, startParsed.first)
                    calendar.set(Calendar.MINUTE, startParsed.second)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    timeMatched = true

                    explicitEndCalendar = (calendar.clone() as Calendar).apply {
                        set(Calendar.HOUR_OF_DAY, endParsed.first)
                        set(Calendar.MINUTE, endParsed.second)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    matchedSnippets.add(rangeMatch.value)
                }
            }

            // B. Colloquial phrases: "half past 4", "quarter past 3", "quarter to 6"
            if (!timeMatched) {
                val colloquialPastToRegex = Regex(
                    """\b(half|quarter)\s+(past|to)\s+(\d{1,2}|$WORD_NUMBER_REGEX_PART)\s*(am|pm)?\b""",
                    RegexOption.IGNORE_CASE
                )
                colloquialPastToRegex.find(lower)?.let { match ->
                    val type = match.groupValues[1].lowercase()
                    val relation = match.groupValues[2].lowercase()
                    val hourStr = match.groupValues[3].lowercase()
                    val ampm = match.groupValues[4].lowercase().ifEmpty { null }

                    val rawHour = hourStr.toIntOrNull() ?: WORD_NUMBERS[hourStr]
                    if (rawHour != null && rawHour in 1..24) {
                        var resolvedHour = resolveSmartHour(rawHour, ampm)
                        val minute = when {
                            type == "half" && relation == "past" -> 30
                            type == "quarter" && relation == "past" -> 15
                            type == "quarter" && relation == "to" -> {
                                resolvedHour = (resolvedHour - 1 + 24) % 24
                                45
                            }
                            else -> 0
                        }
                        setTime(calendar, resolvedHour, minute)
                        timeMatched = true
                        matchedSnippets.add(match.value)
                    }
                }
            }

            // C. Single explicit time (numeric with am/pm, minutes, or preposition)
            if (!timeMatched) {
                val amPmTimeRegex = Regex("""\b(\d{1,2})(?:[:.](\d{2}))?\s*(am|pm)\b""", RegexOption.IGNORE_CASE)
                val minuteTimeRegex = Regex("""\b([01]?\d|2[0-3])[:.](\d{2})\b""")
                val prepTimeRegex = Regex("""${WB_START}(?:at|around|@|by)\s+(\d{1,2})(?:[:.](\d{2}))?\s*(?:o'clock|oclock|बजे)?\s*(am|pm)?${WB_END}""", RegexOption.IGNORE_CASE)
                val oclockRegex = Regex("""${WB_START}(\d{1,2})\s*(?:o'clock|oclock|बजे)\s*(am|pm)?${WB_END}""", RegexOption.IGNORE_CASE)

                val amPmMatch = amPmTimeRegex.find(lower)
                val minuteMatch = minuteTimeRegex.find(lower)
                val prepMatch = prepTimeRegex.find(lower)
                val oclockMatch = oclockRegex.find(lower)

                when {
                    amPmMatch != null -> {
                        val hour = amPmMatch.groupValues[1].toIntOrNull() ?: 10
                        val minute = amPmMatch.groupValues[2].ifEmpty { "0" }.toIntOrNull() ?: 0
                        val ampm = amPmMatch.groupValues[3].lowercase()
                        val resolvedHour = resolveHour(hour, ampm)
                        setTime(calendar, resolvedHour, minute)
                        timeMatched = true
                        matchedSnippets.add(amPmMatch.value)
                    }
                    prepMatch != null -> {
                        val hour = prepMatch.groupValues[1].toIntOrNull() ?: 10
                        val minute = prepMatch.groupValues[2].ifEmpty { "0" }.toIntOrNull() ?: 0
                        val ampm = prepMatch.groupValues[3].lowercase().ifEmpty { null }
                        val resolvedHour = resolveSmartHour(hour, ampm)
                        setTime(calendar, resolvedHour, minute)
                        timeMatched = true
                        matchedSnippets.add(prepMatch.value)
                    }
                    oclockMatch != null -> {
                        val hour = oclockMatch.groupValues[1].toIntOrNull() ?: 10
                        val ampm = oclockMatch.groupValues[2].lowercase().ifEmpty { null }
                        val resolvedHour = resolveSmartHour(hour, ampm)
                        setTime(calendar, resolvedHour, 0)
                        timeMatched = true
                        matchedSnippets.add(oclockMatch.value)
                    }
                    minuteMatch != null -> {
                        val hour = minuteMatch.groupValues[1].toIntOrNull() ?: 10
                        val minute = minuteMatch.groupValues[2].toIntOrNull() ?: 0
                        setTime(calendar, hour, minute)
                        timeMatched = true
                        matchedSnippets.add(minuteMatch.value)
                    }
                }
            }

            // D. Spelled-out numbers (e.g. "at five", "at seven pm", "around four o'clock")
            if (!timeMatched) {
                val spelledOutTimeRegex = Regex(
                    """${WB_START}(?:at|around|@|by|um|à|a\s+las|पर)\s+($WORD_NUMBER_REGEX_PART)(?:\s*(?:o'clock|oclock|uhr|heures|horas|बजे))?\s*(am|pm)?${WB_END}""",
                    RegexOption.IGNORE_CASE
                )
                val spelledMatch = spelledOutTimeRegex.find(lower)
                if (spelledMatch != null) {
                    val wordHour = spelledMatch.groupValues[1].lowercase()
                    val ampm = spelledMatch.groupValues[2].lowercase().ifEmpty { null }
                    val rawHour = WORD_NUMBERS[wordHour]
                    if (rawHour != null) {
                        val resolvedHour = resolveSmartHour(rawHour, ampm)
                        setTime(calendar, resolvedHour, 0)
                        timeMatched = true
                        matchedSnippets.add(spelledMatch.value)
                    }
                } else {
                    // Standalone word + oclock / am / pm (e.g. "five o'clock", "five pm", "पांच बजे")
                    val wordSuffixRegex = Regex("""${WB_START}($WORD_NUMBER_REGEX_PART)\s*(?:o'clock|oclock|बजे|(am|pm))${WB_END}""", RegexOption.IGNORE_CASE)
                    wordSuffixRegex.find(lower)?.let { match ->
                        val wordHour = match.groupValues[1].lowercase()
                        val ampm = match.groupValues[2].lowercase().ifEmpty { null }
                        val rawHour = WORD_NUMBERS[wordHour]
                        if (rawHour != null) {
                            val resolvedHour = resolveSmartHour(rawHour, ampm)
                            setTime(calendar, resolvedHour, 0)
                            timeMatched = true
                            matchedSnippets.add(match.value)
                        }
                    }
                }
            }

            // E. Time of day descriptive words (multilingual)
            if (!timeMatched) {
                val timeOfDayRegex = Regex(
                    """${WB_START}(morning|afternoon|evening|night|noon|midnight|mañana|tarde|noche|mediodía|morgens|nachmittag|abend|nacht|mittag|matin|après-midi|apres-midi|soir|nuit|midi|सुबह|दोपहर|शाम|रात)${WB_END}""",
                    RegexOption.IGNORE_CASE
                )
                timeOfDayRegex.find(lower)?.let { match ->
                    val word = match.groupValues[1].lowercase()
                    val defaultHour = when (word) {
                        "morning", "mañana", "morgens", "matin", "सुबह" -> 9
                        "afternoon", "tarde", "nachmittag", "après-midi", "apres-midi", "दोपहर" -> 14
                        "evening", "abend", "soir", "शाम" -> 18
                        "night", "noche", "nacht", "nuit", "रात" -> 21
                        "noon", "mediodía", "mittag", "midi" -> 12
                        "midnight" -> 0
                        else -> 10
                    }
                    setTime(calendar, defaultHour, 0)
                    timeMatched = true
                    matchedSnippets.add(match.value)
                }
            }
        }

        // ------------------------------------------------------------------
        // Pass 2: Relative offsets (e.g. "in 30 mins", "after 2 hours", "in a couple of hours")
        // ------------------------------------------------------------------
        if (!timeMatched || !dateMatched) {
            // Conversational relative offsets
            val colloquialOffsetRegex = Regex(
                """\b(?:in|after)\s+(?:a\s+)?(half\s+an\s+hour|couple\s+of\s+hours|hour)\b""",
                RegexOption.IGNORE_CASE
            )
            val colloquialMatch = colloquialOffsetRegex.find(lower)
            if (colloquialMatch != null) {
                val phrase = colloquialMatch.groupValues[1].lowercase()
                when {
                    phrase.contains("half") -> {
                        calendar.add(Calendar.MINUTE, 30)
                        timeMatched = true
                    }
                    phrase.contains("couple") -> {
                        calendar.add(Calendar.HOUR_OF_DAY, 2)
                        timeMatched = true
                    }
                    phrase == "hour" -> {
                        calendar.add(Calendar.HOUR_OF_DAY, 1)
                        timeMatched = true
                    }
                }
                matchedSnippets.add(colloquialMatch.value)
            } else {
                val offsetRegex = Regex("""\b(?:in|after)\s+(\d+)\s*(mins?|minutes?|hours?|hrs?|days?|weeks?)\b""", RegexOption.IGNORE_CASE)
                offsetRegex.find(lower)?.let { match ->
                    val amount = match.groupValues[1].toIntOrNull() ?: 0
                    val unit = match.groupValues[2].lowercase()
                    when {
                        unit.startsWith("min") -> {
                            calendar.add(Calendar.MINUTE, amount)
                            timeMatched = true
                        }
                        unit.startsWith("hour") || unit.startsWith("hr") -> {
                            calendar.add(Calendar.HOUR_OF_DAY, amount)
                            timeMatched = true
                        }
                        unit.startsWith("day") -> {
                            calendar.add(Calendar.DAY_OF_YEAR, amount)
                            dateMatched = true
                        }
                        unit.startsWith("week") -> {
                            calendar.add(Calendar.WEEK_OF_YEAR, amount)
                            dateMatched = true
                        }
                    }
                    matchedSnippets.add(match.value)
                }
            }
        }

        // ------------------------------------------------------------------
        // Pass 3: Relative days (Today, Tomorrow, Day after tomorrow, Weekdays)
        // ------------------------------------------------------------------
        if (!dateMatched) {
            val dayAfterTomorrowRegex = Regex("""${WB_START}(day after tomorrow|pasado mañana|übermorgen|uebermorgen|après-demain|apres-demain|परसों)${WB_END}""", RegexOption.IGNORE_CASE)
            val tomorrowRegex = Regex("""${WB_START}(tomorrow|mañana|morgen|demain|कल)${WB_END}""", RegexOption.IGNORE_CASE)
            val todayRegex = Regex("""${WB_START}(today|hoy|heute|aujourd'hui|आज)${WB_END}""", RegexOption.IGNORE_CASE)

            when {
                dayAfterTomorrowRegex.find(lower)?.let { match ->
                    calendar.add(Calendar.DAY_OF_YEAR, 2)
                    dateMatched = true
                    matchedSnippets.add(match.value)
                } != null -> Unit

                tomorrowRegex.find(lower)?.let { match ->
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                    dateMatched = true
                    matchedSnippets.add(match.value)
                } != null -> Unit

                todayRegex.find(lower)?.let { match ->
                    dateMatched = true
                    matchedSnippets.add(match.value)
                } != null -> Unit

                else -> {
                    // Weekday matching with optional "this" / "next" modifiers
                    val weekdayRegex = Regex(
                        """${WB_START}(this|next|coming)?\s*(monday|tuesday|wednesday|thursday|friday|saturday|sunday|lunes|martes|miércoles|miercoles|jueves|viernes|sábado|sabado|domingo|montag|dienstag|mittwoch|donnerstag|freitag|samstag|sonntag|lundi|mardi|mercredi|jeudi|vendredi|samedi|dimanche|सोमवार|मंगलवार|बुधवार|गुरुवार|शुक्रवार|शनिवार|रविवार)${WB_END}""",
                        RegexOption.IGNORE_CASE
                    )
                    weekdayRegex.find(lower)?.let { match ->
                        val modifier = match.groupValues[1].lowercase()
                        val rawDay = match.groupValues[2].lowercase()
                        val targetDayOfWeek = mapWeekdayToCalendarDay(rawDay)

                        if (targetDayOfWeek != null) {
                            val today = calendar.get(Calendar.DAY_OF_WEEK)
                            var delta = (targetDayOfWeek - today + 7) % 7
                            if (modifier == "next") {
                                delta = if (delta == 0) 7 else delta + 7
                            } else if (delta == 0) {
                                delta = 7 // Default to upcoming weekday if today
                            }
                            calendar.add(Calendar.DAY_OF_YEAR, delta)
                            dateMatched = true
                            matchedSnippets.add(match.value)
                        }
                    }
                }
            }
        }

        // ------------------------------------------------------------------
        // Pass 4: Fuzzy and numeric date formats, and Standalone Ordinals
        // ------------------------------------------------------------------
        if (!dateMatched) {
            val dateFormats = listOf(
                "EEE MMM dd yyyy", "EEE MMM d yyyy",
                "dd MMM yyyy", "d MMM yyyy",
                "d MMMM yyyy", "dd-MM-yyyy", "d-M-yyyy",
                "dd/MM/yyyy", "d/M/yyyy", "dd.MM.yyyy",
                "yyyy-MM-dd",
                "MM/dd/yyyy", "M/d/yyyy",
                "MMM dd yyyy", "MMM d yyyy",
                "MMMM dd, yyyy", "MMMM d, yyyy",
                "MMMM d yyyy",
                "d'st' MMM yyyy", "d'nd' MMM yyyy", "d'rd' MMM yyyy", "d'th' MMM yyyy",
                "d'st' MMMM yyyy", "d'nd' MMMM yyyy", "d'rd' MMMM yyyy", "d'th' MMMM yyyy",
                "d MMM", "d MMMM", "MMM d", "MMMM d"
            )

            val fuzzyDateRegex = Regex("""\b\d{1,2}(st|nd|rd|th)?\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\b""", RegexOption.IGNORE_CASE)
            val monthFirstDateRegex = Regex("""\b(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\s+\d{1,2}(st|nd|rd|th)?(?:\s*,\s*\d{4})?\b""", RegexOption.IGNORE_CASE)
            val weekdayDateRegex = Regex("""\b(?:Sun|Mon|Tue|Wed|Thu|Fri|Sat)\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\s+\d{1,2}\s+\d{4}\b""", RegexOption.IGNORE_CASE)
            val numericDateRegex = Regex("""\b\d{1,4}[-/.]\d{1,2}[-/.]\d{2,4}\b""")

            val allDateMatches = fuzzyDateRegex.findAll(text).map { it.value } +
                    monthFirstDateRegex.findAll(text).map { it.value } +
                    weekdayDateRegex.findAll(text).map { it.value } +
                    numericDateRegex.findAll(text).map { it.value }

            for (rawDate in allDateMatches) {
                val normalizedRawDate = rawDate.replace(",", "")
                for (format in dateFormats) {
                    try {
                        val sdf = SimpleDateFormat(format, Locale.ENGLISH).apply { isLenient = false }
                        val parsedDate = sdf.parse(normalizedRawDate)
                        if (parsedDate != null) {
                            val parsedCal = Calendar.getInstance().apply { time = parsedDate }

                            if (!format.contains("yyyy")) {
                                val todayStart = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, 0)
                                    set(Calendar.MINUTE, 0)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                parsedCal.set(Calendar.YEAR, todayStart.get(Calendar.YEAR))
                                parsedCal.set(Calendar.HOUR_OF_DAY, 0)
                                parsedCal.set(Calendar.MINUTE, 0)
                                parsedCal.set(Calendar.SECOND, 0)
                                parsedCal.set(Calendar.MILLISECOND, 0)
                                if (parsedCal.before(todayStart)) {
                                    parsedCal.add(Calendar.YEAR, 1)
                                }
                            }

                            calendar.set(Calendar.YEAR, parsedCal.get(Calendar.YEAR))
                            calendar.set(Calendar.MONTH, parsedCal.get(Calendar.MONTH))
                            calendar.set(Calendar.DAY_OF_MONTH, parsedCal.get(Calendar.DAY_OF_MONTH))
                            dateMatched = true
                            matchedSnippets.add(rawDate)
                            break
                        }
                    } catch (_: Exception) {}
                }
                if (dateMatched) break
            }

            // Standalone ordinal day (e.g. "on the 25th", "on 25th", "on the 1st")
            if (!dateMatched) {
                val ordinalRegex = Regex("""\b(?:on\s+(?:the\s+)?)?(\d{1,2})(?:st|nd|rd|th)\b""", RegexOption.IGNORE_CASE)
                ordinalRegex.find(lower)?.let { match ->
                    val day = match.groupValues[1].toIntOrNull()
                    if (day != null && day in 1..31) {
                        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
                        calendar.set(Calendar.DAY_OF_MONTH, day)
                        if (day < currentDay) {
                            calendar.add(Calendar.MONTH, 1)
                        }
                        dateMatched = true
                        matchedSnippets.add(match.value)
                    }
                }
            }
        }

        // ------------------------------------------------------------------
        // Start Time and End Time resolution
        // ------------------------------------------------------------------
        val startTime = if (dateMatched || timeMatched) calendar.timeInMillis else null
        val endTime = when {
            startTime == null -> null
            explicitEndCalendar != null -> {
                // If explicit end time is before start time, advance end by 1 day
                if (explicitEndCalendar.timeInMillis <= startTime) {
                    explicitEndCalendar.add(Calendar.DAY_OF_YEAR, 1)
                }
                explicitEndCalendar.timeInMillis
            }
            else -> startTime + 3600000L // default 1 hour duration
        }

        val cleanTitle = extractCleanTitle(text, matchedSnippets)
        return Triple(cleanTitle, startTime, endTime)
    }

    private fun setTime(calendar: Calendar, hour: Int, minute: Int) {
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
    }

    private fun resolveHour(hour: Int, ampm: String?): Int {
        return when (ampm) {
            "pm" -> if (hour < 12) hour + 12 else hour
            "am" -> if (hour == 12) 0 else hour
            else -> hour
        }
    }

    private fun resolveSmartHour(hour: Int, ampm: String?): Int {
        if (ampm != null) {
            return resolveHour(hour, ampm)
        }
        // If hour <= 12 and no AM/PM provided, pick the future hour today if possible
        if (hour in 1..12) {
            val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (currentHour >= hour && hour + 12 < 24) {
                return hour + 12
            }
        }
        return hour
    }

    private fun parseTimeComponents(raw: String, defaultAmPm: String? = null): Pair<Int, Int>? {
        val regex = Regex("""^(\d{1,2})(?:[:.](\d{2}))?\s*(am|pm)?$""", RegexOption.IGNORE_CASE)
        val match = regex.find(raw) ?: return null
        val hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].ifEmpty { "0" }.toIntOrNull() ?: 0
        val ampm = match.groupValues[3].ifEmpty { defaultAmPm ?: "" }.lowercase()
        val resolvedHour = resolveHour(hour, ampm.ifEmpty { null })
        return Pair(resolvedHour, minute)
    }

    private fun mapWeekdayToCalendarDay(raw: String): Int? {
        return when (raw) {
            "sunday", "domingo", "sonntag", "dimanche", "रविवार" -> Calendar.SUNDAY
            "monday", "lunes", "montag", "lundi", "सोमवार" -> Calendar.MONDAY
            "tuesday", "martes", "dienstag", "mardi", "मंगलवार" -> Calendar.TUESDAY
            "wednesday", "miércoles", "miercoles", "mittwoch", "mercredi", "बुधवार" -> Calendar.WEDNESDAY
            "thursday", "jueves", "donnerstag", "jeudi", "गुरुवार" -> Calendar.THURSDAY
            "friday", "viernes", "freitag", "vendredi", "शुक्रवार" -> Calendar.FRIDAY
            "saturday", "sábado", "sabado", "samstag", "samedi", "शनिवार" -> Calendar.SATURDAY
            else -> null
        }
    }

    fun extractCleanTitle(originalText: String, matchedSnippets: List<String>): String {
        // Collapse multiple lines to single line so multi-line messages (like chat notifications) keep context
        var cleaned = originalText.replace(Regex("""[\r\n]+"""), " ").trim()

        // Strip common prefix filler words
        val prefixRegex = Regex("""^(?:hey|hi|hello|reminder|don't forget to|remember to|task|todo)[:,\s]+""", RegexOption.IGNORE_CASE)
        cleaned = prefixRegex.replace(cleaned, "").trim()

        // Strip matched date/time phrases along with any preceding time prepositions (including @)
        for (snippet in matchedSnippets) {
            if (snippet.isNotBlank() && snippet.length >= 2) {
                val escaped = Regex.escape(snippet)
                val snippetRegex = Regex("""(?:\b(?:at|on|in|by|around|from|to)\s+|@\s*)?$escaped""", RegexOption.IGNORE_CASE)
                cleaned = snippetRegex.replace(cleaned, "")
            }
        }

        // Clean up remaining dangling prepositions, @ symbol, and punctuation
        cleaned = cleaned.replace(Regex("""${WB_START}(?:o'clock|oclock|uhr|heures|horas|बजे)${WB_END}""", RegexOption.IGNORE_CASE), "")
        cleaned = cleaned.replace(Regex("""(?:\b(?:at|on|in|by|around|from|to)\b|@)\s*([.,;?!]|$)""", RegexOption.IGNORE_CASE), "$1")
        cleaned = cleaned.replace(Regex("""\s+([.,;?!])"""), "$1")
        cleaned = cleaned.replace(Regex("""^[,\-–—:;?@\s]+|[,\-–—:;?@\s]+$"""), "").trim()
        cleaned = cleaned.replace(Regex("""\s+"""), " ")

        if (cleaned.length < 3) {
            cleaned = originalText.trim()
        }
        if (cleaned.isBlank()) {
            cleaned = "TaskIt Task"
        }

        // Word-boundary truncation up to 120 characters (avoids cutting mid-word)
        val maxTitleLength = 120
        if (cleaned.length > maxTitleLength) {
            val truncated = cleaned.take(maxTitleLength)
            val lastSpace = truncated.lastIndexOf(' ')
            cleaned = if (lastSpace > 40) {
                truncated.substring(0, lastSpace).trimEnd() + "..."
            } else {
                truncated.trimEnd() + "..."
            }
        }

        return cleaned
    }

    fun dispatchCalendarIntent(
        context: Context,
        title: String?,
        startTime: Long? = null,
        endTime: Long? = null,
        fullText: String? = null
    ): Boolean {
        val resolvedTitle = if (title.isNullOrBlank()) "TaskIt Task" else title
        val resolvedStart = startTime ?: System.currentTimeMillis()
        val resolvedEnd = endTime ?: (resolvedStart + 3600000L)
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, resolvedTitle)
            putExtra(CalendarContract.Events.DESCRIPTION, "${fullText ?: resolvedTitle}\n\n(Shared via TaskIt)")
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, resolvedStart)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, resolvedEnd)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            Log.d(TAG, "Successfully launched calendar intent for title: $title")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch calendar intent: ${e.message}")
            false
        }
    }
}
