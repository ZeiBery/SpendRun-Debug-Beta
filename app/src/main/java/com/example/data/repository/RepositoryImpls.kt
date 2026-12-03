package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.backup.EncryptedBackupManager
import com.example.data.local.SpendRunDatabase
import com.example.data.local.ThemePreferenceCache
import com.example.data.local.entity.*
import com.example.data.mapper.*
import com.example.domain.model.*
import com.example.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class SettingsRepositoryImpl(
    private val db: SpendRunDatabase,
    private val themeCache: ThemePreferenceCache? = null
) : SettingsRepository {
    private val settingsDao = db.settingsDao()
    private val categoryDao = db.categoryDao()
    private val budgetDao = db.budgetDao()

    override fun observeSettings(): Flow<AppSettings?> =
        settingsDao.observe().map { entity ->
            entity?.toDomain()?.also { themeCache?.setThemeMode(it.themeMode) }
        }

    override suspend fun getSettings(): AppSettings? =
        settingsDao.get()?.toDomain()?.also { themeCache?.setThemeMode(it.themeMode) }

    override suspend fun initializeApp(openingBalance: Long) {
        require(openingBalance >= 0L) { "Saldo awal tidak boleh bernilai negatif." }
        val now = System.currentTimeMillis()
        db.withTransaction {
            if (settingsDao.get() == null) {
                settingsDao.upsert(
                    AppSettingsEntity(
                        id = 1,
                        openingBalance = openingBalance,
                        openingBalanceUpdatedAt = now,
                        themeMode = ThemeMode.SYSTEM.name,
                        budgetEnabled = 0,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
            if (categoryDao.getAllRaw().isEmpty()) {
                val defaultExpense = listOf(
                    "Makanan & Minuman", "Transportasi", "Belanja", "Tagihan & Utilitas",
                    "Kesehatan", "Hiburan", "Pendidikan", "Tempat Tinggal", "Pulsa & Internet", "Lainnya"
                )
                val defaultIncome = listOf(
                    "Gaji", "Bonus", "Freelance", "Bisnis", "Investasi",
                    "Dividen", "Hadiah", "Refund", "Penjualan", "Lainnya"
                )
                val entities = defaultExpense.map {
                    CategoryEntity(UUID.randomUUID().toString(), it, TransactionType.EXPENSE.name, 0, now, now)
                } + defaultIncome.map {
                    CategoryEntity(UUID.randomUUID().toString(), it, TransactionType.INCOME.name, 0, now, now)
                }
                categoryDao.insertAll(entities)
            }
            if (budgetDao.getAllSettingsRaw().isEmpty()) {
                budgetDao.insertAllSettings(
                    listOf(
                        BudgetSettingsEntity(0, BudgetType.WEEKLY.name, 0L, 80, 0, now, now),
                        BudgetSettingsEntity(0, BudgetType.MONTHLY.name, 0L, 80, 0, now, now)
                    )
                )
            }
        }
    }

    override suspend fun updateOpeningBalance(amount: Long) {
        require(amount >= 0L) { "Saldo awal tidak boleh bernilai negatif." }
        val current = settingsDao.get() ?: error("Konfigurasi aplikasi belum diinisialisasi.")
        val now = System.currentTimeMillis()
        settingsDao.upsert(
            current.copy(openingBalance = amount, openingBalanceUpdatedAt = now, updatedAt = now)
        )
    }

    override suspend fun updateTheme(mode: ThemeMode) {
        themeCache?.setThemeMode(mode)
        val current = settingsDao.get() ?: return
        settingsDao.upsert(current.copy(themeMode = mode.name, updatedAt = System.currentTimeMillis()))
    }

    override suspend fun setBudgetFeatureEnabled(enabled: Boolean) {
        val current = settingsDao.get() ?: return
        settingsDao.upsert(
            current.copy(budgetEnabled = if (enabled) 1 else 0, updatedAt = System.currentTimeMillis())
        )
    }
}

class TransactionRepositoryImpl(private val db: SpendRunDatabase) : TransactionRepository {
    private val dao = db.transactionDao()

    override fun observeAllWithCategory(): Flow<List<TransactionWithCategory>> =
        dao.observeAllWithCategory().map { rows -> rows.map { it.toDomain() } }

    override fun observeGlobalBalanceComponents(): Flow<Pair<Long, Long>> =
        dao.observeGlobalTotals().map { it.totalIncome to it.totalExpense }

    override fun observePeriodSummary(start: SpendDate, end: SpendDate): Flow<Pair<Long, Long>> =
        dao.observePeriodTotals(start.toString(), end.toString()).map { it.totalIncome to it.totalExpense }

    override fun observeExpenseByCategory(start: SpendDate, end: SpendDate): Flow<List<CategoryStat>> =
        dao.observeExpenseByCategory(start.toString(), end.toString()).map { rows ->
            rows.map { CategoryStat(it.categoryId, it.categoryName, it.totalAmount, 0.0) }
        }

    override suspend fun getById(id: String): TransactionWithCategory? =
        dao.getByIdWithCategory(id)?.toDomain()

    override suspend fun upsert(transaction: Transaction) {
        db.withTransaction { dao.upsert(transaction.toEntity()) }
    }

    override suspend fun deleteById(id: String) {
        db.withTransaction { dao.deleteById(id) }
    }

    override suspend fun getTransactionsPaged(
        start: SpendDate,
        end: SpendDate,
        type: TransactionType?,
        categoryId: String?,
        limit: Int,
        offset: Int
    ): List<TransactionWithCategory> =
        dao.getFilteredPaged(start.toString(), end.toString(), type?.name, categoryId, limit, offset)
            .map { it.toDomain() }

    override suspend fun countFiltered(
        start: SpendDate,
        end: SpendDate,
        type: TransactionType?,
        categoryId: String?
    ): Int = dao.countFiltered(start.toString(), end.toString(), type?.name, categoryId)
}

class CategoryRepositoryImpl(private val db: SpendRunDatabase) : CategoryRepository {
    private val dao = db.categoryDao()
    private val txDao = db.transactionDao()

    override fun observeCategories(type: TransactionType?): Flow<List<Category>> =
        (if (type == null) dao.observeAll() else dao.observeByType(type.name))
            .map { list -> list.map { it.toDomain() } }

    override suspend fun getCategories(type: TransactionType): List<Category> =
        dao.getByType(type.name).map { it.toDomain() }

    override suspend fun addCategory(name: String, type: TransactionType): Result<Category> = runCatching {
        val clean = name.trim()
        require(clean.isNotEmpty()) { "Nama kategori tidak boleh kosong." }
        require(!clean.equals(CategoryRules.UNKNOWN_NAME, ignoreCase = true)) {
            "Nama Unknown dicadangkan untuk kategori sistem."
        }
        val max = if (type == TransactionType.EXPENSE) CategoryRules.EXPENSE_MAX else CategoryRules.INCOME_MAX
        val count = dao.countUserCategories(type.name)
        require(count < max) { "Batas maksimum kategori ($max) telah tercapai." }
        require(dao.countDuplicateName(type.name, clean, "") == 0) {
            "Kategori \"$clean\" sudah ada."
        }
        val now = System.currentTimeMillis()
        val entity = CategoryEntity(UUID.randomUUID().toString(), clean, type.name, 0, now, now)
        dao.insert(entity)
        entity.toDomain()
    }

    override suspend fun renameCategory(id: String, newName: String): Result<Unit> = runCatching {
        val clean = newName.trim()
        require(clean.isNotEmpty()) { "Nama kategori tidak boleh kosong." }
        val existing = dao.getById(id) ?: error("Kategori tidak ditemukan.")
        require(existing.isSystem == 0) { "Kategori sistem tidak dapat diubah namanya." }
        require(!clean.equals(CategoryRules.UNKNOWN_NAME, ignoreCase = true)) {
            "Nama Unknown dicadangkan untuk kategori sistem."
        }
        require(dao.countDuplicateName(existing.type, clean, id) == 0) {
            "Kategori \"$clean\" sudah ada."
        }
        dao.updateName(id, clean, System.currentTimeMillis())
    }

    override suspend fun deleteCategoryAtomically(id: String): Result<Unit> = runCatching {
        db.withTransaction {
            val target = dao.getById(id) ?: error("Kategori tidak ditemukan.")
            require(target.isSystem == 0) { "Kategori sistem tidak dapat dihapus." }

            val min = if (target.type == TransactionType.EXPENSE.name) {
                CategoryRules.EXPENSE_MIN
            } else {
                CategoryRules.INCOME_MIN
            }
            val userCount = dao.countUserCategories(target.type)
            require(userCount > min) {
                "Minimal $min kategori harus dipertahankan."
            }

            val usedCount = txDao.countByCategory(id)
            if (usedCount > 0) {
                val now = System.currentTimeMillis()
                val unknown = dao.findUnknownByType(target.type) ?: run {
                    val created = CategoryEntity(
                        id = UUID.randomUUID().toString(),
                        name = CategoryRules.UNKNOWN_NAME,
                        type = target.type,
                        isSystem = 1,
                        createdAt = now,
                        updatedAt = now
                    )
                    dao.insert(created)
                    created
                }
                txDao.reassignCategory(id, unknown.id, now)
            }
            dao.deleteById(id)
        }
    }
}

class BudgetRepositoryImpl(private val db: SpendRunDatabase) : BudgetRepository {
    private val budgetDao = db.budgetDao()
    private val txDao = db.transactionDao()

    override fun observeBudgets(): Flow<List<BudgetConfig>> =
        budgetDao.observeSettings().map { list -> list.map { it.toDomain() } }

    override suspend fun saveBudget(type: BudgetType, amount: Long, threshold: Int, enabled: Boolean) {
        if (enabled) require(amount > 0L) { "Batas anggaran harus lebih besar dari Rp0." }
        require(threshold in 25..99) { "Ambang peringatan harus antara 25% hingga 99%." }
        val existing = budgetDao.getByType(type.name)
        val now = System.currentTimeMillis()
        budgetDao.upsertSetting(
            BudgetSettingsEntity(
                id = existing?.id ?: 0,
                budgetType = type.name,
                budgetAmount = amount,
                warningThreshold = threshold,
                isEnabled = if (enabled) 1 else 0,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
        )
    }

    override suspend fun getExpenseSumForPeriod(start: SpendDate, end: SpendDate): Long =
        txDao.getExpenseSum(start.toString(), end.toString())

    override suspend fun hasEventBeenTriggered(
        type: BudgetType,
        periodStart: SpendDate,
        status: BudgetStatus
    ): Boolean = budgetDao.hasEvent(type.name, periodStart.toString(), status.name) > 0

    override suspend fun recordEvent(type: BudgetType, periodStart: SpendDate, status: BudgetStatus) {
        budgetDao.insertEvent(
            BudgetEventEntity(
                id = UUID.randomUUID().toString(),
                budgetType = type.name,
                periodStart = periodStart.toString(),
                status = status.name,
                triggeredAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun clearEventsForPeriod(type: BudgetType, periodStart: SpendDate) {
        budgetDao.clearEventsForPeriod(type.name, periodStart.toString())
    }
}

class BackupRepositoryImpl(
    private val context: Context,
    private val db: SpendRunDatabase,
    private val backupManager: EncryptedBackupManager
) : BackupRepository {
    override fun observeMetadata(): Flow<List<BackupMetadata>> =
        db.backupMetadataDao().observeAll().map { it.map { row -> row.toDomain() } }

    override suspend fun createEncryptedBackup(targetUri: Uri, passphrase: String): Result<BackupMetadata> =
        backupManager.createBackup(context, db, targetUri, passphrase)

    override suspend fun restoreEncryptedBackup(sourceUri: Uri, passphrase: String): Result<Unit> =
        backupManager.restoreBackup(context, db, sourceUri, passphrase)
}
