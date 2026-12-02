package com.example.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.di.AppContainer
import com.example.domain.model.*
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagementScreen(container: AppContainer, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var activeType by remember { mutableStateOf(TransactionType.EXPENSE) }
    val categories by container.categoryUseCases.observe(activeType).collectAsStateWithLifecycle(initialValue = emptyList())
    val userCategoriesCount = categories.count { !it.isSystem }
    val minLimit = if (activeType == TransactionType.EXPENSE) CategoryRules.EXPENSE_MIN else CategoryRules.INCOME_MIN
    val maxLimit = if (activeType == TransactionType.EXPENSE) CategoryRules.EXPENSE_MAX else CategoryRules.INCOME_MAX

    var showAddDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Category?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Kelola Kategori") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("category_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (userCategoriesCount < maxLimit) showAddDialog = true
                    else feedback = "Batas maksimum kategori ($maxLimit) telah tercapai."
                },
                containerColor = if (userCategoriesCount < maxLimit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("category_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Kategori")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = activeType == TransactionType.EXPENSE,
                        onClick = { activeType = TransactionType.EXPENSE; feedback = null },
                        label = {
                            Text(
                                if (activeType == TransactionType.EXPENSE) "Expense ($userCategoriesCount/$maxLimit)"
                                else "Expense"
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("category_tab_expense")
                    )
                    FilterChip(
                        selected = activeType == TransactionType.INCOME,
                        onClick = { activeType = TransactionType.INCOME; feedback = null },
                        label = {
                            Text(
                                if (activeType == TransactionType.INCOME) "Income ($userCategoriesCount/$maxLimit)"
                                else "Income"
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("category_tab_income")
                    )
                }
                feedback?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(it, color = SpendRunColors.ExpenseCoral, style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(categories, key = { it.id }) { cat ->
                        Card(
                            shape = SpendRunShapes.StandardCard,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(cat.name)
                                    if (cat.isSystem) {
                                        Text(
                                            "Kategori Sistem",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (!cat.isSystem) {
                                    IconButton(
                                        onClick = { renameTarget = cat },
                                        modifier = Modifier.testTag("category_edit_${cat.id}")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Ubah nama ${cat.name}")
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                container.categoryUseCases.delete(cat.id)
                                                    .onSuccess { feedback = null }
                                                    .onFailure { feedback = it.message }
                                            }
                                        },
                                        enabled = userCategoriesCount > minLimit,
                                        modifier = Modifier.testTag("category_delete_${cat.id}")
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus ${cat.name}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah Kategori") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Kategori") },
                    singleLine = true,
                    modifier = Modifier.testTag("category_add_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            container.categoryUseCases.add(name, activeType)
                                .onSuccess { showAddDialog = false; feedback = null }
                                .onFailure { feedback = it.message }
                        }
                    },
                    modifier = Modifier.testTag("category_add_confirm")
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Batal") } }
        )
    }

    renameTarget?.let { target ->
        var name by remember { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Ubah Nama Kategori") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Baru") },
                    singleLine = true,
                    modifier = Modifier.testTag("category_rename_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            container.categoryUseCases.rename(target.id, name)
                                .onSuccess { renameTarget = null; feedback = null }
                                .onFailure { feedback = it.message }
                        }
                    },
                    modifier = Modifier.testTag("category_rename_confirm")
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Batal") } }
        )
    }
}
