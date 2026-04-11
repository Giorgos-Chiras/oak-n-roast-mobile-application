package com.oaknroast.frontend.reports


import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfDocument
import android.view.View
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object AnalyticsPdfReportGenerator {

    private const val PDF_PAGE_WIDTH = 595
    private const val PDF_PAGE_HEIGHT = 50000
    private const val PAGE_HORIZONTAL_PADDING = 24
    private const val PAGE_VERTICAL_PADDING = 24

    fun captureReportBitmap(sourceView: View): Bitmap {
        val targetWidth = sourceView.width.coerceAtLeast(1)

        val widthSpec = View.MeasureSpec.makeMeasureSpec(targetWidth, View.MeasureSpec.EXACTLY)
        val heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)

        sourceView.measure(widthSpec, heightSpec)

        val measuredWidth = sourceView.measuredWidth.coerceAtLeast(1)
        val measuredHeight = sourceView.measuredHeight.coerceAtLeast(1)

        sourceView.layout(0, 0, measuredWidth, measuredHeight)

        val bitmap = Bitmap.createBitmap(
            measuredWidth,
            measuredHeight,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        sourceView.draw(canvas)

        return bitmap
    }
    fun writePdfFromBitmap(
        context: Context,
        fullBitmap: Bitmap
    ): Result<File> {
        return runCatching {
            val contentWidth = PDF_PAGE_WIDTH - (PAGE_HORIZONTAL_PADDING * 2)

            val scale = contentWidth.toFloat() / fullBitmap.width.toFloat()
            val scaledHeight = (fullBitmap.height * scale).toInt()

            val pageHeight = (scaledHeight + (PAGE_VERTICAL_PADDING * 2))
                .coerceAtMost(PDF_PAGE_HEIGHT)

            val pdfDocument = PdfDocument()

            val pageInfo = PdfDocument.PageInfo.Builder(
                PDF_PAGE_WIDTH,
                pageHeight,
                1
            ).create()

            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            val matrix = Matrix().apply {
                postScale(
                    contentWidth.toFloat() / fullBitmap.width.toFloat(),
                    contentWidth.toFloat() / fullBitmap.width.toFloat()
                )
                postTranslate(
                    PAGE_HORIZONTAL_PADDING.toFloat(),
                    PAGE_VERTICAL_PADDING.toFloat()
                )
            }

            canvas.drawBitmap(fullBitmap, matrix, null)
            pdfDocument.finishPage(page)

            val reportsDir = File(context.filesDir, "OakNRoast/reports").apply {
                mkdirs()
            }

            val file = File(
                reportsDir,
                "analytics_report_${System.currentTimeMillis()}.pdf"
            )

            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }

            pdfDocument.close()
            fullBitmap.recycle()

            file
        }
    }
}
object PdfOpener {

    fun openPdf(context: Context, file: File): Result<Unit> {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
        }
    }
}