package com.example.presentation.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.di.AppContainer
import com.example.domain.model.Category
import com.example.domain.model.SpendDate
import com.example.domain.model.TransactionType
import com.example.presentation.components.CalculatorBottomSheet
import com.example.presentation.components.IndonesianThousandVisualTransformation
import com.example.presentation.components.SpendRunCard
import com.example.presentation.components.spendRunTextFieldColors
import com.example.presentation.util.DateFormatter
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormScreen(
    container: AppContainer,
    editTransactionId: String?,
    duplicateFromId: String?,
    onNavigateBack: () -> Unit,
    onManageCategories: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amountDigits by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(SpendDate.today()) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var description by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showCalculator by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val thousandTransformation = remember { IndonesianThousandVisualTransformation() }

    val sourceId = editTransactionId ?: duplicateFromId
    LaunchedEffect(sourceId) {
        if (sourceId != null) {
            container.transactionRepository.getById(sourceId)?.let { loaded ->
                type = loaded.transaction.type
                amountDigits = loaded.transaction.amount.toString()
                selectedDate = loaded.transaction.transactionDate
                selectedCategoryId = loaded.transaction.categoryId
                description = loaded.transaction.description.orEmpty()
            }
        }
    }

    val categories by container.categoryUseCases.observe(type).collectAsStateWithLifecycle(initialValue = emptyList())
    LaunchedEffect(type, categories) {
        if (categories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = categories.firstOrNull()?.id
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
                title = {
                    Text(
                        when {
                            editTransactionId != null -> "Edit Transaksi"
                            duplicateFromId != null -> "Duplikasi Transaksi"
                            else -> "Tambah Transaksi"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("form_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SpendRunCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. Transaction Type
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = type == TransactionType.EXPENSE,
                                onClick = { type = TransactionType.EXPENSE },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SpendRunColors.SportYellow,
                                    selectedLabelColor = SpendRunColors.Charcoal
                                ),
                                label = { Text("Pengeluaran") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.ArrowUpward,
                                        contentDescription = null,
                                        tint = SpendRunColors.ExpenseCoral
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("form_type_expense")
                            )
                            FilterChip(
                                selected = type == TransactionType.INCOME,
                                onClick = { type = TransactionType.INCOME },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SpendRunColors.SportYellow,
                                    selectedLabelColor = SpendRunColors.Charcoal
                                ),
                                label = { Text("Pemasukan") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.ArrowDownward,
                                        contentDescription = null,
                                        tint = SpendRunColors.IncomeEmerald
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("form_type_income")
                            )
                        }

                        // 2. Amount with Real-Time Thousand Separator (Section 7.2)
                        OutlinedTextField(
                            value = amountDigits,
                            onValueChange = { input ->
                                amountDigits = input.filter { it.isDigit() }.take(15)
                                errorMsg = null
                            },
                            label = { Text("Nominal (Rp) *") },
                            placeholder = { Text("0") },
                            prefix = { Text("Rp ") },
                            visualTransformation = thousandTransformation,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = spendRunTextFieldColors(),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showCalculator = true },
                                    modifier = Modifier.testTag("form_calculator_button")
                                ) {
                                    Icon(Icons.Rounded.Calculate, contentDescription = "Buka kalkulator")
                                }
                            },
                            shape = SpendRunShapes.Input,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("form_amount_input")
                        )

                        // 3. Date
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = SpendRunShapes.Input,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("form_date_button")
                        ) {
                            Icon(Icons.Rounded.CalendarToday, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Tanggal: ${DateFormatter.formatFull(selectedDate)}")
                        }

                        // 4. Category
                        ExposedDropdownMenuBox(
                            expanded = categoryMenuExpanded,
                            onExpandedChange = { categoryMenuExpanded = !categoryMenuExpanded }
                        ) {
                            val activeCat: Category? = categories.firstOrNull { it.id == selectedCategoryId }
                            OutlinedTextField(
                                value = activeCat?.name ?: "Pilih Kategori",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kategori *") },
                                colors = spendRunTextFieldColors(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded) },
                                shape = SpendRunShapes.Input,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("form_category_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false }
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.name) },
                                        onClick = {
                                            selectedCategoryId = cat.id
                                            categoryMenuExpanded = false
                                        }
                                    )
                                }
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("+ Kelola Kategori") },
                                    onClick = {
                                        categoryMenuExpanded = false
                                        onManageCategories()
                                    }
                                )
                            }
                        }

                        // 5. Description
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Keterangan (Opsional)") },
                            colors = spendRunTextFieldColors(),
                            shape = SpendRunShapes.Input,
                            modifier = Modifier.fillMaxWidth().testTag("form_description_input")
                        )
                    }
                }

                errorMsg?.let {
                    Text(it, color = SpendRunColors.ExpenseCoral, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(Modifier.weight(1f))

                // 6. Save Button
                Button(
                    onClick = {
                        if (isSaving) return@Button
                        val amount = amountDigits.toLongOrNull() ?: 0L
                        val catId = selectedCategoryId
                        if (amount <= 0L) {
                            errorMsg = "Nominal harus lebih besar dari Rp0."
                            return@Button
                        }
                        if (catId == null) {
                            errorMsg = "Pilih kategori terlebih dahulu."
                            return@Button
                        }
                        isSaving = true
                        scope.launch {
                            val result = container.saveTransactionUseCase(
                                existingId = editTransactionId,
                                type = type,
                                categoryId = catId,
                                amount = amount,
                                description = description,
                                date = selectedDate
                            )
                            isSaving = false
                            result.onSuccess { onNavigateBack() }
                                .onFailure { errorMsg = it.message ?: "Gagal menyimpan transaksi." }
                        }
                    },
                    enabled = !isSaving,
                    shape = SpendRunShapes.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SpendRunColors.SportYellow,
                        contentColor = SpendRunColors.Charcoal
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("form_save_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = SpendRunColors.Charcoal
                        )
                    } else {
                        Text("Simpan Transaksi", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCalculator) {
        CalculatorBottomSheet(
            initialValue = amountDigits,
            onDismiss = { showCalculator = false },
            onApply = { amountDigits = it.toString(); errorMsg = null }
        )
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate.toEpochMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        selectedDate = SpendDate.fromEpochMillis(millis)
                    }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
