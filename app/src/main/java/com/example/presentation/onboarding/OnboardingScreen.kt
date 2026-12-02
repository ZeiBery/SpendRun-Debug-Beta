package com.example.presentation.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.SpendRunShapes

@Composable
fun OnboardingScreen(
    onInitialize: (Long) -> Unit
) {
    var balanceText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_spendrun_hero),
                    contentDescription = "Ilustrasi keuangan SpendRun",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(SpendRunShapes.LargeCard)
                )
                Spacer(Modifier.height(24.dp))
                Text("SpendRun", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(6.dp))
                Text(
                    "\"Latih Finansialmu, Kejar Kebebasanmu.\"",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "SpendRun: Pace Your Money, Run Your Budget. Aplikasi pencatatan keuangan pribadi offline-first yang cepat dan aman.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(28.dp))
                Text("Saldo Awal (Opsional)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { input ->
                        balanceText = input.filter { it.isDigit() }
                        errorMsg = null
                    },
                    label = { Text("Nominal Saldo Awal (Rp)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = SpendRunShapes.Input,
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("opening_balance_input")
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        val parsed = if (balanceText.isBlank()) 0L else balanceText.toLongOrNull()
                        if (parsed == null || parsed < 0L) {
                            errorMsg = "Masukkan nominal saldo awal yang valid (>= 0)."
                        } else {
                            onInitialize(parsed)
                        }
                    },
                    shape = SpendRunShapes.Button,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_start_button")
                ) {
                    Text("Simpan & Mulai", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                TextButton(
                    onClick = { onInitialize(0L) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("onboarding_skip_button")
                ) {
                    Text("Lewati (Mulai dengan Rp0)")
                }
            }
        }
    }
}
