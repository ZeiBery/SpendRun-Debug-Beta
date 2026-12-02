package com.example.domain.usecase

import com.example.domain.model.CategoryStat
import com.example.domain.model.SpendDate
import com.example.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class AnalyticsSnapshot(
    val totalIncome: Long,
    val totalExpense: Long,
    val difference: Long,
    val expenseByCategory: List<CategoryStat>
)

class ObserveAnalyticsUseCase(private val transactionRepo: TransactionRepository) {
    operator fun invoke(start: SpendDate, end: SpendDate): Flow<AnalyticsSnapshot> {
        return combine(
            transactionRepo.observePeriodSummary(start, end),
            transactionRepo.observeExpenseByCategory(start, end)
        ) { summary, stats ->
            val totalExpense = summary.second
            val normalized = if (totalExpense <= 0L) {
                emptyList()
            } else {
                stats.map {
                    it.copy(percentage = (it.totalAmount.toDouble() / totalExpense.toDouble()) * 100.0)
                }.sortedByDescending { it.totalAmount }
            }
            AnalyticsSnapshot(
                totalIncome = summary.first,
                totalExpense = totalExpense,
                difference = summary.first - totalExpense,
                expenseByCategory = normalized
            )
        }
    }
}
