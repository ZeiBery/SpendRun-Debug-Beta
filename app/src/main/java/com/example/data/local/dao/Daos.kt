package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("""
        SELECT t.*, c.name AS category_name, c.is_system AS category_is_system
        FROM transactions t
        INNER JOIN categories c ON t.category_id = c.id
        ORDER BY t.transaction_date DESC, t.created_at DESC
    """)
    fun observeAllWithCategory(): Flow<List<TransactionWithCategoryRow>>

    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) AS total_income,
            COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS total_expense
        FROM transactions
    """)
    fun observeGlobalTotals(): Flow<SummarySumRow>

    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) AS total_income,
            COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS total_expense
        FROM transactions
        WHERE transaction_date BETWEEN :startDate AND :endDate
    """)
    fun observePeriodTotals(startDate: String, endDate: String): Flow<SummarySumRow>

    @Query("""
        SELECT t.category_id, c.name AS category_name, COALESCE(SUM(t.amount), 0) AS total_amount
        FROM transactions t
        INNER JOIN categories c ON t.category_id = c.id
        WHERE t.type = 'EXPENSE' AND t.transaction_date BETWEEN :startDate AND :endDate
        GROUP BY t.category_id, c.name
        ORDER BY total_amount DESC
    """)
    fun observeExpenseByCategory(startDate: String, endDate: String): Flow<List<CategoryStatRow>>

    @Query("""
        SELECT t.*, c.name AS category_name, c.is_system AS category_is_system
        FROM transactions t
        INNER JOIN categories c ON t.category_id = c.id
        WHERE t.id = :id
    """)
    suspend fun getByIdWithCategory(id: String): TransactionWithCategoryRow?

    @Upsert
    suspend fun upsert(entity: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<TransactionEntity>)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Query("SELECT * FROM transactions")
    suspend fun getAllRaw(): List<TransactionEntity>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions
        WHERE type = 'EXPENSE' AND transaction_date BETWEEN :startDate AND :endDate
    """)
    suspend fun getExpenseSum(startDate: String, endDate: String): Long

    @Query("""
        SELECT COUNT(*) FROM transactions
        WHERE transaction_date BETWEEN :startDate AND :endDate
          AND (:type IS NULL OR type = :type)
          AND (:categoryId IS NULL OR category_id = :categoryId)
    """)
    suspend fun countFiltered(startDate: String, endDate: String, type: String?, categoryId: String?): Int

    @Query("""
        SELECT t.*, c.name AS category_name, c.is_system AS category_is_system
        FROM transactions t
        INNER JOIN categories c ON t.category_id = c.id
        WHERE t.transaction_date BETWEEN :startDate AND :endDate
          AND (:type IS NULL OR t.type = :type)
          AND (:categoryId IS NULL OR t.category_id = :categoryId)
        ORDER BY t.transaction_date ASC, t.created_at ASC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getFilteredPaged(
        startDate: String,
        endDate: String,
        type: String?,
        categoryId: String?,
        limit: Int,
        offset: Int
    ): List<TransactionWithCategoryRow>

    @Query("SELECT COUNT(*) FROM transactions WHERE category_id = :categoryId")
    suspend fun countByCategory(categoryId: String): Int

    @Query("UPDATE transactions SET category_id = :newCategoryId, updated_at = :now WHERE category_id = :oldCategoryId")
    suspend fun reassignCategory(oldCategoryId: String, newCategoryId: String, now: Long)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY is_system ASC, name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type ORDER BY is_system ASC, name ASC")
    fun observeByType(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type ORDER BY is_system ASC, name ASC")
    suspend fun getByType(type: String): List<CategoryEntity>

    @Query("SELECT * FROM categories")
    suspend fun getAllRaw(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE type = :type AND is_system = 1 AND name = 'Unknown' LIMIT 1")
    suspend fun findUnknownByType(type: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM categories WHERE type = :type AND is_system = 0")
    suspend fun countUserCategories(type: String): Int

    @Query("SELECT COUNT(*) FROM categories WHERE type = :type AND LOWER(name) = LOWER(:name) AND id != :excludeId")
    suspend fun countDuplicateName(type: String, name: String, excludeId: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CategoryEntity>)

    @Query("UPDATE categories SET name = :name, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateName(id: String, name: String, updatedAt: Long)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observe(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun get(): AppSettingsEntity?

    @Upsert
    suspend fun upsert(entity: AppSettingsEntity)

    @Query("DELETE FROM app_settings")
    suspend fun deleteAll()
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budget_settings")
    fun observeSettings(): Flow<List<BudgetSettingsEntity>>

    @Query("SELECT * FROM budget_settings")
    suspend fun getAllSettingsRaw(): List<BudgetSettingsEntity>

    @Query("SELECT * FROM budget_settings WHERE budget_type = :type LIMIT 1")
    suspend fun getByType(type: String): BudgetSettingsEntity?

    @Upsert
    suspend fun upsertSetting(entity: BudgetSettingsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSettings(entities: List<BudgetSettingsEntity>)

    @Query("DELETE FROM budget_settings")
    suspend fun deleteAllSettings()

    @Query("SELECT * FROM budget_events")
    suspend fun getAllEventsRaw(): List<BudgetEventEntity>

    @Query("SELECT COUNT(*) FROM budget_events WHERE budget_type = :type AND period_start = :periodStart AND status = :status")
    suspend fun hasEvent(type: String, periodStart: String, status: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEvent(entity: BudgetEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllEvents(entities: List<BudgetEventEntity>)

    @Query("DELETE FROM budget_events WHERE budget_type = :type AND period_start = :periodStart")
    suspend fun clearEventsForPeriod(type: String, periodStart: String)

    @Query("DELETE FROM budget_events")
    suspend fun deleteAllEvents()
}

@Dao
interface BackupMetadataDao {
    @Query("SELECT * FROM backup_metadata ORDER BY created_at DESC")
    fun observeAll(): Flow<List<BackupMetadataEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BackupMetadataEntity)
}
