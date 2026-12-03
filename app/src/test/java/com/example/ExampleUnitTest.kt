package com.example

import androidx.compose.ui.text.AnnotatedString
import com.example.domain.model.BudgetStatus
import com.example.domain.model.SpendDate
import com.example.domain.usecase.EvaluateBudgetUseCase
import com.example.domain.usecase.PeriodRangeCalculator
import com.example.presentation.components.IndonesianThousandVisualTransformation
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

    @Test
    fun indonesianThousandTransformation_formatsAndMapsOffsets() {
        val vt = IndonesianThousandVisualTransformation()

        val empty = vt.filter(AnnotatedString(""))
        assertEquals("", empty.text.text)

        val million = vt.filter(AnnotatedString("1000000"))
        assertEquals("1.000.000", million.text.text)
        for (orig in 0..7) {
            val trans = million.offsetMapping.originalToTransformed(orig)
            assertEquals(orig, million.offsetMapping.transformedToOriginal(trans))
        }
        assertEquals(1, million.offsetMapping.transformedToOriginal(2)) // tapping right after first dot

        val fifteen = vt.filter(AnnotatedString("1500000"))
        assertEquals("1.500.000", fifteen.text.text)
    }
}
