package com.example.presentation.transactions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.presentation.viewmodel.SpendRunViewModelFactory
import com.example.presentation.viewmodel.TransactionsViewModel
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes

@Composable
fun TransactionsScreen(
    container: AppContainer,
    onAddTransaction: () -> Unit,
    onEditTransaction: (String) -> Unit,
    onDuplicateTransaction: (String) -> Unit
) {
    val vm: TransactionsViewModel = viewModel(factory = SpendRunViewModelFactory(container))
    val query by vm.query.collectAsStateWithLifecycle()
    val typeFilter by vm.typeFilter.collectAsStateWithLifecycle()
    val categoryFilter by vm.categoryFilter.collectAsStateWithLifecycle()
    val sortOrder by vm.sortOrder.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val groups by vm.groupedTransactions.collectAsStateWithLifecycle()

    var showCategoryDialog by remember { mutableStateOf(false) }
    var deleteCandidateId by remember { mutableStateOf<String?>(null) }
    val collapsedDates = remember { mutableStateMapOf<SpendDate, Boolean>() }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("transactions_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Transaksi")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(16.dp))
                Text("Transactions", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = vm::setQuery,
                    placeholder = { Text("Cari keterangan, kategori, atau nominal...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Cari") },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { vm.setQuery("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    shape = SpendRunShapes.Input,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("transactions_search_input")
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = typeFilter == null && categoryFilter == null,
                        onClick = vm::clearFilters,
                        label = { Text("Semua") },
                        shape = SpendRunShapes.Chip,
                        modifier = Modifier.testTag("filter_all")
                    )
                    FilterChip(
                        selected = typeFilter == TransactionType.INCOME,
                        onClick = { vm.toggleTypeFilter(TransactionType.INCOME) },
                        label = { Text("Masuk") },
                        shape = SpendRunShapes.Chip,
                        modifier = Modifier.testTag("filter_income")
                    )
                    FilterChip(
                        selected = typeFilter == TransactionType.EXPENSE,
                        onClick = { vm.toggleTypeFilter(TransactionType.EXPENSE) },
                        label = { Text("Keluar") },
                        shape = SpendRunShapes.Chip,
                        modifier = Modifier.testTag("filter_expense")
                    )
                    FilterChip(
                        selected = categoryFilter != null,
                        onClick = { showCategoryDialog = true },
                        label = { Text(categoryFilter?.name ?: "Kategori") },
                        shape = SpendRunShapes.Chip,
                        modifier = Modifier.testTag("filter_category")
                    )
                    IconButton(
                        onClick = vm::toggleSortOrder,
                        modifier = Modifier.testTag("sort_toggle_button")
                    ) {
                        Icon(
                            Icons.Rounded.SwapVert,
                            contentDescription = "Urutkan: ${sortOrder.name}"
                        )
                    }
                }

                if (groups.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Belum ada transaksi yang sesuai.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onAddTransaction,
                                shape = SpendRunShapes.Button,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("transactions_empty_add_button")
                            ) {
                                Text("Tambah Transaksi Pertama")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp)
                    ) {
                        items(groups, key = { it.date.toString() }) { group ->
                            val isExpanded = collapsedDates[group.date] != true
                            Card(
                                shape = SpendRunShapes.StandardCard,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                "${DateFormatter.formatFull(group.date)} • ${DateFormatter.formatDay(group.date)}",
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                Text(
                                                    "Masuk: ${CurrencyFormatter.format(group.totalIncome)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SpendRunColors.IncomeEmerald
                                                )
                                                Text(
                                                    "Keluar: ${CurrencyFormatter.format(group.totalExpense)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SpendRunColors.ExpenseCoral
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { collapsedDates[group.date] = isExpanded },
                                            modifier = Modifier.testTag("toggle_group_${group.date}")
                                        ) {
                                            Icon(
                                                if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                contentDescription = if (isExpanded) "Tutup grup" else "Buka grup"
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = isExpanded) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            HorizontalDivider(Modifier.padding(vertical = 8.dp))
                                            group.items.forEach { item ->
                                                val tx = item.transaction
                                                val isIncome = tx.type == TransactionType.INCOME
                                                var menuExpanded by remember { mutableStateOf(false) }

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                                        contentDescription = if (isIncome) "Pemasukan" else "Pengeluaran",
                                                        tint = if (isIncome) SpendRunColors.IncomeEmerald else SpendRunColors.ExpenseCoral
                                                    )
                                                    Spacer(Modifier.width(10.dp))
                                                    Column(Modifier.weight(1f)) {
                                                        Text(item.categoryName, fontWeight = FontWeight.Medium)
                                                        Text(
                                                            tx.description ?: item.categoryName,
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
                                                    Box {
                                                        IconButton(
                                                            onClick = { menuExpanded = true },
                                                            modifier = Modifier.testTag("tx_menu_${tx.id}")
                                                        ) {
                                                            Icon(Icons.Rounded.MoreVert, contentDescription = "Aksi transaksi")
                                                        }
                                                        DropdownMenu(
                                                            expanded = menuExpanded,
                                                            onDismissRequest = { menuExpanded = false }
                                                        ) {
                                                            DropdownMenuItem(
                                                                text = { Text("Edit") },
                                                                onClick = { menuExpanded = false; onEditTransaction(tx.id) }
                                                            )
                                                            DropdownMenuItem(
                                                                text = { Text("Duplikasi") },
                                                                onClick = { menuExpanded = false; onDuplicateTransaction(tx.id) }
                                                            )
                                                            DropdownMenuItem(
                                                                text = { Text("Hapus", color = SpendRunColors.ExpenseCoral) },
                                                                onClick = { menuExpanded = false; deleteCandidateId = tx.id }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Pilih Filter Kategori") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    item {
                        TextButton(
                            onClick = { vm.setCategoryFilter(null); showCategoryDialog = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Semua Kategori")
                        }
                    }
                    items(categories, key = { it.id }) { cat ->
                        TextButton(
                            onClick = { vm.setCategoryFilter(cat); showCategoryDialog = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${cat.name} (${cat.type.name})")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Tutup") }
            }
        )
    }

    deleteCandidateId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteCandidateId = null },
            title = { Text("Hapus Transaksi") },
            text = { Text("Apakah Anda yakin ingin menghapus transaksi ini?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteTransaction(id)
                    deleteCandidateId = null
                }) { Text("Hapus", color = SpendRunColors.ExpenseCoral) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidateId = null }) { Text("Batal") }
            }
        )
    }
}
