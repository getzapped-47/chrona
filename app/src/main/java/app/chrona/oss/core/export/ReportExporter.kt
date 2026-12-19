package app.chrona.oss.core.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import app.chrona.oss.core.calc.AgeCalculator
import app.chrona.oss.core.calc.TimeDuration
import app.chrona.oss.data.local.CalculationHistoryEntity
import app.chrona.oss.data.local.DurationCategoryEntity
import app.chrona.oss.data.local.DurationEntryEntity
import app.chrona.oss.data.local.SavedBirthdayEntity
import app.chrona.oss.data.local.WorkShiftEntity
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Generates clean, minimalist PDF reports and CSV pay sheets 100% locally
 * using Android's built-in PdfDocument API — zero third-party bloat.
 */
object ReportExporter {

    private const val PAGE_WIDTH = 595 // A4
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 44f

    private fun exportDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun exportHistoryPdf(context: Context, items: List<CalculationHistoryEntity>): File {
        val rows = items.map {
            ReportRow(
                primary = it.expression,
                secondary = if (it.isPinned) "Pinned" else "Calculation",
                value = it.resultFormatted
            )
        }
        return writePdf(context, "chrona_history.pdf", "Calculation History", "${items.size} entries", rows)
    }

    fun exportDurationsPdf(
        context: Context,
        entries: List<DurationEntryEntity>,
        categories: List<DurationCategoryEntity>
    ): File {
        val catMap = categories.associateBy { it.id }
        val total = TimeDuration(entries.sumOf { it.netMillis })
        val rows = entries.map { e ->
            val cat = catMap[e.categoryId]?.name ?: "General"
            val range = String.format("%02d:%02d – %02d:%02d", e.startHour, e.startMinute, e.endHour, e.endMinute)
            ReportRow(
                primary = e.title.ifBlank { range },
                secondary = "$cat · $range" + if (e.breakMinutes > 0) " (−${e.breakMinutes}m)" else "",
                value = TimeDuration(e.netMillis).formatCompact()
            )
        }
        return writePdf(context, "chrona_durations.pdf", "Duration Log", "Total ${total.formatCompact()} · ${entries.size} entries", rows)
    }

    fun exportBirthdaysPdf(context: Context, birthdays: List<SavedBirthdayEntity>): File {
        val today = LocalDate.now()
        val rows = birthdays.map { b ->
            val birth = runCatching { LocalDate.parse(b.birthDateIso) }.getOrDefault(today)
            val age = AgeCalculator.calculate(birth, today)
            ReportRow(
                primary = b.name,
                secondary = "${b.birthDateIso} · ${age.zodiacSign} · In ${age.daysUntilNextBirthday}d",
                value = "${age.years}y ${age.months}m ${age.days}d"
            )
        }
        return writePdf(context, "chrona_ages.pdf", "Ages & Birthdays", "Generated ${today}", rows)
    }

    fun exportShiftsPdf(context: Context, shifts: List<WorkShiftEntity>, currency: String): File {
        val totalHours = shifts.sumOf { it.regularHours + it.overtimeHours }
        val totalPay = shifts.sumOf { it.totalGrossPay }
        val rows = shifts.map { s ->
            val range = String.format("%02d:%02d – %02d:%02d", s.clockInHour, s.clockInMinute, s.clockOutHour, s.clockOutMinute)
            ReportRow(
                primary = "${s.shiftDateIso} · ${s.label.ifBlank { "Shift" }}",
                secondary = "$range · ${String.format("%.2f", s.regularHours)}h reg / ${String.format("%.2f", s.overtimeHours)}h OT",
                value = "$currency${String.format("%.2f", s.totalGrossPay)}"
            )
        }
        return writePdf(
            context,
            "chrona_shifts.pdf",
            "Work Shift Pay Sheet",
            String.format("%.2f total hours · %s%.2f gross", totalHours, currency, totalPay),
            rows
        )
    }

    fun exportShiftsCsv(context: Context, shifts: List<WorkShiftEntity>): File {
        val file = File(exportDir(context), "chrona_shifts.csv")
        val sb = StringBuilder()
        sb.appendLine("Date,Label,ClockIn,ClockOut,BreakMin,RegularHours,OvertimeHours,Rate,OTMultiplier,Differential,GrossPay,Currency")
        shifts.forEach { s ->
            val label = s.label.replace(",", " ")
            sb.appendLine(
                String.format(
                    "%s,%s,%02d:%02d,%02d:%02d,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%s",
                    s.shiftDateIso, label, s.clockInHour, s.clockInMinute, s.clockOutHour, s.clockOutMinute,
                    s.breakMinutes, s.regularHours, s.overtimeHours, s.hourlyRate, s.overtimeMultiplier,
                    s.differentialPerHour, s.totalGrossPay, s.currencySymbol
                )
            )
        }
        file.writeText(sb.toString())
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share ${file.name}"))
    }

    private data class ReportRow(val primary: String, val secondary: String, val value: String)

    private fun writePdf(
        context: Context,
        filename: String,
        title: String,
        subtitle: String,
        rows: List<ReportRow>
    ): File {
        val doc = PdfDocument()
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111114")
            textSize = 22f
            isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5C5C66")
            textSize = 11f
        }
        val primaryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111114")
            textSize = 12f
            isFakeBoldText = true
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2451E6")
            textSize = 12f
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#E5E5EA")
            strokeWidth = 0.8f
        }

        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas: Canvas = page.canvas

        fun drawHeader() {
            canvas.drawText("Chrona", MARGIN, 46f, subPaint)
            canvas.drawText(title, MARGIN, 76f, titlePaint)
            canvas.drawText("$subtitle · Exported $timestamp", MARGIN, 96f, subPaint)
            canvas.drawLine(MARGIN, 112f, PAGE_WIDTH - MARGIN, 112f, linePaint)
        }

        drawHeader()
        var y = 140f

        rows.forEach { row ->
            if (y > PAGE_HEIGHT - 60f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                drawHeader()
                y = 140f
            }
            canvas.drawText(row.primary.take(52), MARGIN, y, primaryPaint)
            canvas.drawText(row.value, PAGE_WIDTH - MARGIN, y, valuePaint)
            canvas.drawText(row.secondary.take(68), MARGIN, y + 15f, subPaint)
            canvas.drawLine(MARGIN, y + 26f, PAGE_WIDTH - MARGIN, y + 26f, linePaint)
            y += 44f
        }

        doc.finishPage(page)
        val file = File(exportDir(context), filename)
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }
}
