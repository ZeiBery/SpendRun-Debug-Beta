package com.example.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.model.CategoryStat
import com.example.ui.theme.SpendRunColors

val ChartPalette = listOf(
    Color(0xFFFFD43B),
    Color(0xFFE65353),
    Color(0xFF4385E8),
    Color(0xFF16A36A),
    Color(0xFFF29936),
    Color(0xFF8B5CF6),
    Color(0xFF06B6D4),
    Color(0xFFEC4899)
)

@Composable
fun ExpenseDonutChart(stats: List<CategoryStat>, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(190.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val total = stats.sumOf { it.totalAmount }.toFloat()
            if (total <= 0f) return@Canvas
            var startAngle = -90f
            stats.forEachIndexed { idx, stat ->
                val sweep = (stat.totalAmount / total) * 360f
                drawArc(
                    color = ChartPalette[idx % ChartPalette.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = 36f, cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }
        }
        Text(
            "Pengeluaran",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun IncomeExpenseBarChart(income: Long, expense: Long, modifier: Modifier = Modifier) {
    val maxVal = maxOf(income, expense, 1L).toFloat()
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Row(
        modifier = modifier.fillMaxWidth().height(150.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(modifier = Modifier.width(64.dp).height(110.dp)) {
                drawRoundRect(
                    color = trackColor,
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                val h = (income / maxVal) * size.height
                drawRoundRect(
                    color = SpendRunColors.IncomeEmerald,
                    topLeft = Offset(0f, size.height - h),
                    size = Size(size.width, h),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Pemasukan",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(modifier = Modifier.width(64.dp).height(110.dp)) {
                drawRoundRect(
                    color = trackColor,
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                val h = (expense / maxVal) * size.height
                drawRoundRect(
                    color = SpendRunColors.ExpenseCoral,
                    topLeft = Offset(0f, size.height - h),
                    size = Size(size.width, h),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Pengeluaran",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
