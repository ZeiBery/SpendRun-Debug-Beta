package com.example.presentation.util

import com.example.domain.model.SpendDate
import com.example.domain.model.SpendYearMonth
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    private val localeId = Locale("id", "ID")

    fun format(amount: Long, showPlus: Boolean = false): String {
        val formatter = NumberFormat.getNumberInstance(localeId)
        val formatted = formatter.format(abs(amount))
        return when {
            amount < 0 -> "-Rp$formatted"
            showPlus && amount > 0 -> "+Rp$formatted"
            else -> "Rp$formatted"
        }
    }
}

object DateFormatter {
    private val localeId = Locale("id", "ID")

    fun formatFull(date: SpendDate): String {
        val sdf = SimpleDateFormat("d MMMM yyyy", localeId)
        return sdf.format(date.toCalendar().time)
    }

    fun formatDay(date: SpendDate): String {
        val sdf = SimpleDateFormat("EEEE", localeId)
        return sdf.format(date.toCalendar().time)
    }

    fun formatMonthYear(ym: SpendYearMonth): String {
        val sdf = SimpleDateFormat("MMMM yyyy", localeId)
        return sdf.format(ym.atDay(1).toCalendar().time)
    }
}
