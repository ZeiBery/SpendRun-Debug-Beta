package com.example.domain.usecase

import android.net.Uri
import com.example.domain.model.BackupMetadata
import com.example.domain.model.ExportConfig
import com.example.domain.repository.BackupRepository
import java.io.File

interface ReportExporter {
    suspend fun exportToCache(config: ExportConfig): Result<File>
    suspend fun copyToUri(sourceFile: File, targetUri: Uri): Result<Unit>
}

class ExportReportUseCase(private val exporter: ReportExporter) {
    suspend fun validateAndGenerate(config: ExportConfig): Result<File> {
        if (config.fileName.isBlank() || config.fileName.contains(Regex("[\\\\/:*?\"<>|]"))) {
            return Result.failure(IllegalArgumentException("Nama file tidak valid."))
        }
        if (config.startMonth.isAfter(config.endMonth)) {
            return Result.failure(IllegalArgumentException("Periode awal tidak boleh lebih besar dari periode akhir."))
        }
        return exporter.exportToCache(config)
    }

    suspend fun saveToUri(file: File, uri: Uri): Result<Unit> = exporter.copyToUri(file, uri)
}

class BackupRestoreUseCases(private val repo: BackupRepository) {
    fun observeHistory() = repo.observeMetadata()

    suspend fun backup(uri: Uri, passphrase: String): Result<BackupMetadata> {
        if (passphrase.length < 6) {
            return Result.failure(IllegalArgumentException("Kata sandi backup minimal 6 karakter."))
        }
        return repo.createEncryptedBackup(uri, passphrase)
    }

    suspend fun restore(uri: Uri, passphrase: String): Result<Unit> {
        if (passphrase.isBlank()) {
            return Result.failure(IllegalArgumentException("Masukkan kata sandi backup."))
        }
        return repo.restoreEncryptedBackup(uri, passphrase)
    }
}
