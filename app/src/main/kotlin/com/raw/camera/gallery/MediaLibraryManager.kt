package com.raw.camera.gallery

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class MediaItem(
    val file: File,
    val type: MediaType,
    val duration: Long,
    val timestamp: Long
)

enum class MediaType {
    VIDEO, MCRAW, DNG
}

class MediaLibraryManager(private val context: Context) {

    // Helper to get directory. This should match where RecordingController saves files.
    // Assuming context.getExternalFilesDir(null) based on previous code usage
    private val mediaDir = context.getExternalFilesDir(null) 

    suspend fun getMediaItems(): List<MediaItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<MediaItem>()
        
        mediaDir?.listFiles()?.forEach { file ->
            // Use extension to determine type.
            when (file.extension.lowercase()) {
                "mp4", "h265" -> {
                     items.add(MediaItem(file, MediaType.VIDEO, getVideoDuration(file), file.lastModified()))
                }
                "mcraw" -> {
                     items.add(MediaItem(file, MediaType.MCRAW, 0, file.lastModified()))
                }
                "dng" -> {
                     items.add(MediaItem(file, MediaType.DNG, 0, file.lastModified()))
                }
            }
        }
        
        // Sort newest first
        items.sortedByDescending { it.timestamp }
    }

    private fun getVideoDuration(file: File): Long {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(file.absolutePath)
            val time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            retriever.release()
            time?.toLong() ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    suspend fun loadThumbnail(item: MediaItem): Bitmap? = withContext(Dispatchers.IO) {
        if (item.type == MediaType.VIDEO) {
             try {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(item.file.absolutePath)
                val bitmap = retriever.getFrameAtTime(0) // Get first frame
                retriever.release()
                bitmap
             } catch (e: Exception) {
                 null
             }
        } else {
            // For MCRAW/DNG, we would implement custom thumbnail extraction
            // For now, return null to indicate UI should show a generic icon
            null
        }
    }
}
