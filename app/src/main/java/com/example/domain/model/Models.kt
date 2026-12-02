package com.example.domain.model

enum class TransactionType { INCOME, EXPENSE }
enum class ThemeMode { LIGHT, DARK, SYSTEM }
enum class PeriodType { DAILY, WEEKLY, MONTHLY, YEARLY }
enum class SortOrder { NEWEST, OLDEST }
enum class BudgetType { WEEKLY, MONTHLY }
enum class BudgetStatus { NORMAL, WARNING, REACHED, EXCEEDED }

enum class ExportFormat(val extension: String, val mimeType: String) {
    PDF("pdf", "application/pdf"),
    CSV("csv", "text/csv"),
    XLS("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    JSON("json", "application/json")
}

enum class ExportTransactionFilter { EXPENSE_ONLY, INCOME_ONLY, INCOME_AND_EXPENSE }

data class Category(
    val id: String,
    val name: String,
    val type: TransactionType,
    val isSystem: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

data class Transaction(
    val id: String,
    val type: TransactionType,
    val categoryId: String,
    val amount: Long,
    val description: String?,
    val transactionDate: SpendDate,
    val createdAt: Long,
    val updatedAt: Long
)

data class TransactionWithCategory(
    val transaction: Transaction,
    val categoryName: String,
    val isSystemCategory: Boolean
)

data class DateTransactionGroup(
    val date: SpendDate,
    val totalIncome: Long,
    val totalExpense: Long,
    val items: List<TransactionWithCategory>
)

data class AppSettings(
    val id: Int = 1,
    val openingBalance: Long = 0L,
    val openingBalanceUpdatedAt: Long = 0L,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val budgetEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class BudgetConfig(
    val id: Int,
    val budgetType: BudgetType,
    val budgetAmount: Long,
    val warningThreshold: Int,
    val isEnabled: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

data class BudgetProgress(
    val type: BudgetType,
    val periodStart: SpendDate,
    val periodEnd: SpendDate,
    val limitAmount: Long,
    val spentAmount: Long,
    val remainingAmount: Long,
    val percentage: Double,
    val warningThreshold: Int,
    val status: BudgetStatus
)

data class FinancialSummary(
    val globalBalance: Long,
    val openingBalance: Long,
    val periodIncome: Long,
    val periodExpense: Long
)

data class CategoryStat(
    val categoryId: String,
    val categoryName: String,
    val totalAmount: Long,
    val percentage: Double
)

data class ExportConfig(
    val fileName: String,
    val startMonth: SpendYearMonth,
    val endMonth: SpendYearMonth,
    val transactionFilter: ExportTransactionFilter,
    val categoryId: String?, // null = all categories
    val format: ExportFormat
)

data class BackupMetadata(
    val id: String,
    val fileName: String,
    val backupVersion: Int,
    val createdAt: Long,
    val fileSize: Long
)

object CategoryRules {
    const val EXPENSE_MIN = 10
    const val EXPENSE_MAX = 20
    const val INCOME_MIN = 10
    const val INCOME_MAX = 15
    const val UNKNOWN_NAME = "Unknown"
}
