package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.database.RadarBaselineEntity
import com.example.data.database.RadarSessionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    /**
     * Generates a professional PDF report of the radar operations.
     * Saves it to the cache directory and returns the File object.
     */
    fun generateReport(
        context: Context,
        sessions: List<RadarSessionEntity>,
        baseline: RadarBaselineEntity
    ): File? {
        val pdfDocument = PdfDocument()
        
        // Paint configurations
        val paintTitle = Paint().apply {
            color = Color.rgb(20, 30, 45) // Dark Navy
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val paintSubtitle = Paint().apply {
            color = Color.rgb(100, 110, 120)
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }
        
        val paintHeader = Paint().apply {
            color = Color.rgb(30, 40, 50)
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val paintHeaderWhite = Paint().apply {
            color = Color.WHITE
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val paintBody = Paint().apply {
            color = Color.BLACK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val paintBoldBody = Paint().apply {
            color = Color.BLACK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val paintGrid = Paint().apply {
            color = Color.rgb(220, 225, 230)
            style = Paint.Style.STROKE
            strokeWidth = 0.5f
        }

        val paintAccentBlock = Paint().apply {
            color = Color.rgb(240, 244, 248)
            style = Paint.Style.FILL
        }

        val paintHeaderBlock = Paint().apply {
            color = Color.rgb(30, 50, 75) // Solid deep blue header
            style = Paint.Style.FILL
        }

        val pageFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val generatedDateStr = pageFormat.format(Date())

        // ------------------ PAGE 1: SYSTEM OVERVIEW AND TOTALS ------------------
        val pageInfo1 = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page1 = pdfDocument.startPage(pageInfo1)
        var canvas = page1.canvas
        
        // Draw Banner
        canvas.drawRect(0f, 0f, 595f, 75f, paintHeaderBlock)
        
        paintTitle.color = Color.WHITE
        canvas.drawText("RADAR SYSTEM HOUR LOGS REPORT", 30f, 40f, paintTitle)
        
        paintSubtitle.color = Color.rgb(200, 210, 225)
        canvas.drawText("Comprehensive Subsystem Working Hours Status & Logs", 30f, 56f, paintSubtitle)
        
        // Generation Info on right side of banner
        paintSubtitle.textAlign = Paint.Align.RIGHT
        canvas.drawText("Generated: $generatedDateStr", 565f, 40f, paintSubtitle)
        canvas.drawText("Records: ${sessions.size} sessions", 565f, 54f, paintSubtitle)
        paintSubtitle.textAlign = Paint.Align.LEFT // Reset alignment

        // Current Overall Subsystem Status Table Header
        var y = 105f
        paintHeader.color = Color.rgb(30, 50, 75)
        canvas.drawText("CURRENT SUBSYSTEM HOUR ACCUMULATIONS", 30f, y, paintHeader)
        y += 15f
        
        // Grid Table Headers for Subsystem overview
        val colSub = 30f
        val colDay = 240f
        val colMonth = 340f
        val colTotal = 440f
        
        canvas.drawRect(30f, y - 12f, 565f, y + 6f, paintHeaderBlock)
        canvas.drawText("Subsystem / Sector", colSub + 5, y, paintHeaderWhite)
        canvas.drawText("Day Hrs (Latest)", colDay + 5, y, paintHeaderWhite)
        canvas.drawText("Month Accum.", colMonth + 5, y, paintHeaderWhite)
        canvas.drawText("Cumulative Total", colTotal + 5, y, paintHeaderWhite)
        y += 14f
        
        // Get the latest session details for Day hours, if any
        val latestSession = sessions.firstOrNull() // Sessions are sorted date DESC
        
        // Get current running cumulative values (which are in the latest session, or equal to baseline if empty)
        val currentBaseline = baseline
        
        data class SubsystemSummaryRow(
            val name: String,
            val hasDayMonth: Boolean,
            val latestDay: Double,
            val monthVal: Double,
            val totalVal: Double
        )
        
        val rows = listOf(
            SubsystemSummaryRow("1. Ops HRS", true, latestSession?.opsDay ?: 0.0, latestSession?.opsMonth ?: 0.0, latestSession?.opsTotal ?: currentBaseline.opsTotal),
            SubsystemSummaryRow("2. Antenna HRS", true, latestSession?.antennaDay ?: 0.0, latestSession?.antennaMonth ?: 0.0, latestSession?.antennaTotal ?: currentBaseline.antennaTotal),
            SubsystemSummaryRow("3. Gen cool", false, 0.0, 0.0, latestSession?.genCool ?: currentBaseline.genCool),
            SubsystemSummaryRow("4. MFC 01 HRS", true, latestSession?.mfc01Day ?: 0.0, latestSession?.mfc01Month ?: 0.0, latestSession?.mfc01Total ?: currentBaseline.mfc01Total),
            SubsystemSummaryRow("5. MFC 02 HRS", true, latestSession?.mfc02Day ?: 0.0, latestSession?.mfc02Month ?: 0.0, latestSession?.mfc02Total ?: currentBaseline.mfc02Total),
            SubsystemSummaryRow("6. SSD HRS", true, latestSession?.ssdDay ?: 0.0, latestSession?.ssdMonth ?: 0.0, latestSession?.ssdTotal ?: currentBaseline.ssdTotal),
            SubsystemSummaryRow("7. L Band Duplexer", false, 0.0, 0.0, latestSession?.lBandDuplexer ?: currentBaseline.lBandDuplexer),
            SubsystemSummaryRow("8. CFA HRS", true, latestSession?.cfaDay ?: 0.0, latestSession?.cfaMonth ?: 0.0, latestSession?.cfaTotal ?: currentBaseline.cfaTotal),
            SubsystemSummaryRow("9. Modulator", false, 0.0, 0.0, latestSession?.modulatorTotal ?: currentBaseline.modulatorTotal),
            SubsystemSummaryRow("10. Thyratron", false, 0.0, 0.0, latestSession?.thyratronTotal ?: currentBaseline.thyratronTotal),
            SubsystemSummaryRow("11. Filament", false, 0.0, 0.0, latestSession?.filamentTotal ?: currentBaseline.filamentTotal),
            SubsystemSummaryRow("12. Maintenance HRS", false, 0.0, 0.0, latestSession?.maintenanceTotal ?: currentBaseline.maintenanceTotal),
            SubsystemSummaryRow("13. TBD", false, 0.0, 0.0, latestSession?.tbdTotal ?: currentBaseline.tbdTotal),
            SubsystemSummaryRow("14. EHT", false, 0.0, 0.0, latestSession?.ehtTotal ?: currentBaseline.ehtTotal)
        )
        
        for (row in rows) {
            // Alternating backgrounds
            if (rows.indexOf(row) % 2 == 1) {
                canvas.drawRect(30f, y - 10f, 565f, y + 4f, paintAccentBlock)
            }
            
            canvas.drawText(row.name, colSub + 5, y, paintBoldBody)
            
            if (row.hasDayMonth) {
                canvas.drawText(String.format(Locale.US, "%.2f", row.latestDay), colDay + 5, y, paintBody)
                canvas.drawText(String.format(Locale.US, "%.2f", row.monthVal), colMonth + 5, y, paintBody)
            } else {
                canvas.drawText("-", colDay + 5, y, paintSubtitle)
                canvas.drawText("-", colMonth + 5, y, paintSubtitle)
            }
            
            canvas.drawText(String.format(Locale.US, "%.2f", row.totalVal), colTotal + 5, y, paintBoldBody)
            
            // Draw row separator line
            canvas.drawLine(30f, y + 4f, 565f, y + 4f, paintGrid)
            y += 14f
        }
        
        // Draw column border lines
        canvas.drawLine(30f, 105f + 15f - 12f, 30f, y - 10f, paintGrid)
        canvas.drawLine(colDay, 105f + 15f - 12f, colDay, y - 10f, paintGrid)
        canvas.drawLine(colMonth, 105f + 15f - 12f, colMonth, y - 10f, paintGrid)
        canvas.drawLine(colTotal, 105f + 15f - 12f, colTotal, y - 10f, paintGrid)
        canvas.drawLine(565f, 105f + 15f - 12f, 565f, y - 10f, paintGrid)
        
        y += 20f
        
        // Drawing baseline settings info block
        canvas.drawRoundRect(30f, y, 565f, y + 65f, 4f, 4f, paintAccentBlock)
        canvas.drawRoundRect(30f, y, 565f, y + 65f, 4f, 4f, paintGrid)
        
        paintHeader.color = Color.rgb(60, 80, 100)
        canvas.drawText("BASELINE SETTINGS INFO", 40f, y + 16f, paintHeader)
        
        val baselineInfoStr = "Baseline totals represent starting hours configured on application setup. All logged hours are added to these baselines."
        val baselineValueSummary = String.format(
            Locale.US,
            "Baseline Totals -> Ops: %.1f | Antenna: %.1f | MFC1: %.1f | MFC2: %.1f | SSD: %.1f | CFA: %.1f | GenCool: %.1f",
            currentBaseline.opsTotal, currentBaseline.antennaTotal, currentBaseline.mfc01Total,
            currentBaseline.mfc02Total, currentBaseline.ssdTotal, currentBaseline.cfaTotal, currentBaseline.genCool
        )
        
        paintSubtitle.color = Color.BLACK
        canvas.drawText(baselineInfoStr, 40f, y + 32f, paintSubtitle)
        paintSubtitle.color = Color.rgb(100, 110, 120)
        canvas.drawText(baselineValueSummary, 40f, y + 48f, paintSubtitle)
        
        // Footer of Page 1
        paintSubtitle.color = Color.rgb(150, 160, 170)
        canvas.drawText("Page 1 of 2  |  Radar Technical Services", 30f, 820f, paintSubtitle)
        
        pdfDocument.finishPage(page1)

        // ------------------ PAGE 2: CHRONOLOGICAL SESSION LOGS ------------------
        val pageInfo2 = PdfDocument.PageInfo.Builder(595, 842, 2).create()
        val page2 = pdfDocument.startPage(pageInfo2)
        canvas = page2.canvas
        
        // Top small header on page 2
        canvas.drawRect(0f, 0f, 595f, 45f, paintHeaderBlock)
        paintTitle.color = Color.WHITE
        paintTitle.textSize = 12f
        canvas.drawText("DETAILED RADAR OPERATIONAL LOG HISTORY", 30f, 27f, paintTitle)
        
        paintSubtitle.color = Color.rgb(200, 210, 225)
        canvas.drawText("Chronological listing of recorded ON-OFF runs", 30f, 38f, paintSubtitle)
        
        y = 65f
        
        // Table of Logs
        // Column widths map:
        // No (25), Date (65), Time (65), Ops Day (45), Antenna (45), MFC1 (45), MFC2 (45), SSD (45), CFA (45), Notes (110)
        // Sum = 25+65+65+45+45+45+45+45+45+110 = 535 points
        val cNo = 30f
        val cDate = 55f
        val cTime = 120f
        val cOps = 185f
        val cAnt = 230f
        val cM1 = 275f
        val cM2 = 320f
        val cSsd = 365f
        val cCfa = 410f
        val cNotes = 455f
        
        // Draw Table Header
        canvas.drawRect(30f, y - 10f, 565f, y + 10f, paintHeaderBlock)
        canvas.drawText("No", cNo + 2, y + 3, paintHeaderWhite)
        canvas.drawText("Date", cDate + 2, y + 3, paintHeaderWhite)
        canvas.drawText("Session Time", cTime + 2, y + 3, paintHeaderWhite)
        canvas.drawText("Ops", cOps + 2, y + 3, paintHeaderWhite)
        canvas.drawText("Ant", cAnt + 2, y + 3, paintHeaderWhite)
        canvas.drawText("MFC1", cM1 + 2, y + 3, paintHeaderWhite)
        canvas.drawText("MFC2", cM2 + 2, y + 3, paintHeaderWhite)
        canvas.drawText("SSD", cSsd + 2, y + 3, paintHeaderWhite)
        canvas.drawText("CFA", cCfa + 2, y + 3, paintHeaderWhite)
        canvas.drawText("Notes / Remarks", cNotes + 2, y + 3, paintHeaderWhite)
        
        y += 18f
        
        // Render up to 45 sessions to avoid overflow. In a production app, we would paginate, 
        // but for a standard log of ~30-40 sessions, a single page list is beautifully sufficient.
        val paginatedSessions = sessions.take(45)
        
        for ((index, session) in paginatedSessions.withIndex()) {
            if (y > 780f) {
                // If it exceeds page height, stop rendering to avoid clipping
                canvas.drawText("... List truncated (showing latest 45 entries)", 30f, y, paintSubtitle)
                break
            }
            
            // Alternating row colors
            if (index % 2 == 1) {
                canvas.drawRect(30f, y - 8f, 565f, y + 4f, paintAccentBlock)
            }
            
            // Render text
            canvas.drawText("${sessions.size - index}", cNo + 2, y, paintBody)
            canvas.drawText(session.date, cDate + 2, y, paintBody)
            canvas.drawText("${session.onTime}-${session.offTime}", cTime + 2, y, paintBody)
            canvas.drawText(String.format(Locale.US, "%.2f", session.opsDay), cOps + 2, y, paintBody)
            canvas.drawText(String.format(Locale.US, "%.2f", session.antennaDay), cAnt + 2, y, paintBody)
            canvas.drawText(String.format(Locale.US, "%.2f", session.mfc01Day), cM1 + 2, y, paintBody)
            canvas.drawText(String.format(Locale.US, "%.2f", session.mfc02Day), cM2 + 2, y, paintBody)
            canvas.drawText(String.format(Locale.US, "%.2f", session.ssdDay), cSsd + 2, y, paintBody)
            canvas.drawText(String.format(Locale.US, "%.2f", session.cfaDay), cCfa + 2, y, paintBody)
            
            // Note clipping if too long
            val noteText = if (session.notes.length > 22) {
                session.notes.substring(0, 20) + "..."
            } else {
                session.notes
            }
            canvas.drawText(noteText, cNotes + 2, y, paintBody)
            
            // Draw grid line
            canvas.drawLine(30f, y + 4f, 565f, y + 4f, paintGrid)
            y += 12f
        }
        
        // Draw column border lines for table
        canvas.drawLine(30f, 65f - 10f, 30f, y - 8f, paintGrid)
        canvas.drawLine(cDate, 65f - 10f, cDate, y - 8f, paintGrid)
        canvas.drawLine(cTime, 65f - 10f, cTime, y - 8f, paintGrid)
        canvas.drawLine(cOps, 65f - 10f, cOps, y - 8f, paintGrid)
        canvas.drawLine(cAnt, 65f - 10f, cAnt, y - 8f, paintGrid)
        canvas.drawLine(cM1, 65f - 10f, cM1, y - 8f, paintGrid)
        canvas.drawLine(cM2, 65f - 10f, cM2, y - 8f, paintGrid)
        canvas.drawLine(cSsd, 65f - 10f, cSsd, y - 8f, paintGrid)
        canvas.drawLine(cCfa, 65f - 10f, cCfa, y - 8f, paintGrid)
        canvas.drawLine(cNotes, 65f - 10f, cNotes, y - 8f, paintGrid)
        canvas.drawLine(565f, 65f - 10f, 565f, y - 8f, paintGrid)
        
        // Footer of Page 2
        paintSubtitle.color = Color.rgb(150, 160, 170)
        canvas.drawText("Page 2 of 2  |  Radar Technical Services", 30f, 820f, paintSubtitle)
        
        pdfDocument.finishPage(page2)

        // Save PDF to cache dir so it can be exposed via FileProvider
        return try {
            val file = File(context.cacheDir, "radar_hours_report.pdf")
            if (file.exists()) {
                file.delete()
            }
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }
}
