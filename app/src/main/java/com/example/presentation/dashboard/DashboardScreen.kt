package com.example.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppContainer
import com.example.domain.model.*
import com.example.presentation.components.ClickableSpendRunCard
import com.example.presentation.components.SpendRunCard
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
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = SpendRunColors.SportYellow,
                contentColor = SpendRunColors.Charcoal,
                shape = SpendRunShapes.Button,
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
                // Header: App name + current period/date (UI/UX v1.3 Section 5.3)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("SpendRun", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                DateFormatter.formatFull(SpendDate.today()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = SpendRunShapes.Chip,
                            color = SpendRunColors.SportYellow
                        ) {
                            Text(
                                text = "v1.3",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SpendRunColors.Charcoal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Global Balance Card (UI/UX v1.3 Section 5.4: Charcoal/Dark Gray, white text, Sport Yellow accent)
                item {
                    val cardBg = if (MaterialTheme.colorScheme.background == SpendRunColors.DarkBackground) {
                        SpendRunColors.DarkElevated
                    } else {
                        SpendRunColors.Charcoal
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SpendRunShapes.LargeCard)
                            .background(cardBg)
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Global Balance",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SpendRunColors.SportYellow,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(4.dp)
                                        .clip(SpendRunShapes.Chip)
                                        .background(SpendRunColors.SportYellow)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                CurrencyFormatter.format(summary.globalBalance),
                                style = MaterialTheme.typography.displaySmall,
                                color = if (summary.globalBalance < 0) {
                                    SpendRunColors.ExpenseCoral
                                } else {
                                    SpendRunColors.DarkPrimaryText
                                }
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

                // Period Selector + Income/Expense Summary (UI/UX v1.3 Section 5.5)
                item {
                    SpendRunCard(modifier = Modifier.fillMaxWidth()) {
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
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SpendRunColors.SportYellow,
                                            selectedLabelColor = SpendRunColors.Charcoal
                                        ),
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
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.ArrowDownward,
                                                contentDescription = null,
                                                tint = SpendRunColors.IncomeEmerald,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("Pemasukan", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            CurrencyFormatter.format(summary.periodIncome, showPlus = summary.periodIncome > 0),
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
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.ArrowUpward,
                                                contentDescription = null,
                                                tint = SpendRunColors.ExpenseCoral,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("Pengeluaran", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            CurrencyFormatter.format(
                                                if (summary.periodExpense > 0) -summary.periodExpense else 0L
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = SpendRunColors.ExpenseCoral
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Budget Overview (UI/UX v1.3 Section 5.6 + Section 2.4 rule 8: icon + label, not color-only)
                if (activeBudgets.isNotEmpty()) {
                    item {
                        SpendRunCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Anggaran Aktif", style = MaterialTheme.typography.titleMedium)
                                activeBudgets.forEach { b ->
                                    val (statusColor, statusIcon, statusLabel) = when (b.status) {
                                        BudgetStatus.NORMAL -> Triple(SpendRunColors.IncomeEmerald, Icons.Rounded.CheckCircle, "Normal")
                                        BudgetStatus.WARNING -> Triple(SpendRunColors.WarningOrange, Icons.Rounded.Warning, "Warning")
                                        BudgetStatus.REACHED -> Triple(SpendRunColors.WarningOrange, Icons.Rounded.Info, "Reached")
                                        BudgetStatus.EXCEEDED -> Triple(SpendRunColors.ExpenseCoral, Icons.Rounded.Error, "Exceeded")
                                    }
                                    Column {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                if (b.type == BudgetType.WEEKLY) "Mingguan" else "Bulanan",
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    statusIcon,
                                                    contentDescription = statusLabel,
                                                    tint = statusColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    "${b.percentage.roundToInt()}% • $statusLabel",
                                                    color = statusColor,
                                                    fontWeight = FontWeight.SemiBold,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                        LinearProgressIndicator(
                                            progress = { (b.percentage.toFloat() / 100f).coerceIn(0f, 1f) },
                                            color = statusColor,
                                            trackColor = MaterialTheme.colorScheme.background,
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
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.onBackground
                            ),
                            modifier = Modifier.testTag("dashboard_view_all_button")
                        ) {
                            Text("Lihat Semua", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (recent.isEmpty()) {
                    item {
                        SpendRunCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.padding(24.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Belum ada transaksi tercatat.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = onAddTransaction,
                                    shape = SpendRunShapes.Button,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SpendRunColors.SportYellow,
                                        contentColor = SpendRunColors.Charcoal
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("dashboard_empty_add_button")
                                ) {
                                    Text("Catat Transaksi Pertama", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(recent, key = { it.transaction.id }) { item ->
                        val tx = item.transaction
                        val isIncome = tx.type == TransactionType.INCOME
                        ClickableSpendRunCard(
                            onClick = { onOpenTransaction(tx.id) },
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
