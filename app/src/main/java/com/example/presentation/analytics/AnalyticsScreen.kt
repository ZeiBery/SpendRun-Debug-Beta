package com.example.presentation.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import com.example.domain.model.PeriodType
import com.example.presentation.components.ChartPalette
import com.example.presentation.components.ExpenseDonutChart
import com.example.presentation.components.IncomeExpenseBarChart
import com.example.presentation.util.CurrencyFormatter
import com.example.presentation.util.DateFormatter
import com.example.presentation.viewmodel.AnalyticsViewModel
import com.example.presentation.viewmodel.SpendRunViewModelFactory
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes
import java.util.Locale

@Composable
fun AnalyticsScreen(container: AppContainer) {
    val vm: AnalyticsViewModel = viewModel(factory = SpendRunViewModelFactory(container))
    val periodType by vm.periodType.collectAsStateWithLifecycle()
    val periodRange by vm.periodRange.collectAsStateWithLifecycle()
    val snapshot by vm.snapshot.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {
            item { Text("Analytics", style = MaterialTheme.typography.headlineMedium) }

            item {
                Card(
                    shape = SpendRunShapes.StandardCard,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("analytics_period_${pt.name.lowercase()}")
                                )
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { vm.stepPeriod(-1) },
                                modifier = Modifier.testTag("analytics_prev_period")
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
                                modifier = Modifier.testTag("analytics_next_period")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Periode berikutnya")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = SpendRunShapes.StandardCard,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Pemasukan")
                            Text(
                                CurrencyFormatter.format(snapshot.totalIncome),
                                color = SpendRunColors.IncomeEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Pengeluaran")
                            Text(
                                CurrencyFormatter.format(snapshot.totalExpense),
                                color = SpendRunColors.ExpenseCoral,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider()
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Selisih", fontWeight = FontWeight.SemiBold)
                            Text(
                                CurrencyFormatter.format(snapshot.difference),
                                fontWeight = FontWeight.Bold,
                                color = if (snapshot.difference < 0) SpendRunColors.ExpenseCoral else SpendRunColors.IncomeEmerald
                            )
                        }
                    }
                }
            }

            if (snapshot.totalIncome == 0L && snapshot.totalExpense == 0L) {
                item {
                    Card(
                        shape = SpendRunShapes.StandardCard,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(Modifier.padding(28.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                "Belum ada data keuangan pada periode ini.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                item {
                    Card(
                        shape = SpendRunShapes.StandardCard,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Pemasukan vs Pengeluaran", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(12.dp))
                            IncomeExpenseBarChart(snapshot.totalIncome, snapshot.totalExpense)
                        }
                    }
                }

                if (snapshot.expenseByCategory.isNotEmpty()) {
                    item {
                        Card(
                            shape = SpendRunShapes.StandardCard,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Distribusi Pengeluaran", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(12.dp))
                                ExpenseDonutChart(snapshot.expenseByCategory)
                            }
                        }
                    }

                    itemsIndexed(snapshot.expenseByCategory, key = { _, s -> s.categoryId }) { idx, stat ->
                        Card(
                            shape = SpendRunShapes.StandardCard,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stat.categoryName, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${CurrencyFormatter.format(stat.totalAmount)} (${String.format(Locale("id", "ID"), "%.1f", stat.percentage)}%)",
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (stat.percentage.toFloat() / 100f).coerceIn(0f, 1f) },
                                    color = ChartPalette[idx % ChartPalette.size],
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(SpendRunShapes.Chip)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
