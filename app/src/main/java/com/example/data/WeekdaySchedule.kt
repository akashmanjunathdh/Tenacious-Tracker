package com.example.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 7-bit weekday schedule bitmask for habits (Sun = bit 0 .. Sat = bit 6).
 * Unselected days are treated as scheduled Rest Days so they never penalize
 * completion percentage, break streaks, or create false dips on the Dashboard.
 */
object WeekdaySchedule {
    const val BIT_SUN = 1 shl 0
    const val BIT_MON = 1 shl 1
    const val BIT_TUE = 1 shl 2
    const val BIT_WED = 1 shl 3
    const val BIT_THU = 1 shl 4
    const val BIT_FRI = 1 shl 5
    const val BIT_SAT = 1 shl 6

    const val ALL_DAYS_MASK = BIT_SUN or BIT_MON or BIT_TUE or BIT_WED or BIT_THU or BIT_FRI or BIT_SAT // 127
    const val MON_TO_SAT_MASK = BIT_MON or BIT_TUE or BIT_WED or BIT_THU or BIT_FRI or BIT_SAT          // 126
    const val WEEKDAYS_MASK = BIT_MON or BIT_TUE or BIT_WED or BIT_THU or BIT_FRI                       // 62

    data class WeekdaySlot(
        val bit: Int,
        val shortLabel: String,
        val dayOfWeek: DayOfWeek
    )

    val ORDERED_SLOTS: List<WeekdaySlot> = listOf(
        WeekdaySlot(BIT_SUN, "Su", DayOfWeek.SUNDAY),
        WeekdaySlot(BIT_MON, "Mo", DayOfWeek.MONDAY),
        WeekdaySlot(BIT_TUE, "Tu", DayOfWeek.TUESDAY),
        WeekdaySlot(BIT_WED, "We", DayOfWeek.WEDNESDAY),
        WeekdaySlot(BIT_THU, "Th", DayOfWeek.THURSDAY),
        WeekdaySlot(BIT_FRI, "Fr", DayOfWeek.FRIDAY),
        WeekdaySlot(BIT_SAT, "Sa", DayOfWeek.SATURDAY)
    )

    fun bitFor(dayOfWeek: DayOfWeek): Int = when (dayOfWeek) {
        DayOfWeek.SUNDAY -> BIT_SUN
        DayOfWeek.MONDAY -> BIT_MON
        DayOfWeek.TUESDAY -> BIT_TUE
        DayOfWeek.WEDNESDAY -> BIT_WED
        DayOfWeek.THURSDAY -> BIT_THU
        DayOfWeek.FRIDAY -> BIT_FRI
        DayOfWeek.SATURDAY -> BIT_SAT
    }

    fun isActive(mask: Int, dayOfWeek: DayOfWeek): Boolean {
        val safeMask = if ((mask and ALL_DAYS_MASK) == 0) ALL_DAYS_MASK else (mask and ALL_DAYS_MASK)
        return (safeMask and bitFor(dayOfWeek)) != 0
    }

    fun toggleBit(mask: Int, bit: Int): Int {
        val next = mask xor bit
        // Always keep at least 1 active weekday selected
        return if ((next and ALL_DAYS_MASK) == 0) mask else (next and ALL_DAYS_MASK)
    }

    /**
     * Returns the exact 0-based `dayIndex` offsets from [startDateStr] through [endDateStr]
     * that fall on active weekdays in [activeDaysMask].
     */
    fun scheduledDayIndices(
        startDateStr: String,
        endDateStr: String,
        activeDaysMask: Int
    ): List<Int> {
        return try {
            val start = LocalDate.parse(startDateStr)
            val end = LocalDate.parse(endDateStr)
            if (end.isBefore(start)) return emptyList()
            val span = (ChronoUnit.DAYS.between(start, end) + 1).toInt().coerceAtLeast(1)
            val result = ArrayList<Int>(span)
            for (idx in 0 until span) {
                val date = start.plusDays(idx.toLong())
                if (isActive(activeDaysMask, date.dayOfWeek)) {
                    result.add(idx)
                }
            }
            result
        } catch (_: Exception) {
            listOf(0)
        }
    }

    /**
     * Short display summary of the selected weekdays (e.g., "EVERY DAY", "MON–SAT", "WEEKDAYS", "MO WE FR").
     */
    fun formatSummary(mask: Int): String {
        val clean = if ((mask and ALL_DAYS_MASK) == 0) ALL_DAYS_MASK else (mask and ALL_DAYS_MASK)
        return when (clean) {
            ALL_DAYS_MASK -> "EVERY DAY"
            MON_TO_SAT_MASK -> "MON–SAT"
            WEEKDAYS_MASK -> "WEEKDAYS"
            else -> ORDERED_SLOTS
                .filter { (clean and it.bit) != 0 }
                .joinToString(" ") { it.shortLabel.uppercase() }
        }
    }

    /**
     * Human-readable list of rest days (e.g., "Sun rest", "Sat & Sun rest") or null if every day is active.
     */
    fun formatRestSummary(mask: Int): String? {
        val clean = if ((mask and ALL_DAYS_MASK) == 0) ALL_DAYS_MASK else (mask and ALL_DAYS_MASK)
        if (clean == ALL_DAYS_MASK) return null
        val restDays = ORDERED_SLOTS.filter { (clean and it.bit) == 0 }
        if (restDays.isEmpty()) return null
        val names = restDays.map { it.shortLabel }
        return when (names.size) {
            1 -> "${names[0]} rest"
            2 -> "${names[0]} & ${names[1]} rest"
            else -> "${names.joinToString(", ")} rest"
        }
    }
}
