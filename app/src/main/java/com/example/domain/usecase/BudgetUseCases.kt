package com.example.domain.usecase

import com.example.domain.model.*
import com.example.domain.repository.BudgetRepository
import com.example.domain.repository.SettingsRepository
import com.example.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull

interface BudgetNotifier {
    fun notifyStatusChanged(type: BudgetType, status: BudgetStatus, percentage: Double, spent: Long, limit: Long)
}

object PeriodRangeCalculator {
    fun weeklyRange(reference: SpendDate): Pair<SpendDate, SpendDate> =
        reference.startOfWeekMonday() to reference.endOfWeekSunday()

    fun monthlyRange(reference: SpendDate): Pair<SpendDate, SpendDate> =
        reference.startOfMonth() to reference.endOfMonth()

    fun rangeFor(periodType: PeriodType, reference: SpendDate): Pair<SpendDate, SpendDate> = when (periodType) {
        PeriodType.DAILY -> reference to reference
        PeriodType.WEEKLY -> weeklyRange(reference)
        PeriodType.MONTHLY -> monthlyRange(reference)
        PeriodType.YEARLY -> reference.startOfYear() to reference.endOfYear()
    }
}

class EvaluateBudgetUseCase(
    private val settingsRepo: SettingsRepository,
    private val budgetRepo: BudgetRepository,
    private val transactionRepo: TransactionRepository,
    private val notifier: BudgetNotifier
) {
    companion object {
        fun computeStatus(percentage: Double, threshold: Int): BudgetStatus = when {
            percentage > 100.0 -> BudgetStatus.EXCEEDED
            percentage == 100.0 -> BudgetStatus.REACHED
            percentage >= threshold.toDouble() -> BudgetStatus.WARNING
            else -> BudgetStatus.NORMAL
        }
    }

    suspend fun evaluateForDates(dates: List<SpendDate>) {
        val settings = settingsRepo.getSettings() ?: return
        if (!settings.budgetEnabled) return

        val today = SpendDate.today()
        val todayWeekly = PeriodRangeCalculator.weeklyRange(today)
        val todayMonthly = PeriodRangeCalculator.monthlyRange(today)

        dates.forEach { date ->
            val w = PeriodRangeCalculator.weeklyRange(date)
            val m = PeriodRangeCalculator.monthlyRange(date)
            evaluateSinglePeriod(BudgetType.WEEKLY, w.first, w.second, notify = (w == todayWeekly))
            evaluateSinglePeriod(BudgetType.MONTHLY, m.first, m.second, notify = (m == todayMonthly))
        }
        evaluateSinglePeriod(BudgetType.WEEKLY, todayWeekly.first, todayWeekly.second, notify = true)
        evaluateSinglePeriod(BudgetType.MONTHLY, todayMonthly.first, todayMonthly.second, notify = true)
    }

    private suspend fun evaluateSinglePeriod(
        type: BudgetType,
        start: SpendDate,
        end: SpendDate,
        notify: Boolean
    ) {
        val allConfigs = budgetRepo.observeBudgets().firstOrNull().orEmpty()
        val cfg = allConfigs.firstOrNull { it.budgetType == type } ?: return
        if (!cfg.isEnabled || cfg.budgetAmount <= 0L) return

        val spent = budgetRepo.getExpenseSumForPeriod(start, end)
        val pct = (spent.toDouble() / cfg.budgetAmount.toDouble()) * 100.0
        val status = computeStatus(pct, cfg.warningThreshold)

        if (status == BudgetStatus.NORMAL) {
            budgetRepo.clearEventsForPeriod(type, start)
            return
        }

        val alreadyTriggered = budgetRepo.hasEventBeenTriggered(type, start, status)
        if (!alreadyTriggered && notify) {
            budgetRepo.recordEvent(type, start, status)
            notifier.notifyStatusChanged(type, status, pct, spent, cfg.budgetAmount)
        }
    }

    // Reactive observation: triggers recalculation automatically whenever transactions change!
    fun observeActiveBudgets(reference: SpendDate = SpendDate.today()): Flow<List<BudgetProgress>> {
        val weeklyRange = PeriodRangeCalculator.weeklyRange(reference)
        val monthlyRange = PeriodRangeCalculator.monthlyRange(reference)
        return combine(
            settingsRepo.observeSettings(),
            budgetRepo.observeBudgets(),
            transactionRepo.observePeriodSummary(weeklyRange.first, weeklyRange.second),
            transactionRepo.observePeriodSummary(monthlyRange.first, monthlyRange.second)
        ) { settings, configs, weeklySummary, monthlySummary ->
            if (settings?.budgetEnabled != true) return@combine emptyList()
            configs.filter { it.isEnabled && it.budgetAmount > 0 }.map { cfg ->
                val (range, spent) = when (cfg.budgetType) {
                    BudgetType.WEEKLY -> weeklyRange to weeklySummary.second
                    BudgetType.MONTHLY -> monthlyRange to monthlySummary.second
                }
                val pct = (spent.toDouble() / cfg.budgetAmount.toDouble()) * 100.0
                BudgetProgress(
                    type = cfg.budgetType,
                    periodStart = range.first,
                    periodEnd = range.second,
                    limitAmount = cfg.budgetAmount,
                    spentAmount = spent,
                    remainingAmount = cfg.budgetAmount - spent,
                    percentage = pct,
                    warningThreshold = cfg.warningThreshold,
                    status = computeStatus(pct, cfg.warningThreshold)
                )
            }
        }
    }
}
