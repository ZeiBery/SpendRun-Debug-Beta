package com.example.data.export

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.JsonWriter
import com.example.domain.model.*
import com.example.domain.repository.TransactionRepository
import com.example.domain.usecase.ReportExporter
import com.example.presentation.util.CurrencyFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class StreamedReportExporter(
    private val context: Context,
    private val transactionRepo: TransactionRepository
) : ReportExporter {

    private companion object {
        const val PAGE_SIZE = 200
    }

    override suspend fun exportToCache(config: ExportConfig): Result<File> = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "${config.fileName.trim()}.${config.format.extension}")
        try {
            val start = config.startMonth.atDay(1)
            val end = config.endMonth.atEndOfMonth()
            val typeFilter = when (config.transactionFilter) {
                ExportTransactionFilter.EXPENSE_ONLY -> TransactionType.EXPENSE
                ExportTransactionFilter.INCOME_ONLY -> TransactionType.INCOME
                ExportTransactionFilter.INCOME_AND_EXPENSE -> null
            }

            val totalCount = transactionRepo.countFiltered(start, end, typeFilter, config.categoryId)
            if (totalCount == 0) {
                return@withContext Result.failure(
                    IllegalStateException("Tidak terdapat transaksi untuk konfigurasi ekspor ini.")
                )
            }

            suspend fun forEachPage(block: suspend (List<TransactionWithCategory>) -> Unit) {
                var offset = 0
                while (offset < totalCount) {
                    currentCoroutineContext().ensureActive()
                    val chunk = transactionRepo.getTransactionsPaged(
                        start, end, typeFilter, config.categoryId, PAGE_SIZE, offset
                    )
                    if (chunk.isEmpty()) break
                    block(chunk)
                    offset += chunk.size
                }
            }

            when (config.format) {
                ExportFormat.CSV -> writeCsv(outFile, ::forEachPage)
                ExportFormat.JSON -> writeJson(outFile, config, ::forEachPage)
                ExportFormat.XLS -> writeXlsx(outFile, ::forEachPage)
                ExportFormat.PDF -> writePdf(outFile, config, ::forEachPage)
            }
            Result.success(outFile)
        } catch (ce: CancellationException) {
            outFile.delete()
            throw ce
        } catch (t: Throwable) {
            outFile.delete()
            Result.failure(t)
        }
    }

    override suspend fun copyToUri(sourceFile: File, targetUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                sourceFile.inputStream().use { input -> input.copyTo(out) }
            } ?: error("Gagal membuka lokasi penyimpanan tujuan.")
            Unit
        }
    }

    private suspend fun writeCsv(
        file: File,
        streamPages: suspend (suspend (List<TransactionWithCategory>) -> Unit) -> Unit
    ) {
        BufferedWriter(OutputStreamWriter(FileOutputStream(file), Charsets.UTF_8)).use { w ->
            w.write("Tanggal,Jenis,Kategori,Nominal,Keterangan\n")
            streamPages { chunk ->
                for (item in chunk) {
                    val tx = item.transaction
                    val desc = (tx.description ?: "").replace("\"", "\"\"")
                    val cat = item.categoryName.replace("\"", "\"\"")
                    w.write("${tx.transactionDate},${tx.type.name},\"$cat\",${tx.amount},\"$desc\"\n")
                }
                w.flush()
            }
        }
    }

    private suspend fun writeJson(
        file: File,
        config: ExportConfig,
        streamPages: suspend (suspend (List<TransactionWithCategory>) -> Unit) -> Unit
    ) {
        JsonWriter(OutputStreamWriter(FileOutputStream(file), Charsets.UTF_8)).use { jw ->
            jw.setIndent("  ")
            jw.beginObject()
            jw.name("app").value("SpendRun")
            jw.name("startPeriod").value(config.startMonth.toString())
            jw.name("endPeriod").value(config.endMonth.toString())
            jw.name("transactions").beginArray()
            streamPages { chunk ->
                for (item in chunk) {
                    val tx = item.transaction
                    jw.beginObject()
                    jw.name("id").value(tx.id)
                    jw.name("date").value(tx.transactionDate.toString())
                    jw.name("type").value(tx.type.name)
                    jw.name("category").value(item.categoryName)
                    jw.name("amount").value(tx.amount)
                    jw.name("description").value(tx.description ?: "")
                    jw.endObject()
                }
                jw.flush()
            }
            jw.endArray()
            jw.endObject()
        }
    }

    private suspend fun writeXlsx(
        file: File,
        streamPages: suspend (suspend (List<TransactionWithCategory>) -> Unit) -> Unit
    ) {
        fun xmlEscape(s: String) = s
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

        ZipOutputStream(BufferedOutputStream(FileOutputStream(file))).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8"?>
                <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                  <Default Extension="xml" ContentType="application/xml"/>
                  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                </Types>""".trimIndent().toByteArray()
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
                </Relationships>""".trimIndent().toByteArray()
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
                </Relationships>""".trimIndent().toByteArray()
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/workbook.xml"))
            zip.write(
                """<?xml version="1.0" encoding="UTF-8"?>
                <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
                          xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <sheets><sheet name="SpendRun" sheetId="1" r:id="rId1"/></sheets>
                </workbook>""".trimIndent().toByteArray()
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            val writer = BufferedWriter(OutputStreamWriter(zip, Charsets.UTF_8))
            writer.write("""<?xml version="1.0" encoding="UTF-8"?><worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
            writer.write("<row r=\"1\"><c t=\"inlineStr\"><is><t>Tanggal</t></is></c><c t=\"inlineStr\"><is><t>Jenis</t></is></c><c t=\"inlineStr\"><is><t>Kategori</t></is></c><c t=\"inlineStr\"><is><t>Nominal (IDR)</t></is></c><c t=\"inlineStr\"><is><t>Keterangan</t></is></c></row>")
            var rowIdx = 2
            streamPages { chunk ->
                for (item in chunk) {
                    val tx = item.transaction
                    writer.write(
                        "<row r=\"$rowIdx\">" +
                            "<c t=\"inlineStr\"><is><t>${xmlEscape(tx.transactionDate.toString())}</t></is></c>" +
                            "<c t=\"inlineStr\"><is><t>${tx.type.name}</t></is></c>" +
                            "<c t=\"inlineStr\"><is><t>${xmlEscape(item.categoryName)}</t></is></c>" +
                            "<c t=\"n\"><v>${tx.amount}</v></c>" +
                            "<c t=\"inlineStr\"><is><t>${xmlEscape(tx.description ?: "")}</t></is></c>" +
                            "</row>"
                    )
                    rowIdx++
                }
                writer.flush()
            }
            writer.write("</sheetData></worksheet>")
            writer.flush()
            zip.closeEntry()
        }
    }

    private suspend fun writePdf(
        file: File,
        config: ExportConfig,
        streamPages: suspend (suspend (List<TransactionWithCategory>) -> Unit) -> Unit
    ) {
        val pdf = PdfDocument()
        try {
            val pageWidth = 595
            val pageHeight = 842
            val titlePaint = Paint().apply { textSize = 16f; typeface = Typeface.DEFAULT_BOLD }
            val headerPaint = Paint().apply { textSize = 10f; typeface = Typeface.DEFAULT_BOLD }
            val bodyPaint = Paint().apply { textSize = 9.5f }

            var pageNum = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            var canvas = page.canvas
            var y = 44f

            canvas.drawText("SpendRun - Laporan Keuangan (${config.startMonth} s/d ${config.endMonth})", 36f, y, titlePaint)
            y += 24f
            canvas.drawText("Tanggal | Jenis | Kategori | Nominal | Keterangan", 36f, y, headerPaint)
            y += 16f

            var totalIncome = 0L
            var totalExpense = 0L

            streamPages { chunk ->
                for (item in chunk) {
                    if (y > pageHeight - 56) {
                        pdf.finishPage(page)
                        pageNum++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                        canvas = page.canvas
                        y = 44f
                        canvas.drawText("Tanggal | Jenis | Kategori | Nominal | Keterangan", 36f, y, headerPaint)
                        y += 16f
                    }
                    val tx = item.transaction
                    if (tx.type == TransactionType.INCOME) totalIncome += tx.amount else totalExpense += tx.amount
                    val desc = (tx.description ?: "-").take(26)
                    val line = "${tx.transactionDate} | ${tx.type.name} | ${item.categoryName.take(16)} | ${CurrencyFormatter.format(tx.amount)} | $desc"
                    canvas.drawText(line, 36f, y, bodyPaint)
                    y += 14f
                }
            }

            if (y > pageHeight - 60) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 44f
            }
            y += 12f
            canvas.drawText(
                "Total Pemasukan: ${CurrencyFormatter.format(totalIncome)}   |   Total Pengeluaran: ${CurrencyFormatter.format(totalExpense)}",
                36f,
                y,
                headerPaint
            )
            pdf.finishPage(page)

            FileOutputStream(file).use { out -> pdf.writeTo(out) }
        } finally {
            pdf.close()
        }
    }
}
