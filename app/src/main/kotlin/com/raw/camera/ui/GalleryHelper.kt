package com.raw.camera.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore

object GalleryHelper {

    fun openLatestMedia(context: Context) {
        val uri = getLastMediaUri(context) ?: return
        
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "image/*") // Or video/* detect dynamically
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        context.startActivity(intent)
    }

    private fun getLastMediaUri(context: Context): Uri? {
        // Query MediaStore for latest Image
        val projection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DATE_TAKEN)
        val sortOrder = "${MediaStore.Images.Media.DATE_TAKEN} DESC"
        
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID))
                return android.content.ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
            }
        }
        return null
    }
}
