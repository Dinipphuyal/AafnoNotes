package com.dnp.afnonote.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import java.io.File
import java.io.FileOutputStream

object ImageProcessor {
    
    /**
     * Apply scan effect to an image
     * Makes the image look like a scanned document with high contrast
     */
    fun applyScanEffect(imagePath: String, outputPath: String): Boolean {
        return try {
            val originalBitmap = BitmapFactory.decodeFile(imagePath) ?: return false
            
            // Create a mutable copy
            val scannedBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true)
            
            // Apply high contrast and brightness adjustments
            val canvas = Canvas(scannedBitmap)
            val paint = Paint()
            
            // Create color matrix for scan effect
            val colorMatrix = ColorMatrix()
            
            // Increase contrast and brightness
            val contrast = 1.5f // Higher contrast
            val brightness = 10f // Slight brightness increase
            
            val scale = contrast
            val translate = brightness
            
            colorMatrix.set(floatArrayOf(
                scale, 0f, 0f, 0f, translate,
                0f, scale, 0f, 0f, translate,
                0f, 0f, scale, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            ))
            
            // Apply slight saturation reduction for document look
            val saturation = ColorMatrix()
            saturation.setSaturation(0.3f) // Reduce color saturation
            
            colorMatrix.postConcat(saturation)
            
            paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
            canvas.drawBitmap(originalBitmap, 0f, 0f, paint)
            
            // Save the processed image
            FileOutputStream(outputPath).use { out ->
                scannedBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            
            originalBitmap.recycle()
            scannedBitmap.recycle()
            
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Apply scan effect to multiple images
     */
    fun applyScanEffectToImages(imagePaths: List<String>, outputDir: File): List<String> {
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }
        
        val processedPaths = mutableListOf<String>()
        
        imagePaths.forEachIndexed { index, imagePath ->
            val outputFile = File(outputDir, "scanned_${index}_${System.currentTimeMillis()}.jpg")
            if (applyScanEffect(imagePath, outputFile.absolutePath)) {
                processedPaths.add(outputFile.absolutePath)
            } else {
                // If scan effect fails, use original
                processedPaths.add(imagePath)
            }
        }
        
        return processedPaths
    }
}
