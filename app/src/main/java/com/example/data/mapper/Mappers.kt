package com.example.data.mapper

import com.example.data.local.entity.*
import com.example.domain.model.*

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name,
    type = TransactionType.valueOf(type),
    isSystem = isSystem == 1,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun TransactionEntity.toDomain() = Transaction(
    id = id,
    type = TransactionType.valueOf(type),
    categoryId = categoryId,
    amount = amount,
    description = description,
    transactionDate = SpendDate.parse(transactionDate),
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    type = type.name,
    categoryId = categoryId,
    amount = amount,
    description = description,
    transactionDate = transactionDate.toString(),
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun TransactionWithCategoryRow.toDomain() = TransactionWithCategory(
    transaction = transaction.toDomain(),
    categoryName = categoryName,
    isSystemCategory = categoryIsSystem == 1
)

fun AppSettingsEntity.toDomain() = AppSettings(
    id = id,
    openingBalance = openingBalance,
    openingBalanceUpdatedAt = openingBalanceUpdatedAt,
    themeMode = ThemeMode.valueOf(themeMode),
    budgetEnabled = budgetEnabled == 1,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun BudgetSettingsEntity.toDomain() = BudgetConfig(
    id = id,
    budgetType = BudgetType.valueOf(budgetType),
    budgetAmount = budgetAmount,
    warningThreshold = warningThreshold,
    isEnabled = isEnabled == 1,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun BackupMetadataEntity.toDomain() = BackupMetadata(
    id = id,
    fileName = fileName,
    backupVersion = backupVersion,
    createdAt = createdAt,
    fileSize = fileSize
)
