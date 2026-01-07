package com.raw.camera.storage

import android.location.Location
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MetadataInjector {

    var artistName: String = ""
    var copyrightYear: String = "2025"
    var location: Location? = null
    var isGeoTaggingEnabled = false

    fun getCommonMetadata(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        
        if (artistName.isNotEmpty()) {
            map["Artist"] = artistName
            map["Copyright"] = "Copyright $copyrightYear $artistName"
        }
        
        if (isGeoTaggingEnabled && location != null) {
            map["GPSLatitude"] = location!!.latitude.toString()
            map["GPSLongitude"] = location!!.longitude.toString()
            // Format for standard standards (ISO 6709) is complex, usually muxer handles lat/long floats
        }
        
        map["Software"] = "RawCamPro v1.0"
        map["CreationDate"] = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).format(Date())
        
        return map
    }
}
