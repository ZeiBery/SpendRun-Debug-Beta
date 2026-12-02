package com.example.domain.repository

import android.net.Uri
import com.example.domain.model.*
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings?>
    suspend fun getSettings(): AppSettings?
    suspend fun initializeApp(openingBalance: Long)
    suspend fun updateOpeningBalance(amount: Long)
    suspend fun updateTheme(mode: ThemeMode)
    suspend fun setBudgetFeatureEnabled(enabled: Boolean)
}

interface TransactionRepository {
    fun observeAllWithCategory(): Flow<List<TransactionWithCategory>>
    fun observeGlobalBalanceComponents(): Flow<Pair<Long, Long>>
    fun observePeriodSummary(start: SpendDate, end: SpendDate): Flow<Pair<Long, Long>>
    fun observeExpenseByCategory(start: SpendDate, end: SpendDate): Flow<List<CategoryStat>>
    suspend fun getById(id: String): TransactionWithCategory?
    suspend fun upsert(transaction: Transaction)
    suspend fun deleteById(id: String)
    suspend fun getTransactionsPaged(
        start: SpendDate,
        end: SpendDate,
        type: TransactionType?,
        categoryId: String?,
        limit: Int,
        offset: Int
    ): List<TransactionWithCategory>
    suspend fun countFiltered(
        start: SpendDate,
        end: SpendDate,
        type: TransactionType?,
        categoryId: String?
    ): Int
}

interface CategoryRepository {
    fun observeCategories(type: TransactionType? = null): Flow<List<Category>>
    suspend fun getCategories(type: TransactionType): List<Category>
    suspend fun addCategory(name: String, type: TransactionType): Result<Category>
    suspend fun renameCategory(id: String, newName: String): Result<Unit>
    suspend fun deleteCategoryAtomically(id: String): Result<Unit>
}

interface BudgetRepository {
    fun observeBudgets(): Flow<List<BudgetConfig>>
    suspend fun saveBudget(type: BudgetType, amount: Long, threshold: Int, enabled: Boolean)
    suspend fun getExpenseSumForPeriod(start: SpendDate, end: SpendDate): Long
    suspend fun hasEventBeenTriggered(type: BudgetType, periodStart: SpendDate, status: BudgetStatus): Boolean
    suspend fun recordEvent(type: BudgetType, periodStart: SpendDate, status: BudgetStatus)
    suspend fun clearEventsForPeriod(type: BudgetType, periodStart: SpendDate)
}

interface BackupRepository {
    fun observeMetadata(): Flow<List<BackupMetadata>>
    suspend fun createEncryptedBackup(targetUri: Uri, passphrase: String): Result<BackupMetadata>
    suspend fun restoreEncryptedBackup(sourceUri: Uri, passphrase: String): Result<Unit>
}
