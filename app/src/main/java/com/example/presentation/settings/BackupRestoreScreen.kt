package com.example.presentation.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.di.AppContainer
import com.example.presentation.components.*
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreScreen(container: AppContainer, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val history by container.backupRestoreUseCases.observeHistory().collectAsStateWithLifecycle(initialValue = emptyList())
    var passphrase by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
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
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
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
                SpendRunCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Password field with Show/Hide toggle preserving focus (UI/UX v1.3 Sections 11.2 & 12.3)
                        OutlinedTextField(
                            value = passphrase,
                            onValueChange = { passphrase = it },
                            label = { Text("Kata Sandi Enkripsi Backup (min 6 karakter)") },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showPassword = !showPassword },
                                    modifier = Modifier.testTag("backup_password_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (showPassword) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                                    )
                                }
                            },
                            colors = spendRunTextFieldColors(),
                            shape = SpendRunShapes.Input,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("backup_passphrase_input")
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { backupLauncher.launch("spendrun_backup.bak") },
                                enabled = passphrase.length >= 6,
                                shape = SpendRunShapes.Button,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SpendRunColors.SportYellow,
                                    contentColor = SpendRunColors.Charcoal
                                ),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("backup_create_button")
                            ) { Text("Buat Backup", fontWeight = FontWeight.Bold) }
                            OutlinedButton(
                                onClick = { restoreLauncher.launch(arrayOf("*/*")) },
                                enabled = passphrase.isNotBlank(),
                                shape = SpendRunShapes.Button,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("backup_restore_button")
                            ) { Text("Restore Backup") }
                        }
                    }
                }

                statusMsg?.let {
                    Text(it, color = if (isError) SpendRunColors.ExpenseCoral else SpendRunColors.IncomeEmerald)
                }

                Text("Riwayat Backup Lokal", style = MaterialTheme.typography.titleMedium)
                if (history.isEmpty()) {
                    SpendRunCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Belum ada riwayat backup tercatat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(history, key = { it.id }) { item ->
                            SpendRunCard(modifier = Modifier.fillMaxWidth()) {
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
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Konfirmasi Restore", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Text(
                    "Seluruh data saat ini akan digantikan dengan data dari file backup. Lanjutkan?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                SpendRunDialogPrimaryButton(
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
                ) { Text("Pulihkan", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                SpendRunDialogSecondaryButton(
                    onClick = { pendingRestoreUri = null },
                    text = "Batal"
                )
            }
        )
    }
}
