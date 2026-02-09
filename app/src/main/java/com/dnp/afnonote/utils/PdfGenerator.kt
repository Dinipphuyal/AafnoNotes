package com.dnp.afnonote.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.util.Log
import java.io.File
import java.io.FileOutputStream

class PdfGenerator(private val context: Context) {
    
    fun createPdfFromImages(imagePaths: List<String>, outputPath: String): Boolean {
        return try {
            val pdfDocument = PdfDocument()
            
            imagePaths.forEachIndexed { index, imagePath ->
                Log.d("PdfGenerator", "Processing image: $imagePath")
                
                val file = File(imagePath)
                if (!file.exists()) {
                    Log.e("PdfGenerator", "Image file not found: $imagePath")
                    return@forEachIndexed
                }
                
                val bitmap = BitmapFactory.decodeFile(imagePath)
                if (bitmap == null) {
                    Log.e("PdfGenerator", "Failed to decode image: $imagePath")
                    return@forEachIndexed
                }
                
                // Use A4 size or image size
                val pageWidth = if (bitmap.width > 595) 595 else bitmap.width
                val pageHeight = if (bitmap.height > 842) 842 else bitmap.height
                
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                
                // Scale bitmap to fit page
                val scaledBitmap = Bitmap.createScaledBitmap(bitmap, pageWidth, pageHeight, true)
                page.canvas.drawBitmap(scaledBitmap, 0f, 0f, null)
                
                pdfDocument.finishPage(page)
                
                bitmap.recycle()
                if (scaledBitmap != bitmap) {
                    scaledBitmap.recycle()
                }
            }
            
            val file = File(outputPath)
            file.parentFile?.mkdirs()
            
            FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            
            pdfDocument.close()
            Log.d("PdfGenerator", "PDF created successfully: $outputPath")
            true
        } catch (e: Exception) {
            Log.e("PdfGenerator", "Error creating PDF", e)
            e.printStackTrace()
            false
        }
    }
    
    fun appendImagesToPdf(existingPdfPath: String, imagePaths: List<String>): Boolean {
        return try {
            val existingFile = File(existingPdfPath)
            if (!existingFile.exists()) {
                Log.e("PdfGenerator", "Existing PDF not found: $existingPdfPath")
                return false
            }
            
            // Create temporary file for the new PDF
            val tempFile = File(existingFile.parent, "${existingFile.nameWithoutExtension}_temp.pdf")
            
            val pdfDocument = PdfDocument()
            var pageNumber = 1
            
            // First, copy existing PDF pages
            val fileDescriptor = ParcelFileDescriptor.open(existingFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val pdfRenderer = PdfRenderer(fileDescriptor)
            
            for (i in 0 until pdfRenderer.pageCount) {
                val page = pdfRenderer.openPage(i)
                val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                
                val pageInfo = PdfDocument.PageInfo.Builder(page.width, page.height, pageNumber++).create()
                val newPage = pdfDocument.startPage(pageInfo)
                newPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                pdfDocument.finishPage(newPage)
                
                bitmap.recycle()
                page.close()
            }
            
            pdfRenderer.close()
            fileDescriptor.close()
            
            // Now add new images as pages
            imagePaths.forEach { imagePath ->
                Log.d("PdfGenerator", "Adding image: $imagePath")
                
                val file = File(imagePath)
                if (!file.exists()) {
                    Log.e("PdfGenerator", "Image file not found: $imagePath")
                    return@forEach
                }
                
                val bitmap = BitmapFactory.decodeFile(imagePath)
                if (bitmap == null) {
                    Log.e("PdfGenerator", "Failed to decode image: $imagePath")
                    return@forEach
                }
                
                val pageWidth = if (bitmap.width > 595) 595 else bitmap.width
                val pageHeight = if (bitmap.height > 842) 842 else bitmap.height
                
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber++).create()
                val page = pdfDocument.startPage(pageInfo)
                
                val scaledBitmap = Bitmap.createScaledBitmap(bitmap, pageWidth, pageHeight, true)
                page.canvas.drawBitmap(scaledBitmap, 0f, 0f, null)
                
                pdfDocument.finishPage(page)
                
                bitmap.recycle()
                if (scaledBitmap != bitmap) {
                    scaledBitmap.recycle()
                }
            }
            
            // Write to temp file
            FileOutputStream(tempFile).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            pdfDocument.close()
            
            // Replace original file with temp file
            existingFile.delete()
            tempFile.renameTo(existingFile)
            
            Log.d("PdfGenerator", "Images appended successfully to: $existingPdfPath")
            true
        } catch (e: Exception) {
            Log.e("PdfGenerator", "Error appending images to PDF", e)
            e.printStackTrace()
            false
        }
    }
    
    fun getDownloadsDirectory(): File {
        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    }
    
    fun createPdfFromText(text: String, outputPath: String): Boolean {
        return try {
            val pdfDocument = PdfDocument()
            
            val pageWidth = 595 // A4 width in points
            val pageHeight = 842 // A4 height in points
            val margin = 40
            val lineHeight = 20
            val maxWidth = pageWidth - (margin * 2)
            
            val normalPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.BLACK
                textSize = 14f
                isAntiAlias = true
            }
            
            val boldPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.BLACK
                textSize = 14f
                isAntiAlias = true
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            
            val lines = mutableListOf<Pair<String, Boolean>>() // text, isBold
            
            // Parse markdown and split into lines
            text.split("\n").forEach { paragraph ->
                if (paragraph.isEmpty()) {
                    lines.add("" to false)
                } else {
                    // Process markdown bold (**text**)
                    val processedParagraph = processMarkdown(paragraph)
                    
                    // Word wrap
                    processedParagraph.forEach { (text, isBold) ->
                        val paint = if (isBold) boldPaint else normalPaint
                        val words = text.split(" ")
                        var currentLine = ""
                        
                        words.forEach { word ->
                            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                            val width = paint.measureText(testLine)
                            
                            if (width > maxWidth) {
                                if (currentLine.isNotEmpty()) {
                                    lines.add(currentLine to isBold)
                                }
                                currentLine = word
                            } else {
                                currentLine = testLine
                            }
                        }
                        
                        if (currentLine.isNotEmpty()) {
                            lines.add(currentLine to isBold)
                        }
                    }
                }
            }
            
            var pageNumber = 1
            var yPosition = margin + lineHeight
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            
            lines.forEach { (line, isBold) ->
                if (yPosition > pageHeight - margin) {
                    // Finish current page and start new one
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPosition = margin + lineHeight
                }
                
                val paint = if (isBold) boldPaint else normalPaint
                canvas.drawText(line, margin.toFloat(), yPosition.toFloat(), paint)
                yPosition += lineHeight
            }
            
            pdfDocument.finishPage(page)
            
            val file = File(outputPath)
            file.parentFile?.mkdirs()
            
            FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            
            pdfDocument.close()
            Log.d("PdfGenerator", "Text PDF created successfully: $outputPath")
            true
        } catch (e: Exception) {
            Log.e("PdfGenerator", "Error creating text PDF", e)
            e.printStackTrace()
            false
        }
    }
    
    private fun processMarkdown(text: String): List<Pair<String, Boolean>> {
        val result = mutableListOf<Pair<String, Boolean>>()
        var currentText = ""
        var i = 0
        
        while (i < text.length) {
            if (i < text.length - 1 && text[i] == '*' && text[i + 1] == '*') {
                // Found start of bold
                if (currentText.isNotEmpty()) {
                    result.add(currentText to false)
                    currentText = ""
                }
                
                // Find end of bold
                i += 2
                val boldStart = i
                while (i < text.length - 1) {
                    if (text[i] == '*' && text[i + 1] == '*') {
                        val boldText = text.substring(boldStart, i)
                        result.add(boldText to true)
                        i += 2
                        break
                    }
                    i++
                }
            } else {
                currentText += text[i]
                i++
            }
        }
        
        if (currentText.isNotEmpty()) {
            result.add(currentText to false)
        }
        
        return result
    }
}
