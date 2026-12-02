package com.example.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.di.AppContainer
import com.example.domain.model.ThemeMode
import com.example.presentation.util.CurrencyFormatter
import com.example.ui.theme.SpendRunShapes
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    container: AppContainer,
    onOpenCategories: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenBackupRestore: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val settings by container.settingsRepository.observeSettings().collectAsStateWithLifecycle(initialValue = null)
    var showOpeningDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {
            item { Text("Settings", style = MaterialTheme.typography.headlineMedium) }

            item {
                Card(
                    shape = SpendRunShapes.StandardCard,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Palette, contentDescription = null)
                            Text("Tema Aplikasi", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                ThemeMode.LIGHT to "Light",
                                ThemeMode.DARK to "Dark",
                                ThemeMode.SYSTEM to "System"
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = settings?.themeMode == mode,
                                    onClick = { scope.launch { container.settingsRepository.updateTheme(mode) } },
                                    label = { Text(label) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_chip_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            item {
                SettingsRowCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "Saldo Awal (Opening Balance)",
                    subtitle = CurrencyFormatter.format(settings?.openingBalance ?: 0L),
                    testTag = "settings_opening_balance",
                    onClick = { showOpeningDialog = true }
                )
            }

            item {
                SettingsRowCard(
                    icon = Icons.Rounded.Category,
                    title = "Category Management",
                    subtitle = "Kelola kategori pemasukan dan pengeluaran",
                    testTag = "settings_categories",
                    onClick = onOpenCategories
                )
            }

            item {
                SettingsRowCard(
                    icon = Icons.Rounded.TrackChanges,
                    title = "Budget Management (Opsional)",
                    subtitle = if (settings?.budgetEnabled == true) "Aktif" else "Nonaktif",
                    testTag = "settings_budgets",
                    onClick = onOpenBudgets
                )
            }

            item {
                SettingsRowCard(
                    icon = Icons.Rounded.FileDownload,
                    title = "Ekspor Laporan",
                    subtitle = "PDF, CSV, XLSX, JSON",
                    testTag = "settings_export",
                    onClick = onOpenExport
                )
            }

            item {
                SettingsRowCard(
                    icon = Icons.Rounded.Security,
                    title = "Backup & Restore",
                    subtitle = "Cadangkan & pulihkan data terenkripsi lokal",
                    testTag = "settings_backup_restore",
                    onClick = onOpenBackupRestore
                )
            }
        }
    }

    if (showOpeningDialog) {
        var input by remember { mutableStateOf((settings?.openingBalance ?: 0L).toString()) }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showOpeningDialog = false },
            title = { Text("Ubah Saldo Awal") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { ch -> ch.isDigit() }; err = null },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Nominal (Rp)") },
                    isError = err != null,
                    supportingText = err?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.testTag("dialog_opening_balance_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val value = input.toLongOrNull()
                        if (value == null || value < 0L) {
                            err = "Saldo awal minimal Rp0."
                        } else {
                            scope.launch {
                                container.settingsRepository.updateOpeningBalance(value)
                                showOpeningDialog = false
                            }
                        }
                    },
                    modifier = Modifier.testTag("dialog_opening_balance_save")
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showOpeningDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun SettingsRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = SpendRunShapes.StandardCard,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}
