package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.*
import com.example.data.local.entity.*

@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        AppSettingsEntity::class,
        BudgetSettingsEntity::class,
        BudgetEventEntity::class,
        BackupMetadataEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SpendRunDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun settingsDao(): SettingsDao
    abstract fun budgetDao(): BudgetDao
    abstract fun backupMetadataDao(): BackupMetadataDao

    companion object {
        const val DB_NAME = "spendrun.db"

        fun create(context: Context): SpendRunDatabase =
            Room.databaseBuilder(context, SpendRunDatabase::class.java, DB_NAME)
                .build()
    }
}
