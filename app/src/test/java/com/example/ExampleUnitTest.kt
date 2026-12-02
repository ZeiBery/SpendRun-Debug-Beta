package com.example

import com.example.domain.model.BudgetStatus
import com.example.domain.model.SpendDate
import com.example.domain.usecase.EvaluateBudgetUseCase
import com.example.domain.usecase.PeriodRangeCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun spendDate_and_periodCalculator_computeAccurateRanges() {
        val date = SpendDate.parse("2026-11-29") // Sunday
        val (wStart, wEnd) = PeriodRangeCalculator.weeklyRange(date)
        assertEquals("2026-11-23", wStart.toString())
        assertEquals("2026-11-29", wEnd.toString())

        val (mStart, mEnd) = PeriodRangeCalculator.monthlyRange(date)
        assertEquals("2026-11-01", mStart.toString())
        assertEquals("2026-11-30", mEnd.toString())
    }

    @Test
    fun budgetStatus_thresholdsMatchBusinessRules() {
        assertEquals(BudgetStatus.NORMAL, EvaluateBudgetUseCase.computeStatus(79.9, 80))
        assertEquals(BudgetStatus.WARNING, EvaluateBudgetUseCase.computeStatus(80.0, 80))
        assertEquals(BudgetStatus.REACHED, EvaluateBudgetUseCase.computeStatus(100.0, 80))
        assertEquals(BudgetStatus.EXCEEDED, EvaluateBudgetUseCase.computeStatus(100.1, 80))
    }
}
