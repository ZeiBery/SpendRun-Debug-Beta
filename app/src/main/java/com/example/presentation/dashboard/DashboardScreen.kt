package com.example.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppContainer
import com.example.domain.model.*
import com.example.presentation.util.CurrencyFormatter
import com.example.presentation.util.DateFormatter
import com.example.presentation.viewmodel.DashboardViewModel
import com.example.presentation.viewmodel.SpendRunViewModelFactory
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    container: AppContainer,
    onAddTransaction: () -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenTransaction: (String) -> Unit
) {
    val vm: DashboardViewModel = viewModel(factory = SpendRunViewModelFactory(container))
    val periodType by vm.periodType.collectAsStateWithLifecycle()
    val periodRange by vm.periodRange.collectAsStateWithLifecycle()
    val summary by vm.summary.collectAsStateWithLifecycle()
    val activeBudgets by vm.activeBudgets.collectAsStateWithLifecycle()
    val recent by vm.recentTransactions.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("dashboard_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Transaksi")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
            ) {
                item {
                    Column {
                        Text("SpendRun", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Pace Your Money, Run Your Budget.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Global Balance Hero Card
                item {
                    val heroBrush = Brush.linearGradient(
                        colors = listOf(
                            SpendRunColors.Charcoal,
                            SpendRunColors.Charcoal.copy(alpha = 0.90f)
                        )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SpendRunShapes.LargeCard)
                            .background(heroBrush)
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                "Global Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = SpendRunColors.SportYellow
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                CurrencyFormatter.format(summary.globalBalance),
                                style = MaterialTheme.typography.displaySmall,
                                color = if (summary.globalBalance < 0) SpendRunColors.ExpenseCoral else SpendRunColors.DarkText
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Saldo Awal: ${CurrencyFormatter.format(summary.openingBalance)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpendRunColors.DarkSecondaryText
                            )
                        }
                    }
                }

                // Period Selector + Income/Expense Summary
                item {
                    Card(
                        shape = SpendRunShapes.StandardCard,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    PeriodType.DAILY to "Harian",
                                    PeriodType.WEEKLY to "Mingguan",
                                    PeriodType.MONTHLY to "Bulanan",
                                    PeriodType.YEARLY to "Tahunan"
                                ).forEach { (pt, label) ->
                                    FilterChip(
                                        selected = periodType == pt,
                                        onClick = { vm.selectPeriodType(pt) },
                                        label = {
                                            Text(
                                                label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        shape = SpendRunShapes.Chip,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("dashboard_period_${pt.name.lowercase()}")
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { vm.stepPeriod(-1) },
                                    modifier = Modifier.testTag("dashboard_prev_period")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Periode sebelumnya")
                                }
                                Text(
                                    if (periodRange.first == periodRange.second) {
                                        DateFormatter.formatFull(periodRange.first)
                                    } else {
                                        "${DateFormatter.formatFull(periodRange.first)} - ${DateFormatter.formatFull(periodRange.second)}"
                                    },
                                    style = MaterialTheme.typography.labelSmall
                                )
                                IconButton(
                                    onClick = { vm.stepPeriod(1) },
                                    modifier = Modifier.testTag("dashboard_next_period")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Periode berikutnya")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    shape = SpendRunShapes.Input,
                                    color = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("Pemasukan", style = MaterialTheme.typography.labelSmall)
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            CurrencyFormatter.format(summary.periodIncome),
                                            fontWeight = FontWeight.Bold,
                                            color = SpendRunColors.IncomeEmerald
                                        )
                                    }
                                }
                                Surface(
                                    shape = SpendRunShapes.Input,
                                    color = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("Pengeluaran", style = MaterialTheme.typography.labelSmall)
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            CurrencyFormatter.format(summary.periodExpense),
                                            fontWeight = FontWeight.Bold,
                                            color = SpendRunColors.ExpenseCoral
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Budget Overview (only if enabled & configured)
                if (activeBudgets.isNotEmpty()) {
                    item {
                        Card(
                            shape = SpendRunShapes.StandardCard,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Anggaran Aktif", style = MaterialTheme.typography.titleMedium)
                                activeBudgets.forEach { b ->
                                    val statusColor = when (b.status) {
                                        BudgetStatus.NORMAL -> SpendRunColors.IncomeEmerald
                                        BudgetStatus.WARNING -> SpendRunColors.WarningOrange
                                        BudgetStatus.REACHED -> SpendRunColors.WarningOrange
                                        BudgetStatus.EXCEEDED -> SpendRunColors.ExpenseCoral
                                    }
                                    Column {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                if (b.type == BudgetType.WEEKLY) "Mingguan" else "Bulanan",
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                "${b.percentage.roundToInt()}% (${b.status.name})",
                                                color = statusColor,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { (b.percentage.toFloat() / 100f).coerceIn(0f, 1f) },
                                            color = statusColor,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .padding(vertical = 2.dp)
                                                .clip(SpendRunShapes.Chip)
                                        )
                                        Text(
                                            "Terpakai ${CurrencyFormatter.format(b.spentAmount)} / ${CurrencyFormatter.format(b.limitAmount)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Recent Transactions Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Transaksi Terbaru", style = MaterialTheme.typography.titleMedium)
                        TextButton(
                            onClick = onViewAllTransactions,
                            modifier = Modifier.testTag("dashboard_view_all_button")
                        ) {
                            Text("Lihat Semua")
                        }
                    }
                }

                if (recent.isEmpty()) {
                    item {
                        Card(
                            shape = SpendRunShapes.StandardCard,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                Modifier.padding(24.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Belum ada transaksi tercatat.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = onAddTransaction,
                                    shape = SpendRunShapes.Button,
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("dashboard_empty_add_button")
                                ) {
                                    Text("Catat Transaksi Pertama")
                                }
                            }
                        }
                    }
                } else {
                    items(recent, key = { it.transaction.id }) { item ->
                        val tx = item.transaction
                        val isIncome = tx.type == TransactionType.INCOME
                        Card(
                            onClick = { onOpenTransaction(tx.id) },
                            shape = SpendRunShapes.StandardCard,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth().testTag("recent_tx_card_${tx.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                    contentDescription = if (isIncome) "Pemasukan" else "Pengeluaran",
                                    tint = if (isIncome) SpendRunColors.IncomeEmerald else SpendRunColors.ExpenseCoral
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.categoryName, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${DateFormatter.formatFull(tx.transactionDate)} • ${tx.description ?: item.categoryName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    CurrencyFormatter.format(
                                        if (isIncome) tx.amount else -tx.amount,
                                        showPlus = isIncome
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIncome) SpendRunColors.IncomeEmerald else SpendRunColors.ExpenseCoral
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
