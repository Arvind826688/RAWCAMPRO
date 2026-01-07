package com.raw.camera.processing

import android.graphics.Bitmap
import android.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HistogramCalculator {

    data class HistogramData(
        val r: IntArray,
        val g: IntArray,
        val b: IntArray,
        val luma: IntArray,
        val maxCount: Int
    )

    /**
     * Calculates histogram from a bitmap.
     * Note: For real-time 30fps 4K, this should be done on GPU (Compute Shader).
     * This CPU implementation is for reference/fallback and testing.
     */
    suspend fun calculateHistogram(bitmap: Bitmap): HistogramData = withContext(Dispatchers.Default) {
        val r = IntArray(256)
        val g = IntArray(256)
        val b = IntArray(256)
        val luma = IntArray(256)
        
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        
        // Sampling step to improve performance on CPU
        // Process every Nth pixel
        val step = 4 
        
        for (i in pixels.indices step step) {
            val px = pixels[i]
            val red = Color.red(px)
            val green = Color.green(px)
            val blue = Color.blue(px)
            
            // Standard Rec. 709 luma coefficients
            // Y = 0.2126 R + 0.7152 G + 0.0722 B
            val y = (0.2126f * red + 0.7152f * green + 0.0722f * blue).toInt().coerceIn(0, 255)
            
            r[red]++
            g[green]++
            b[blue]++
            luma[y]++
        }
        
        // Find max for normalization
        var max = 0
        for (i in 0 until 256) {
            if (r[i] > max) max = r[i]
            if (g[i] > max) max = g[i]
            if (b[i] > max) max = b[i]
        }
        
        HistogramData(r, g, b, luma, max)
    }
}
