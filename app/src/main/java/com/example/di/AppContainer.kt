package com.example.di

import android.content.Context
import com.example.data.backup.EncryptedBackupManager
import com.example.data.export.StreamedReportExporter
import com.example.data.local.SpendRunDatabase
import com.example.data.local.ThemePreferenceCache
import com.example.data.notification.BudgetNotificationHelper
import com.example.data.repository.*
import com.example.domain.usecase.*

class AppContainer(context: Context) {
    private val db = SpendRunDatabase.create(context)
    private val notifier = BudgetNotificationHelper(context)
    private val backupManager = EncryptedBackupManager()
    val themePreferenceCache = ThemePreferenceCache(context)

    val settingsRepository = SettingsRepositoryImpl(db, themePreferenceCache)
    val transactionRepository = TransactionRepositoryImpl(db)
    val categoryRepository = CategoryRepositoryImpl(db)
    val budgetRepository = BudgetRepositoryImpl(db)
    val backupRepository = BackupRepositoryImpl(context, db, backupManager)

    val evaluateBudgetUseCase = EvaluateBudgetUseCase(
        settingsRepository, budgetRepository, transactionRepository, notifier
    )
    val saveTransactionUseCase = SaveTransactionUseCase(
        transactionRepository, categoryRepository, evaluateBudgetUseCase
    )
    val deleteTransactionUseCase = DeleteTransactionUseCase(
        transactionRepository, evaluateBudgetUseCase
    )
    val observeDashboardSummaryUseCase = ObserveDashboardSummaryUseCase(
        settingsRepository, transactionRepository
    )
    val observeGroupedTransactionsUseCase = ObserveGroupedTransactionsUseCase(transactionRepository)
    val categoryUseCases = CategoryUseCases(categoryRepository)
    val observeAnalyticsUseCase = ObserveAnalyticsUseCase(transactionRepository)
    val exportReportUseCase = ExportReportUseCase(StreamedReportExporter(context, transactionRepository))
    val backupRestoreUseCases = BackupRestoreUseCases(backupRepository)
}
