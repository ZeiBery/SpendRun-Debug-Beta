package com.example.data.backup

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.room.withTransaction
import com.example.data.local.SpendRunDatabase
import com.example.data.local.entity.*
import com.example.domain.model.BackupMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.security.SecureRandom
import java.util.UUID
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class EncryptedBackupManager {
    private companion object {
        val MAGIC = byteArrayOf('S'.code.toByte(), 'R'.code.toByte(), 'B'.code.toByte(), 'K'.code.toByte())
        const val BACKUP_FORMAT_VERSION = 1
        const val CURRENT_DB_VERSION = 1
        const val SALT_LEN = 16
        const val IV_LEN = 12
        const val PBKDF2_ITERATIONS = 120_000
    }

    suspend fun createBackup(
        context: Context,
        db: SpendRunDatabase,
        targetUri: Uri,
        passphrase: String
    ): Result<BackupMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val payloadJson = buildBackupJson(db).toString().toByteArray(Charsets.UTF_8)
            val compressed = gzip(payloadJson)

            val rng = SecureRandom()
            val salt = ByteArray(SALT_LEN).also { rng.nextBytes(it) }
            val iv = ByteArray(IV_LEN).also { rng.nextBytes(it) }
            val key = deriveKey(passphrase, salt)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
            cipher.updateAAD(MAGIC)
            val encrypted = cipher.doFinal(compressed)

            val buffer = ByteBuffer.allocate(MAGIC.size + 4 + SALT_LEN + IV_LEN + encrypted.size)
            buffer.put(MAGIC)
            buffer.putInt(BACKUP_FORMAT_VERSION)
            buffer.put(salt)
            buffer.put(iv)
            buffer.put(encrypted)
            val outputBytes = buffer.array()

            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                out.write(outputBytes)
                out.flush()
            } ?: error("Gagal menulis file backup.")

            val fileName = resolveFileName(context, targetUri) ?: "spendrun_backup.bak"
            val meta = BackupMetadataEntity(
                id = UUID.randomUUID().toString(),
                fileName = fileName,
                backupVersion = BACKUP_FORMAT_VERSION,
                createdAt = System.currentTimeMillis(),
                fileSize = outputBytes.size.toLong()
            )
            db.backupMetadataDao().insert(meta)
            BackupMetadata(meta.id, meta.fileName, meta.backupVersion, meta.createdAt, meta.fileSize)
        }
    }

    suspend fun restoreBackup(
        context: Context,
        db: SpendRunDatabase,
        sourceUri: Uri,
        passphrase: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: error("File backup tidak dapat dibaca.")
            require(raw.size > MAGIC.size + 4 + SALT_LEN + IV_LEN + 16) {
                "Format file backup tidak valid atau rusak."
            }
            val buf = ByteBuffer.wrap(raw)
            val magic = ByteArray(4).also { buf.get(it) }
            require(magic.contentEquals(MAGIC)) { "File bukan backup SpendRun yang valid." }

            val formatVersion = buf.int
            require(formatVersion in 1..BACKUP_FORMAT_VERSION) {
                "Versi backup ($formatVersion) tidak didukung."
            }

            val salt = ByteArray(SALT_LEN).also { buf.get(it) }
            val iv = ByteArray(IV_LEN).also { buf.get(it) }
            val encrypted = ByteArray(buf.remaining()).also { buf.get(it) }

            val key = deriveKey(passphrase, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            cipher.updateAAD(MAGIC)

            val compressed = try {
                cipher.doFinal(encrypted)
            } catch (_: Exception) {
                error("Kata sandi salah atau file backup rusak.")
            }

            val jsonStr = gunzip(compressed).toString(Charsets.UTF_8)
            val root = JSONObject(jsonStr)
            val dbVersion = root.getInt("dbVersion")
            require(dbVersion <= CURRENT_DB_VERSION) {
                "Versi database backup ($dbVersion) lebih baru daripada aplikasi ini."
            }

            val settingsObj = root.optJSONObject("appSettings")
                ?: error("Backup tidak memuat konfigurasi aplikasi.")

            val categoriesArr = root.getJSONArray("categories")
            val categories = (0 until categoriesArr.length()).map { i ->
                val o = categoriesArr.getJSONObject(i)
                CategoryEntity(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    type = o.getString("type"),
                    isSystem = o.getInt("isSystem"),
                    createdAt = o.getLong("createdAt"),
                    updatedAt = o.getLong("updatedAt")
                )
            }
            val categoryIds = categories.map { it.id }.toSet()

            val txArr = root.getJSONArray("transactions")
            val transactions = (0 until txArr.length()).map { i ->
                val o = txArr.getJSONObject(i)
                val catId = o.getString("categoryId")
                require(catId in categoryIds) { "Integritas data rusak: referensi kategori hilang." }
                TransactionEntity(
                    id = o.getString("id"),
                    type = o.getString("type"),
                    categoryId = catId,
                    amount = o.getLong("amount"),
                    description = if (o.isNull("description")) null else o.getString("description"),
                    transactionDate = o.getString("transactionDate"),
                    createdAt = o.getLong("createdAt"),
                    updatedAt = o.getLong("updatedAt")
                )
            }

            val budgetSettingsArr = root.getJSONArray("budgetSettings")
            val budgetSettings = (0 until budgetSettingsArr.length()).map { i ->
                val o = budgetSettingsArr.getJSONObject(i)
                BudgetSettingsEntity(
                    id = o.getInt("id"),
                    budgetType = o.getString("budgetType"),
                    budgetAmount = o.getLong("budgetAmount"),
                    warningThreshold = o.getInt("warningThreshold"),
                    isEnabled = o.getInt("isEnabled"),
                    createdAt = o.getLong("createdAt"),
                    updatedAt = o.getLong("updatedAt")
                )
            }

            val budgetEventsArr = root.getJSONArray("budgetEvents")
            val budgetEvents = (0 until budgetEventsArr.length()).map { i ->
                val o = budgetEventsArr.getJSONObject(i)
                BudgetEventEntity(
                    id = o.getString("id"),
                    budgetType = o.getString("budgetType"),
                    periodStart = o.getString("periodStart"),
                    status = o.getString("status"),
                    triggeredAt = o.getLong("triggeredAt")
                )
            }

            val settings = AppSettingsEntity(
                id = 1,
                openingBalance = settingsObj.getLong("openingBalance"),
                openingBalanceUpdatedAt = settingsObj.getLong("openingBalanceUpdatedAt"),
                themeMode = settingsObj.getString("themeMode"),
                budgetEnabled = settingsObj.getInt("budgetEnabled"),
                createdAt = settingsObj.getLong("createdAt"),
                updatedAt = settingsObj.getLong("updatedAt")
            )

            db.withTransaction {
                db.transactionDao().deleteAll()
                db.categoryDao().deleteAll()
                db.budgetDao().deleteAllEvents()
                db.budgetDao().deleteAllSettings()
                db.settingsDao().deleteAll()

                db.settingsDao().upsert(settings)
                db.categoryDao().insertAll(categories)
                db.transactionDao().insertAll(transactions)
                db.budgetDao().insertAllSettings(budgetSettings)
                db.budgetDao().insertAllEvents(budgetEvents)
            }
        }
    }

    private suspend fun buildBackupJson(db: SpendRunDatabase): JSONObject {
        val settings = db.settingsDao().get() ?: error("Aplikasi belum diinisialisasi.")
        val categories = db.categoryDao().getAllRaw()
        val transactions = db.transactionDao().getAllRaw()
        val budgets = db.budgetDao().getAllSettingsRaw()
        val events = db.budgetDao().getAllEventsRaw()

        return JSONObject().apply {
            put("dbVersion", CURRENT_DB_VERSION)
            put("appSettings", JSONObject().apply {
                put("openingBalance", settings.openingBalance)
                put("openingBalanceUpdatedAt", settings.openingBalanceUpdatedAt)
                put("themeMode", settings.themeMode)
                put("budgetEnabled", settings.budgetEnabled)
                put("createdAt", settings.createdAt)
                put("updatedAt", settings.updatedAt)
            })
            put("categories", JSONArray().apply {
                categories.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id); put("name", c.name); put("type", c.type)
                        put("isSystem", c.isSystem); put("createdAt", c.createdAt); put("updatedAt", c.updatedAt)
                    })
                }
            })
            put("transactions", JSONArray().apply {
                transactions.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id); put("type", t.type); put("categoryId", t.categoryId)
                        put("amount", t.amount); put("description", t.description ?: JSONObject.NULL)
                        put("transactionDate", t.transactionDate); put("createdAt", t.createdAt)
                        put("updatedAt", t.updatedAt)
                    })
                }
            })
            put("budgetSettings", JSONArray().apply {
                budgets.forEach { b ->
                    put(JSONObject().apply {
                        put("id", b.id); put("budgetType", b.budgetType)
                        put("budgetAmount", b.budgetAmount); put("warningThreshold", b.warningThreshold)
                        put("isEnabled", b.isEnabled); put("createdAt", b.createdAt); put("updatedAt", b.updatedAt)
                    })
                }
            })
            put("budgetEvents", JSONArray().apply {
                events.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id); put("budgetType", e.budgetType)
                        put("periodStart", e.periodStart); put("status", e.status)
                        put("triggeredAt", e.triggeredAt)
                    })
                }
            })
        }
    }

    private fun deriveKey(passphrase: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        return SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
    }

    private fun gzip(bytes: ByteArray): ByteArray = ByteArrayOutputStream().use { bos ->
        GZIPOutputStream(bos).use { it.write(bytes) }
        bos.toByteArray()
    }

    private fun gunzip(bytes: ByteArray): ByteArray =
        GZIPInputStream(bytes.inputStream()).use { it.readBytes() }

    private fun resolveFileName(context: Context, uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
}
