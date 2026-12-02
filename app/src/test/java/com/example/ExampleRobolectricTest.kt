package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SpendRunDatabase
import com.example.data.repository.CategoryRepositoryImpl
import com.example.data.repository.SettingsRepositoryImpl
import com.example.domain.model.BudgetStatus
import com.example.domain.model.SpendDate
import com.example.domain.model.TransactionType
import com.example.domain.usecase.EvaluateBudgetUseCase
import com.example.domain.usecase.PeriodRangeCalculator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("SpendRun", appName)
    }

    @Test
    fun `spend date and period calculator compute accurate ranges`() {
        val date = SpendDate.parse("2026-11-29") // Sunday
        val (wStart, wEnd) = PeriodRangeCalculator.weeklyRange(date)
        assertEquals("2026-11-23", wStart.toString())
        assertEquals("2026-11-29", wEnd.toString())

        val (mStart, mEnd) = PeriodRangeCalculator.monthlyRange(date)
        assertEquals("2026-11-01", mStart.toString())
        assertEquals("2026-11-30", mEnd.toString())
    }

    @Test
    fun `budget status thresholds match business rules`() {
        assertEquals(BudgetStatus.NORMAL, EvaluateBudgetUseCase.computeStatus(79.9, 80))
        assertEquals(BudgetStatus.WARNING, EvaluateBudgetUseCase.computeStatus(80.0, 80))
        assertEquals(BudgetStatus.REACHED, EvaluateBudgetUseCase.computeStatus(100.0, 80))
        assertEquals(BudgetStatus.EXCEEDED, EvaluateBudgetUseCase.computeStatus(100.1, 80))
    }

    @Test
    fun `initialization seeds default categories and enforces min limit`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, SpendRunDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val settingsRepo = SettingsRepositoryImpl(db)
            val categoryRepo = CategoryRepositoryImpl(db)

            settingsRepo.initializeApp(500_000L)
            val expenseCats = categoryRepo.getCategories(TransactionType.EXPENSE)
            val incomeCats = categoryRepo.getCategories(TransactionType.INCOME)
            assertEquals(10, expenseCats.size)
            assertEquals(10, incomeCats.size)

            // Deleting below 10 should fail
            val deleteResult = categoryRepo.deleteCategoryAtomically(expenseCats.first().id)
            assertTrue(deleteResult.isFailure)
        } finally {
            db.close()
        }
    }
}
