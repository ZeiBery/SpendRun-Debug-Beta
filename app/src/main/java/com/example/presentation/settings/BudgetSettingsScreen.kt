package com.example.presentation.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.di.AppContainer
import com.example.domain.model.BudgetType
import com.example.domain.model.SpendDate
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetSettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by container.settingsRepository.observeSettings().collectAsStateWithLifecycle(initialValue = null)
    val budgets by container.budgetRepository.observeBudgets().collectAsStateWithLifecycle(initialValue = emptyList())

    val weekly = budgets.firstOrNull { it.budgetType == BudgetType.WEEKLY }
    val monthly = budgets.firstOrNull { it.budgetType == BudgetType.MONTHLY }

    var weeklyEnabled by remember(weekly) { mutableStateOf(weekly?.isEnabled ?: false) }
    var weeklyAmount by remember(weekly) { mutableStateOf((weekly?.budgetAmount ?: 0L).takeIf { it > 0 }?.toString() ?: "") }
    var weeklyThreshold by remember(weekly) { mutableStateOf(weekly?.warningThreshold ?: 80) }

    var monthlyEnabled by remember(monthly) { mutableStateOf(monthly?.isEnabled ?: false) }
    var monthlyAmount by remember(monthly) { mutableStateOf((monthly?.budgetAmount ?: 0L).takeIf { it > 0 }?.toString() ?: "") }
    var monthlyThreshold by remember(monthly) { mutableStateOf(monthly?.warningThreshold ?: 80) }

    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var notificationDeniedInfo by remember { mutableStateOf(false) }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationDeniedInfo = !granted
    }

    fun requestNotificationIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Budget Management") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("budget_back_button")) {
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Aktifkan Fitur Anggaran", style = MaterialTheme.typography.titleMedium)
                    Switch(
                        checked = settings?.budgetEnabled == true,
                        onCheckedChange = { enabled ->
                            if (enabled) requestNotificationIfNeeded()
                            scope.launch { container.settingsRepository.setBudgetFeatureEnabled(enabled) }
                        },
                        modifier = Modifier.testTag("budget_master_switch")
                    )
                }

                if (notificationDeniedInfo) {
                    Text(
                        "Izin notifikasi ditolak; peringatan anggaran tetap tampil di Dashboard.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpendRunColors.WarningOrange
                    )
                }

                Card(
                    shape = SpendRunShapes.StandardCard,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Anggaran Mingguan (Sen–Min)", fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = weeklyEnabled,
                                onCheckedChange = { weeklyEnabled = it },
                                modifier = Modifier.testTag("budget_weekly_switch")
                            )
                        }
                        OutlinedTextField(
                            value = weeklyAmount,
                            onValueChange = { weeklyAmount = it.filter(Char::isDigit) },
                            label = { Text("Batas Mingguan (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = SpendRunShapes.Input,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("budget_weekly_input")
                        )
                        Text("Ambang Peringatan: $weeklyThreshold%")
                        Slider(
                            value = weeklyThreshold.toFloat(),
                            onValueChange = { weeklyThreshold = it.roundToInt() },
                            valueRange = 25f..99f
                        )
                    }
                }

                Card(
                    shape = SpendRunShapes.StandardCard,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Anggaran Bulanan (Tgl 1–Akhir)", fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = monthlyEnabled,
                                onCheckedChange = { monthlyEnabled = it },
                                modifier = Modifier.testTag("budget_monthly_switch")
                            )
                        }
                        OutlinedTextField(
                            value = monthlyAmount,
                            onValueChange = { monthlyAmount = it.filter(Char::isDigit) },
                            label = { Text("Batas Bulanan (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = SpendRunShapes.Input,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("budget_monthly_input")
                        )
                        Text("Ambang Peringatan: $monthlyThreshold%")
                        Slider(
                            value = monthlyThreshold.toFloat(),
                            onValueChange = { monthlyThreshold = it.roundToInt() },
                            valueRange = 25f..99f
                        )
                    }
                }

                message?.let {
                    Text(it, color = if (isError) SpendRunColors.ExpenseCoral else SpendRunColors.IncomeEmerald)
                }

                Button(
                    onClick = {
                        if (weeklyEnabled || monthlyEnabled) requestNotificationIfNeeded()
                        scope.launch {
                            runCatching {
                                container.budgetRepository.saveBudget(
                                    BudgetType.WEEKLY, weeklyAmount.toLongOrNull() ?: 0L, weeklyThreshold, weeklyEnabled
                                )
                                container.budgetRepository.saveBudget(
                                    BudgetType.MONTHLY, monthlyAmount.toLongOrNull() ?: 0L, monthlyThreshold, monthlyEnabled
                                )
                                container.evaluateBudgetUseCase.evaluateForDates(listOf(SpendDate.today()))
                            }.onSuccess {
                                isError = false
                                message = "Pengaturan anggaran tersimpan."
                            }.onFailure {
                                isError = true
                                message = it.message ?: "Gagal menyimpan anggaran."
                            }
                        }
                    },
                    shape = SpendRunShapes.Button,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("budget_save_button")
                ) {
                    Text("Simpan Pengaturan Anggaran", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
