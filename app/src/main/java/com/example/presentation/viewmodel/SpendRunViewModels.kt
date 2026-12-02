package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.di.AppContainer
import com.example.domain.model.*
import com.example.domain.usecase.AnalyticsSnapshot
import com.example.domain.usecase.PeriodRangeCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AppInitUiState {
    data object Loading : AppInitUiState
    data object NeedsOnboarding : AppInitUiState
    data class Ready(val settings: AppSettings) : AppInitUiState
}

class MainViewModel(private val container: AppContainer) : ViewModel() {
    val initState: StateFlow<AppInitUiState> = container.settingsRepository.observeSettings()
        .map { settings ->
            if (settings == null) AppInitUiState.NeedsOnboarding else AppInitUiState.Ready(settings)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppInitUiState.Loading)

    fun initializeApp(openingBalance: Long) {
        viewModelScope.launch {
            container.settingsRepository.initializeApp(openingBalance)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(private val container: AppContainer) : ViewModel() {
    private val _periodType = MutableStateFlow(PeriodType.MONTHLY)
    val periodType: StateFlow<PeriodType> = _periodType.asStateFlow()

    private val _referenceDate = MutableStateFlow(SpendDate.today())
    val referenceDate: StateFlow<SpendDate> = _referenceDate.asStateFlow()

    val periodRange: StateFlow<Pair<SpendDate, SpendDate>> = combine(_periodType, _referenceDate) { pt, ref ->
        PeriodRangeCalculator.rangeFor(pt, ref)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PeriodRangeCalculator.rangeFor(PeriodType.MONTHLY, SpendDate.today()))

    val summary: StateFlow<FinancialSummary> = periodRange
        .flatMapLatest { (start, end) -> container.observeDashboardSummaryUseCase(start, end) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FinancialSummary(0L, 0L, 0L, 0L))

    val activeBudgets: StateFlow<List<BudgetProgress>> = container.evaluateBudgetUseCase.observeActiveBudgets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTransactions: StateFlow<List<TransactionWithCategory>> =
        container.transactionRepository.observeAllWithCategory()
            .map { it.take(5) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectPeriodType(type: PeriodType) {
        _periodType.value = type
    }

    fun stepPeriod(delta: Int) {
        val current = _referenceDate.value
        _referenceDate.value = when (_periodType.value) {
            PeriodType.DAILY -> current.plusDays(delta)
            PeriodType.WEEKLY -> current.plusWeeks(delta)
            PeriodType.MONTHLY -> current.plusMonths(delta)
            PeriodType.YEARLY -> current.plusYears(delta)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModel(private val container: AppContainer) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _typeFilter = MutableStateFlow<TransactionType?>(null)
    val typeFilter: StateFlow<TransactionType?> = _typeFilter.asStateFlow()

    private val _categoryFilter = MutableStateFlow<Category?>(null)
    val categoryFilter: StateFlow<Category?> = _categoryFilter.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.NEWEST)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    val categories: StateFlow<List<Category>> = container.categoryUseCases.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groupedTransactions: StateFlow<List<DateTransactionGroup>> = combine(
        _query, _typeFilter, _categoryFilter, _sortOrder
    ) { q, tf, cf, so ->
        listOf(q, tf, cf?.id, so)
    }.flatMapLatest {
        container.observeGroupedTransactionsUseCase(
            query = _query.value,
            typeFilter = _typeFilter.value,
            categoryFilterId = _categoryFilter.value?.id,
            sortOrder = _sortOrder.value
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setQuery(value: String) { _query.value = value }
    fun toggleTypeFilter(type: TransactionType) {
        _typeFilter.value = if (_typeFilter.value == type) null else type
    }
    fun setCategoryFilter(category: Category?) { _categoryFilter.value = category }
    fun clearFilters() { _typeFilter.value = null; _categoryFilter.value = null }
    fun toggleSortOrder() {
        _sortOrder.value = if (_sortOrder.value == SortOrder.NEWEST) SortOrder.OLDEST else SortOrder.NEWEST
    }
    fun deleteTransaction(id: String) {
        viewModelScope.launch { container.deleteTransactionUseCase(id) }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModel(private val container: AppContainer) : ViewModel() {
    private val _periodType = MutableStateFlow(PeriodType.MONTHLY)
    val periodType: StateFlow<PeriodType> = _periodType.asStateFlow()

    private val _referenceDate = MutableStateFlow(SpendDate.today())
    val referenceDate: StateFlow<SpendDate> = _referenceDate.asStateFlow()

    val periodRange: StateFlow<Pair<SpendDate, SpendDate>> = combine(_periodType, _referenceDate) { pt, ref ->
        PeriodRangeCalculator.rangeFor(pt, ref)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PeriodRangeCalculator.rangeFor(PeriodType.MONTHLY, SpendDate.today()))

    val snapshot: StateFlow<AnalyticsSnapshot> = periodRange
        .flatMapLatest { (start, end) -> container.observeAnalyticsUseCase(start, end) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsSnapshot(0L, 0L, 0L, emptyList()))

    fun selectPeriodType(type: PeriodType) { _periodType.value = type }
    fun stepPeriod(delta: Int) {
        val current = _referenceDate.value
        _referenceDate.value = when (_periodType.value) {
            PeriodType.DAILY -> current.plusDays(delta)
            PeriodType.WEEKLY -> current.plusWeeks(delta)
            PeriodType.MONTHLY -> current.plusMonths(delta)
            PeriodType.YEARLY -> current.plusYears(delta)
        }
    }
}

class SpendRunViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(container) as T
        modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(container) as T
        modelClass.isAssignableFrom(TransactionsViewModel::class.java) -> TransactionsViewModel(container) as T
        modelClass.isAssignableFrom(AnalyticsViewModel::class.java) -> AnalyticsViewModel(container) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
