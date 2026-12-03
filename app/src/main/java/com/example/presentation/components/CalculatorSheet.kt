package com.example.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presentation.util.CurrencyFormatter
import com.example.ui.theme.SpendRunColors
import com.example.ui.theme.SpendRunShapes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorBottomSheet(
    initialValue: String,
    onDismiss: () -> Unit,
    onApply: (Long) -> Unit
) {
    var expression by remember { mutableStateOf(initialValue.filter { it.isDigit() }) }

    fun evaluate(expr: String): Long {
        if (expr.isBlank()) return 0L
        return try {
            val tokens = Regex("(\\d+|[+\\-*/])").findAll(expr).map { it.value }.toList()
            if (tokens.isEmpty()) return 0L
            val stack = mutableListOf<String>()
            var i = 0
            while (i < tokens.size) {
                val tok = tokens[i]
                if ((tok == "*" || tok == "/") && stack.isNotEmpty() && i + 1 < tokens.size) {
                    val left = stack.removeAt(stack.lastIndex).toDouble()
                    val right = tokens[i + 1].toDouble()
                    val res = if (tok == "*") left * right else if (right != 0.0) left / right else 0.0
                    stack.add(res.toLong().toString())
                    i += 2
                } else {
                    stack.add(tok)
                    i++
                }
            }
            var total = stack.firstOrNull()?.toLongOrNull() ?: 0L
            var j = 1
            while (j + 1 < stack.size) {
                val op = stack[j]
                val rhs = stack[j + 1].toLongOrNull() ?: 0L
                total = if (op == "+") total + rhs else total - rhs
                j += 2
            }
            total.coerceAtLeast(0L)
        } catch (_: Exception) {
            0L
        }
    }

    val preview = evaluate(expression)
    val rows = listOf(
        listOf("7", "8", "9", "/"),
        listOf("4", "5", "6", "*"),
        listOf("1", "2", "3", "-"),
        listOf("C", "0", "⌫", "+")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                "Kalkulator Nominal",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = SpendRunShapes.Input,
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        expression.ifEmpty { "0" },
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "= ${CurrencyFormatter.format(preview)}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val isOperator = key in setOf("/", "*", "-", "+", "C", "⌫")
                        OutlinedButton(
                            onClick = {
                                when (key) {
                                    "C" -> expression = ""
                                    "⌫" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                    "+", "-", "*", "/" -> {
                                        if (expression.isNotEmpty() && expression.last().isDigit()) {
                                            expression += key
                                        }
                                    }
                                    else -> expression += key
                                }
                            },
                            shape = SpendRunShapes.Button,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isOperator) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                                contentColor = if (key == "C") SpendRunColors.ExpenseCoral else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .padding(vertical = 3.dp)
                                .testTag("calc_key_$key")
                        ) {
                            Text(key, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onApply(preview); onDismiss() },
                enabled = preview > 0,
                shape = SpendRunShapes.Button,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SpendRunColors.SportYellow,
                    contentColor = SpendRunColors.Charcoal
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("calc_apply_button")
            ) {
                Text(
                    "Gunakan Nominal (${CurrencyFormatter.format(preview)})",
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
