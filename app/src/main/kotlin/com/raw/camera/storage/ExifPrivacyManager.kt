package com.raw.camera.storage

import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.IOException

object ExifPrivacyManager {

    /**
     * Removes sensitive metadata from the file (JPEG/DNG).
     */
    fun stripMetadata(file: File) {
        try {
            val exif = ExifInterface(file)
            
            // List of sensitive tags
            val sensitiveTags = arrayOf(
                ExifInterface.TAG_GPS_LATITUDE,
                ExifInterface.TAG_GPS_LONGITUDE,
                ExifInterface.TAG_GPS_ALTITUDE,
                ExifInterface.TAG_GPS_TIMESTAMP,
                ExifInterface.TAG_GPS_DATESTAMP,
                ExifInterface.TAG_DATETIME, // Maybe? User said "Device ID/Loc"
                ExifInterface.TAG_MAKE,
                ExifInterface.TAG_MODEL,
                ExifInterface.TAG_SOFTWARE,
                // Serial number often in MakerNotes, hard to strip specifically via generic API
                // but removing main ones helps.
            )
            
            for (tag in sensitiveTags) {
                exif.setAttribute(tag, null)
            }
            
            exif.saveAttributes()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
