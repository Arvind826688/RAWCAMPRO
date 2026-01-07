package com.raw.camera.color.lut

import java.io.File
import java.io.InputStream
import java.io.BufferedReader
import java.io.InputStreamReader

object CUBEParser {

    /**
     * Parses a .cube file from an InputStream.
     */
    fun parseCUBE(inputStream: InputStream, nameFallback: String = "Imported LUT"): LUT3DData? {
        var title = nameFallback
        var gridSize = 32 // Default fallback, usually specified
        val lutData = mutableListOf<Float>()
        
        try {
            val reader = BufferedReader(InputStreamReader(inputStream))
            var line: String? 

            while (reader.readLine().also { line = it } != null) {
                val trimmed = line!!.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue

                // Check for Metadata
                if (trimmed.startsWith("TITLE", ignoreCase = true)) {
                    val parts = trimmed.split("\"", limit = 3)
                    if (parts.size >= 2) {
                        title = parts[1]
                    } else {
                        // Handle unquoted title if necessary, though spec says quoted
                        title = trimmed.substringAfter("TITLE").trim().removeSurrounding("\"")
                    }
                    continue
                }

                if (trimmed.startsWith("LUT_3D_SIZE", ignoreCase = true)) {
                    gridSize = trimmed.substringAfterLast(" ").toIntOrNull() ?: 32
                    continue
                }

                if (trimmed.startsWith("DOMAIN_MIN") || trimmed.startsWith("DOMAIN_MAX")) {
                    continue
                }

                // Parse Data: R G B
                // Some files might have multiple per line, strictly one triplet per line usually
                val parts = trimmed.split(Regex("\\s+"))
                if (parts.size >= 3) {
                    val r = parts[0].toFloatOrNull()
                    val g = parts[1].toFloatOrNull()
                    val b = parts[2].toFloatOrNull()
                    
                    if (r != null && g != null && b != null) {
                        lutData.add(r)
                        lutData.add(g)
                        lutData.add(b)
                    }
                }
            }

            // Validation
            val expectedSize = gridSize * gridSize * gridSize * 3
            if (lutData.size != expectedSize) {
                // If slightly off, maybe fail. 
                // Or if it's 1D LUT (LUT_1D_SIZE), current parser assumes 3D.
                // For this implementation, we enforce 3D size match.
                return null
            }

            return LUT3DData(
                name = title,
                gridSize = gridSize,
                data = lutData.toFloatArray()
            )

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun parseCUBE(file: File): LUT3DData? {
        return if (file.exists() && file.canRead()) {
            parseCUBE(file.inputStream(), file.nameWithoutExtension)
        } else {
            null
        }
    }
}
