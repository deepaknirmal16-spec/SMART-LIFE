package com.example.certificate

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.CertificateRecordEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CertificatePdfGenerator {

    private const val PAGE_WIDTH = 842
    private const val PAGE_HEIGHT = 595

    fun writeCertificatePdf(
        certificate: CertificateRecordEntity,
        outputStream: OutputStream
    ) {
        var pdfWritten = false
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            // Cream background
            val bgPaint = Paint().apply {
                color = Color.rgb(252, 250, 244)
                style = Paint.Style.FILL
            }
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

            // Outer royal indigo border
            val outerBorder = Paint().apply {
                color = Color.rgb(27, 73, 101)
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }
            canvas.drawRect(RectF(24f, 24f, PAGE_WIDTH - 24f, PAGE_HEIGHT - 24f), outerBorder)

            // Inner gold accent border
            val innerBorder = Paint().apply {
                color = Color.rgb(198, 146, 44)
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawRect(RectF(36f, 36f, PAGE_WIDTH - 36f, PAGE_HEIGHT - 36f), innerBorder)

            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(27, 73, 101)
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("SMART LIFE • LEARNING ACADEMY", PAGE_WIDTH / 2f, 86f, brandPaint)

            val subBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(80, 102, 118)
                textSize = 12f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("FREE OPEN LEARNING FOR EVERYONE", PAGE_WIDTH / 2f, 108f, subBrandPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(198, 146, 44)
                textSize = 34f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Certificate of Completion", PAGE_WIDTH / 2f, 166f, titlePaint)

            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(44, 53, 57)
                textSize = 16f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("This app-generated learning record recognizes that", PAGE_WIDTH / 2f, 212f, bodyPaint)

            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(16, 42, 67)
                textSize = 32f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(certificate.learnerName.ifBlank { "Learner" }, PAGE_WIDTH / 2f, 260f, namePaint)

            val linePaint = Paint().apply {
                color = Color.rgb(198, 146, 44)
                strokeWidth = 2f
            }
            canvas.drawLine(220f, 274f, PAGE_WIDTH - 220f, 274f, linePaint)

            canvas.drawText(
                "has completed all required lessons and practice quizzes for",
                PAGE_WIDTH / 2f,
                312f,
                bodyPaint
            )

            val coursePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(27, 73, 101)
                textSize = 24f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(certificate.courseTitle, PAGE_WIDTH / 2f, 352f, coursePaint)

            val formattedDate = SimpleDateFormat("MMM dd, yyyy", Locale.US)
                .format(Date(certificate.issuedAt))
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(44, 53, 57)
                textSize = 14f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "Quiz Average: ${certificate.averageScorePercent}%   •   Issued: $formattedDate   •   ID: ${certificate.certificateCode}",
                PAGE_WIDTH / 2f,
                398f,
                metaPaint
            )

            // Prominent non-accredited notice box
            val noticeBoxPaint = Paint().apply {
                color = Color.rgb(255, 244, 229)
                style = Paint.Style.FILL
            }
            val noticeRect = RectF(72f, 446f, PAGE_WIDTH - 72f, 540f)
            canvas.drawRoundRect(noticeRect, 10f, 10f, noticeBoxPaint)

            val noticeStroke = Paint().apply {
                color = Color.rgb(217, 130, 43)
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            canvas.drawRoundRect(noticeRect, 10f, 10f, noticeStroke)

            val noticeHeadingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(153, 75, 0)
                textSize = 12f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "APP-GENERATED LEARNING RECORD (NOT OFFICIALLY ACCREDITED)",
                PAGE_WIDTH / 2f,
                472f,
                noticeHeadingPaint
            )

            val noticeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(92, 54, 14)
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "Issued locally by SMART LIFE to celebrate self-paced study progress. It is NOT an accredited",
                PAGE_WIDTH / 2f,
                496f,
                noticeTextPaint
            )
            canvas.drawText(
                "academic degree, diploma, professional license, or government-recognized qualification.",
                PAGE_WIDTH / 2f,
                516f,
                noticeTextPaint
            )

            document.finishPage(page)
            document.writeTo(outputStream)
            outputStream.flush()
            pdfWritten = true
        } catch (_: IllegalStateException) {
            // Occurs in JVM/Robolectric environments where native Skia PdfDocument returns handle 0.
        } catch (_: UnsatisfiedLinkError) {
            // Fallback below handles PDF export cleanly when native PDFium is absent.
        } finally {
            runCatching { document.close() }
        }

        if (!pdfWritten) {
            writeFallbackPdfDocument(certificate, outputStream)
        }
    }

    private fun writeFallbackPdfDocument(
        certificate: CertificateRecordEntity,
        outputStream: OutputStream
    ) {
        val formattedDate = SimpleDateFormat("MMM dd, yyyy", Locale.US)
            .format(Date(certificate.issuedAt))
        val learner = pdfEscape(certificate.learnerName.ifBlank { "Learner" })
        val course = pdfEscape(certificate.courseTitle)
        val meta = pdfEscape(
            "Quiz Average: ${certificate.averageScorePercent}%  |  Issued: $formattedDate  |  ID: ${certificate.certificateCode}"
        )

        val streamContent = buildString {
            // Cream background & indigo/gold border
            append("0.988 0.980 0.957 rg 0 0 842 595 re f\n")
            append("0.106 0.286 0.396 RG 6 w 24 24 794 547 re S\n")
            append("0.776 0.573 0.173 RG 2 w 36 36 770 523 re S\n")
            // Notice banner
            append("1 0.957 0.898 rg 72 55 698 94 re f\n")
            append("0.851 0.510 0.169 RG 1.5 w 72 55 698 94 re S\n")
            // Typography blocks (origin bottom-left on 842x595 PDF space)
            append("BT /F2 18 Tf 0.106 0.286 0.396 rg 245 509 Td (SMART LIFE - LEARNING ACADEMY) Tj ET\n")
            append("BT /F1 12 Tf 0.314 0.400 0.463 rg 295 487 Td (FREE OPEN LEARNING FOR EVERYONE) Tj ET\n")
            append("BT /F2 30 Tf 0.776 0.573 0.173 rg 225 429 Td (Certificate of Completion) Tj ET\n")
            append("BT /F1 15 Tf 0.173 0.208 0.224 rg 235 383 Td (This app-generated learning record recognizes that) Tj ET\n")
            append("BT /F2 28 Tf 0.063 0.165 0.263 rg 305 335 Td ($learner) Tj ET\n")
            append("BT /F1 15 Tf 0.173 0.208 0.224 rg 210 283 Td (has completed all required lessons and practice quizzes for) Tj ET\n")
            append("BT /F2 22 Tf 0.106 0.286 0.396 rg 235 243 Td ($course) Tj ET\n")
            append("BT /F2 13 Tf 0.173 0.208 0.224 rg 200 197 Td ($meta) Tj ET\n")
            append("BT /F2 11 Tf 0.600 0.294 0.000 rg 180 123 Td (APP-GENERATED LEARNING RECORD (NOT OFFICIALLY ACCREDITED)) Tj ET\n")
            append("BT /F1 10 Tf 0.361 0.212 0.055 rg 130 99 Td (Issued locally by SMART LIFE to celebrate self-paced study progress. It is NOT an accredited) Tj ET\n")
            append("BT /F1 10 Tf 0.361 0.212 0.055 rg 160 81 Td (academic degree, diploma, professional license, or government-recognized qualification.) Tj ET\n")
        }.toByteArray(Charsets.US_ASCII)

        val objects = listOf(
            "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n",
            "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n",
            "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>\nendobj\n",
            "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n",
            "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n",
            "6 0 obj\n<< /Length ${streamContent.size} >>\nstream\n${streamContent.toString(Charsets.US_ASCII)}endstream\nendobj\n"
        )

        val header = "%PDF-1.4\n".toByteArray(Charsets.US_ASCII)
        val buffer = java.io.ByteArrayOutputStream()
        buffer.write(header)
        val offsets = mutableListOf<Int>()
        for (obj in objects) {
            offsets += buffer.size()
            buffer.write(obj.toByteArray(Charsets.US_ASCII))
        }
        val xrefOffset = buffer.size()
        val xref = buildString {
            append("xref\n0 ${objects.size + 1}\n")
            append("0000000000 65535 f \n")
            offsets.forEach { offset ->
                append(String.format(Locale.US, "%010d 00000 n \n", offset))
            }
            append("trailer\n<< /Size ${objects.size + 1} /Root 1 0 R >>\n")
            append("startxref\n$xrefOffset\n%%EOF\n")
        }
        buffer.write(xref.toByteArray(Charsets.US_ASCII))
        outputStream.write(buffer.toByteArray())
        outputStream.flush()
    }

    private fun pdfEscape(text: String): String {
        return text
            .map { ch -> if (ch.code in 32..126) ch else '?' }
            .joinToString("")
            .replace("\\", "\\\\")
            .replace("(", "\\(")
            .replace(")", "\\)")
    }

    fun writeCertificatePdfToUri(
        context: Context,
        uri: Uri,
        certificate: CertificateRecordEntity
    ): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                writeCertificatePdf(certificate, stream)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun createShareablePdfUri(
        context: Context,
        certificate: CertificateRecordEntity
    ): Uri? {
        return try {
            val dir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val safeName = certificate.certificateCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(dir, "$safeName.pdf")
            FileOutputStream(file).use { stream ->
                writeCertificatePdf(certificate, stream)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (_: Exception) {
            null
        }
    }

    fun suggestedFileName(certificate: CertificateRecordEntity): String {
        val safeCourse = certificate.courseTitle
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(28)
        return "smart_life_certificate_$safeCourse.pdf"
    }
}
