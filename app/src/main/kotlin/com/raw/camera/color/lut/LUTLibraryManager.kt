package com.raw.camera.color.lut

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LUTLibraryManager(private val context: Context) {

    private val lutDirectory = File(context.getExternalFilesDir(null), "luts")
    private val luts = mutableMapOf<String, LUT3DData>()

    init {
        lutDirectory.mkdirs()
    }

    suspend fun loadInstalledLUTs() = withContext(Dispatchers.IO) {
        // Load user imported LUTs
        lutDirectory.listFiles { file -> file.extension == "cube" }?.forEach { file ->
            val lut = CUBEParser.parseCUBE(file)
            if (lut != null) {
                luts[lut.name] = lut
            }
        }
        
        // TODO: Load default assets if any (e.g. from assets/luts/)
    }

    suspend fun importLUT(file: File): Boolean = withContext(Dispatchers.IO) {
        val lut = CUBEParser.parseCUBE(file) ?: return@withContext false
        
        // Save to internal storage
        // Note: CUBEParser.parseCUBE reads into memory. 
        // We want to copy the original file to our directory.
        try {
            val destFile = File(lutDirectory, "${lut.name}.cube")
            file.copyTo(destFile, overwrite = true)
            luts[lut.name] = lut
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getLUT(name: String): LUT3DData? = luts[name]

    fun getAllLUTs(): List<LUT3DData> = luts.values.toList()

    fun deleteLUT(name: String): Boolean {
        return try {
            val file = File(lutDirectory, "$name.cube")
            if (file.exists()) {
                file.delete()
            }
            luts.remove(name)
            true
        } catch (e: Exception) {
            false
        }
    }
}
