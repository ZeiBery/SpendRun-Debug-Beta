package com.example.domain.model

import java.util.Calendar
import java.util.Locale

data class SpendDate(
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int
) : Comparable<SpendDate> {

    override fun compareTo(other: SpendDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return dayOfMonth.compareTo(other.dayOfMonth)
    }

    override fun toString(): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth)

    fun toCalendar(): Calendar = Calendar.getInstance().apply {
        clear()
        set(year, month - 1, dayOfMonth, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun toEpochMillis(): Long = toCalendar().timeInMillis

    fun plusDays(days: Int): SpendDate = fromCalendar(toCalendar().apply { add(Calendar.DAY_OF_MONTH, days) })
    fun minusDays(days: Int): SpendDate = plusDays(-days)

    fun plusWeeks(weeks: Int): SpendDate = plusDays(weeks * 7)
    fun minusWeeks(weeks: Int): SpendDate = plusDays(-weeks * 7)

    fun plusMonths(months: Int): SpendDate = fromCalendar(toCalendar().apply { add(Calendar.MONTH, months) })
    fun minusMonths(months: Int): SpendDate = plusMonths(-months)

    fun plusYears(years: Int): SpendDate = fromCalendar(toCalendar().apply { add(Calendar.YEAR, years) })
    fun minusYears(years: Int): SpendDate = plusYears(-years)

    fun startOfWeekMonday(): SpendDate {
        val cal = toCalendar()
        cal.firstDayOfWeek = Calendar.MONDAY
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val diff = when (dow) {
            Calendar.SUNDAY -> -6
            else -> Calendar.MONDAY - dow
        }
        cal.add(Calendar.DAY_OF_MONTH, diff)
        return fromCalendar(cal)
    }

    fun endOfWeekSunday(): SpendDate = startOfWeekMonday().plusDays(6)

    fun startOfMonth(): SpendDate = copy(dayOfMonth = 1)

    fun endOfMonth(): SpendDate {
        val cal = toCalendar()
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return copy(dayOfMonth = maxDay)
    }

    fun startOfYear(): SpendDate = SpendDate(year, 1, 1)
    fun endOfYear(): SpendDate = SpendDate(year, 12, 31)

    companion object {
        fun today(): SpendDate = fromCalendar(Calendar.getInstance())

        fun fromEpochMillis(millis: Long): SpendDate {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return fromCalendar(cal)
        }

        fun fromCalendar(cal: Calendar): SpendDate = SpendDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        )

        fun parse(isoDate: String): SpendDate {
            val parts = isoDate.trim().split("-")
            require(parts.size == 3) { "Invalid ISO date: $isoDate" }
            return SpendDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
        }
    }
}

data class SpendYearMonth(
    val year: Int,
    val month: Int // 1..12
) : Comparable<SpendYearMonth> {

    override fun compareTo(other: SpendYearMonth): Int {
        if (year != other.year) return year.compareTo(other.year)
        return month.compareTo(other.month)
    }

    override fun toString(): String =
        String.format(Locale.US, "%04d-%02d", year, month)

    fun atDay(day: Int): SpendDate = SpendDate(year, month, day)

    fun atEndOfMonth(): SpendDate = SpendDate(year, month, 1).endOfMonth()

    fun plusMonths(months: Int): SpendYearMonth {
        val d = SpendDate(year, month, 1).plusMonths(months)
        return SpendYearMonth(d.year, d.month)
    }

    fun minusMonths(months: Int): SpendYearMonth = plusMonths(-months)

    fun isAfter(other: SpendYearMonth): Boolean = this > other

    companion object {
        fun now(): SpendYearMonth {
            val today = SpendDate.today()
            return SpendYearMonth(today.year, today.month)
        }
    }
}
