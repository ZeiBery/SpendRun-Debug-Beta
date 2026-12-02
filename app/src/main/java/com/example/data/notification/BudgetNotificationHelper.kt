package com.example.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.model.BudgetStatus
import com.example.domain.model.BudgetType
import com.example.domain.usecase.BudgetNotifier
import com.example.presentation.util.CurrencyFormatter
import kotlin.math.roundToInt

class BudgetNotificationHelper(private val context: Context) : BudgetNotifier {
    private companion object {
        const val CHANNEL_ID = "spendrun_budget_alerts"
    }

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Peringatan Anggaran SpendRun",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Memberitahu saat anggaran mingguan atau bulanan mendekati atau melewati batas."
            }
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    override fun notifyStatusChanged(
        type: BudgetType,
        status: BudgetStatus,
        percentage: Double,
        spent: Long,
        limit: Long
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val label = if (type == BudgetType.WEEKLY) "Mingguan" else "Bulanan"
        val title = when (status) {
            BudgetStatus.WARNING -> "Anggaran $label Mendekati Batas"
            BudgetStatus.REACHED -> "Anggaran $label Mencapai 100%"
            BudgetStatus.EXCEEDED -> "Anggaran $label Melewati Batas!"
            BudgetStatus.NORMAL -> return
        }
        val body = "Terpakai ${percentage.roundToInt()}% (${CurrencyFormatter.format(spent)} dari ${CurrencyFormatter.format(limit)})"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(type.ordinal + 100, notification)
    }
}
