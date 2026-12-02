package com.example.presentation.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.di.AppContainer
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreScreen(container: AppContainer, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val history by container.backupRestoreUseCases.observeHistory().collectAsStateWithLifecycle(initialValue = emptyList())
    var passphrase by remember { mutableStateOf("") }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                container.backupRestoreUseCases.backup(uri, passphrase)
                    .onSuccess { isError = false; statusMsg = "Backup terenkripsi berhasil dibuat (${it.fileName})." }
                    .onFailure { isError = true; statusMsg = it.message ?: "Backup gagal." }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingRestoreUri = uri
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Backup & Restore") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("backup_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = passphrase,
                    onValueChange = { passphrase = it },
                    label = { Text("Kata Sandi Enkripsi Backup (min 6 karakter)") },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = SpendRunShapes.Input,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("backup_passphrase_input")
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { backupLauncher.launch("spendrun_backup.bak") },
                        enabled = passphrase.length >= 6,
                        shape = SpendRunShapes.Button,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("backup_create_button")
                    ) { Text("Buat Backup", fontWeight = FontWeight.SemiBold) }
                    OutlinedButton(
                        onClick = { restoreLauncher.launch(arrayOf("*/*")) },
                        enabled = passphrase.isNotBlank(),
                        shape = SpendRunShapes.Button,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("backup_restore_button")
                    ) { Text("Restore Backup") }
                }

                statusMsg?.let {
                    Text(it, color = if (isError) SpendRunColors.ExpenseCoral else SpendRunColors.IncomeEmerald)
                }

                Text("Riwayat Backup Lokal", style = MaterialTheme.typography.titleMedium)
                if (history.isEmpty()) {
                    Text(
                        "Belum ada riwayat backup tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(history, key = { it.id }) { item ->
                            Card(
                                shape = SpendRunShapes.StandardCard,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(item.fileName, fontWeight = FontWeight.Medium)
                                    Text(
                                        "Versi ${item.backupVersion} • ${item.fileSize} bytes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingRestoreUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text("Konfirmasi Restore") },
            text = { Text("Seluruh data saat ini akan digantikan dengan data dari file backup. Lanjutkan?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = uri
                        pendingRestoreUri = null
                        scope.launch {
                            container.backupRestoreUseCases.restore(target, passphrase)
                                .onSuccess { isError = false; statusMsg = "Restore data berhasil!" }
                                .onFailure { isError = true; statusMsg = it.message ?: "Restore gagal." }
                        }
                    },
                    modifier = Modifier.testTag("backup_confirm_restore")
                ) { Text("Pulihkan") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null }) { Text("Batal") }
            }
        )
    }
}
