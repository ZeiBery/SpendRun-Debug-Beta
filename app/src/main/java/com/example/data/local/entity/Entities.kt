package com.example.data.local.entity

import androidx.room.*

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["transaction_date"]),
        Index(value = ["category_id"]),
        Index(value = ["type"]),
        Index(value = ["transaction_date", "type"]),
        Index(value = ["transaction_date", "category_id"])
    ]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "category_id") val categoryId: String,
    @ColumnInfo(name = "amount") val amount: Long,
    @ColumnInfo(name = "description") val description: String?,
    @ColumnInfo(name = "transaction_date") val transactionDate: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(
    tableName = "categories",
    indices = [Index(value = ["type", "name"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "is_system") val isSystem: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "opening_balance") val openingBalance: Long,
    @ColumnInfo(name = "opening_balance_updated_at") val openingBalanceUpdatedAt: Long,
    @ColumnInfo(name = "theme_mode") val themeMode: String,
    @ColumnInfo(name = "budget_enabled") val budgetEnabled: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(
    tableName = "budget_settings",
    indices = [Index(value = ["budget_type"], unique = true)]
)
data class BudgetSettingsEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "budget_type") val budgetType: String,
    @ColumnInfo(name = "budget_amount") val budgetAmount: Long,
    @ColumnInfo(name = "warning_threshold") val warningThreshold: Int,
    @ColumnInfo(name = "is_enabled") val isEnabled: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(
    tableName = "budget_events",
    indices = [Index(value = ["budget_type", "period_start", "status"], unique = true)]
)
data class BudgetEventEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "budget_type") val budgetType: String,
    @ColumnInfo(name = "period_start") val periodStart: String,
    @ColumnInfo(name = "status") val status: String,
    @ColumnInfo(name = "triggered_at") val triggeredAt: Long
)

@Entity(tableName = "backup_metadata")
data class BackupMetadataEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "file_name") val fileName: String,
    @ColumnInfo(name = "backup_version") val backupVersion: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "file_size") val fileSize: Long
)

data class TransactionWithCategoryRow(
    @Embedded val transaction: TransactionEntity,
    @ColumnInfo(name = "category_name") val categoryName: String,
    @ColumnInfo(name = "category_is_system") val categoryIsSystem: Int
)

data class CategoryStatRow(
    @ColumnInfo(name = "category_id") val categoryId: String,
    @ColumnInfo(name = "category_name") val categoryName: String,
    @ColumnInfo(name = "total_amount") val totalAmount: Long
)

data class SummarySumRow(
    @ColumnInfo(name = "total_income") val totalIncome: Long,
    @ColumnInfo(name = "total_expense") val totalExpense: Long
)
