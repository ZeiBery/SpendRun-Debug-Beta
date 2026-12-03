package com.example.presentation.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.di.AppContainer
import com.example.domain.model.*
import com.example.presentation.components.SpendRunCard
import com.example.presentation.components.spendRunTextFieldColors
import com.example.presentation.util.DateFormatter
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(container: AppContainer, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fileName by remember { mutableStateOf("Laporan_SpendRun") }
    var startYm by remember { mutableStateOf(SpendYearMonth.now()) }
    var endYm by remember { mutableStateOf(SpendYearMonth.now()) }
    var txFilter by remember { mutableStateOf(ExportTransactionFilter.INCOME_AND_EXPENSE) }
    var format by remember { mutableStateOf(ExportFormat.PDF) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    var generatedFile by remember { mutableStateOf<File?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }
    var exportJob by remember { mutableStateOf<Job?>(null) }

    val allCategories by container.categoryUseCases.observe().collectAsStateWithLifecycle(initialValue = emptyList())
    val filteredCategories = remember(allCategories, txFilter) {
        when (txFilter) {
            ExportTransactionFilter.EXPENSE_ONLY -> allCategories.filter { it.type == TransactionType.EXPENSE }
            ExportTransactionFilter.INCOME_ONLY -> allCategories.filter { it.type == TransactionType.INCOME }
            ExportTransactionFilter.INCOME_AND_EXPENSE -> allCategories
        }
    }

    val saveSafLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(format.mimeType)
    ) { uri ->
        val f = generatedFile ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            scope.launch {
                container.exportReportUseCase.saveToUri(f, uri)
                    .onSuccess { isError = false; statusMsg = "File berhasil disimpan." }
                    .onFailure { isError = true; statusMsg = it.message ?: "Gagal menyimpan file." }
            }
        }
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
                title = { Text("Ekspor Laporan") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("export_back_button")) {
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SpendRunCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = fileName,
                            onValueChange = { fileName = it },
                            label = { Text("Nama File") },
                            colors = spendRunTextFieldColors(),
                            shape = SpendRunShapes.Input,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("export_filename_input")
                        )

                        MonthStepperRow(
                            label = "Bulan Awal",
                            ym = startYm,
                            onStep = { startYm = startYm.plusMonths(it) }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        MonthStepperRow(
                            label = "Bulan Akhir",
                            ym = endYm,
                            onStep = { endYm = endYm.plusMonths(it) }
                        )

                        val chipColors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SpendRunColors.SportYellow,
                            selectedLabelColor = SpendRunColors.Charcoal
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ExportFormat.entries.forEach { fmt ->
                                FilterChip(
                                    selected = format == fmt,
                                    onClick = { format = fmt; generatedFile = null },
                                    colors = chipColors,
                                    shape = SpendRunShapes.Chip,
                                    label = { Text(fmt.name) },
                                    modifier = Modifier.weight(1f).testTag("export_format_${fmt.name.lowercase()}")
                                )
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                ExportTransactionFilter.EXPENSE_ONLY to "Expense",
                                ExportTransactionFilter.INCOME_ONLY to "Income",
                                ExportTransactionFilter.INCOME_AND_EXPENSE to "Semua"
                            ).forEach { (flt, lbl) ->
                                FilterChip(
                                    selected = txFilter == flt,
                                    onClick = { txFilter = flt; selectedCategory = null },
                                    colors = chipColors,
                                    shape = SpendRunShapes.Chip,
                                    label = { Text(lbl) },
                                    modifier = Modifier.weight(1f).testTag("export_filter_${flt.name.lowercase()}")
                                )
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = categoryMenuExpanded,
                            onExpandedChange = { categoryMenuExpanded = !categoryMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedCategory?.name ?: "Semua Kategori",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Filter Kategori (Opsional)") },
                                colors = spendRunTextFieldColors(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded) },
                                shape = SpendRunShapes.Input,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("export_category_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Semua Kategori") },
                                    onClick = { selectedCategory = null; categoryMenuExpanded = false }
                                )
                                filteredCategories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text("${cat.name} (${cat.type.name})") },
                                        onClick = { selectedCategory = cat; categoryMenuExpanded = false }
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        exportJob?.cancel()
                        exportJob = scope.launch {
                            isGenerating = true
                            statusMsg = "Membuat laporan..."
                            isError = false
                            val cfg = ExportConfig(fileName, startYm, endYm, txFilter, selectedCategory?.id, format)
                            container.exportReportUseCase.validateAndGenerate(cfg)
                                .onSuccess { file ->
                                    generatedFile = file
                                    statusMsg = "Laporan siap disimpan atau dibagikan."
                                    isError = false
                                }
                                .onFailure {
                                    generatedFile = null
                                    isError = true
                                    statusMsg = it.message ?: "Gagal membuat laporan."
                                }
                            isGenerating = false
                        }
                    },
                    enabled = !isGenerating,
                    shape = SpendRunShapes.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpendRunColors.SportYellow,
                        contentColor = SpendRunColors.Charcoal
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("export_generate_button")
                ) {
                    Text("Generate Laporan", fontWeight = FontWeight.Bold)
                }

                if (isGenerating) {
                    OutlinedButton(
                        onClick = {
                            exportJob?.cancel()
                            isGenerating = false
                            statusMsg = "Ekspor dibatalkan."
                        },
                        shape = SpendRunShapes.Button,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Batalkan Proses")
                    }
                }

                generatedFile?.let { file ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { saveSafLauncher.launch("${fileName.trim()}.${format.extension}") },
                            shape = SpendRunShapes.Button,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpendRunColors.SportYellow,
                                contentColor = SpendRunColors.Charcoal
                            ),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_save_saf")
                        ) { Text("Simpan (SAF)", fontWeight = FontWeight.SemiBold) }
                        OutlinedButton(
                            onClick = {
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = format.mimeType
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(share, "Bagikan Laporan"))
                            },
                            shape = SpendRunShapes.Button,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_share")
                        ) { Text("Bagikan") }
                    }
                }

                statusMsg?.let {
                    Text(it, color = if (isError) SpendRunColors.ExpenseCoral else SpendRunColors.IncomeEmerald)
                }
            }
        }
    }
}

@Composable
private fun MonthStepperRow(
    label: String,
    ym: SpendYearMonth,
    onStep: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onStep(-1) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "$label mundur 1 bulan")
            }
            Text(DateFormatter.formatMonthYear(ym), style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = { onStep(1) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "$label maju 1 bulan")
            }
        }
    }
}
