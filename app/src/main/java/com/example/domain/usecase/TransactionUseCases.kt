package com.example.domain.usecase

import com.example.domain.model.*
import com.example.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class SaveTransactionUseCase(
    private val transactionRepo: TransactionRepository,
    private val categoryRepo: CategoryRepository,
    private val evaluateBudgetUseCase: EvaluateBudgetUseCase
) {
    suspend operator fun invoke(
        existingId: String?,
        type: TransactionType,
        categoryId: String,
        amount: Long,
        description: String?,
        date: SpendDate
    ): Result<Unit> = runCatching {
        require(amount > 0) { "Nominal transaksi harus lebih besar dari Rp0." }
        val validCategories = categoryRepo.getCategories(type)
        require(validCategories.any { it.id == categoryId }) {
            "Kategori tidak valid untuk jenis transaksi ini."
        }
        val now = System.currentTimeMillis()
        val existing = existingId?.let { transactionRepo.getById(it)?.transaction }
        val tx = Transaction(
            id = existing?.id ?: UUID.randomUUID().toString(),
            type = type,
            categoryId = categoryId,
            amount = amount,
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            transactionDate = date,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        transactionRepo.upsert(tx)
        evaluateBudgetUseCase.evaluateForDates(listOfNotNull(date, existing?.transactionDate).distinct())
    }
}

class DeleteTransactionUseCase(
    private val transactionRepo: TransactionRepository,
    private val evaluateBudgetUseCase: EvaluateBudgetUseCase
) {
    suspend operator fun invoke(id: String): Result<Unit> = runCatching {
        val existing = transactionRepo.getById(id)?.transaction
            ?: error("Transaksi tidak ditemukan.")
        transactionRepo.deleteById(id)
        evaluateBudgetUseCase.evaluateForDates(listOf(existing.transactionDate))
    }
}

class ObserveDashboardSummaryUseCase(
    private val settingsRepo: SettingsRepository,
    private val transactionRepo: TransactionRepository
) {
    operator fun invoke(start: SpendDate, end: SpendDate): Flow<FinancialSummary> {
        return combine(
            settingsRepo.observeSettings(),
            transactionRepo.observeGlobalBalanceComponents(),
            transactionRepo.observePeriodSummary(start, end)
        ) { settings, globalPair, periodPair ->
            val opening = settings?.openingBalance ?: 0L
            val globalBalance = opening + globalPair.first - globalPair.second
            FinancialSummary(
                globalBalance = globalBalance,
                openingBalance = opening,
                periodIncome = periodPair.first,
                periodExpense = periodPair.second
            )
        }
    }
}

class ObserveGroupedTransactionsUseCase(
    private val transactionRepo: TransactionRepository
) {
    operator fun invoke(
        query: String,
        typeFilter: TransactionType?,
        categoryFilterId: String?,
        sortOrder: SortOrder
    ): Flow<List<DateTransactionGroup>> {
        return transactionRepo.observeAllWithCategory().map { all ->
            val q = query.trim().lowercase()
            val filtered = all.filter { item ->
                val matchesType = typeFilter == null || item.transaction.type == typeFilter
                val matchesCat = categoryFilterId == null || item.transaction.categoryId == categoryFilterId
                val matchesQuery = q.isEmpty() ||
                    (item.transaction.description?.lowercase()?.contains(q) == true) ||
                    item.categoryName.lowercase().contains(q) ||
                    item.transaction.amount.toString().contains(q)
                matchesType && matchesCat && matchesQuery
            }

            val grouped = filtered.groupBy { it.transaction.transactionDate }
            val sortedDates = if (sortOrder == SortOrder.NEWEST) {
                grouped.keys.sortedDescending()
            } else {
                grouped.keys.sorted()
            }

            sortedDates.map { date ->
                val dayItems = grouped[date].orEmpty().let { list ->
                    if (sortOrder == SortOrder.NEWEST) list.sortedByDescending { it.transaction.createdAt }
                    else list.sortedBy { it.transaction.createdAt }
                }
                val income = dayItems.filter { it.transaction.type == TransactionType.INCOME }
                    .sumOf { it.transaction.amount }
                val expense = dayItems.filter { it.transaction.type == TransactionType.EXPENSE }
                    .sumOf { it.transaction.amount }
                DateTransactionGroup(
                    date = date,
                    totalIncome = income,
                    totalExpense = expense,
                    items = dayItems
                )
            }
        }
    }
}
