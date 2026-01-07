package com.raw.camera.encoding

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VideoMetadata(
    // Camera info
    val cameraModel: String,
    val cameraApi: String = "Camera2",
    
    // Capture settings
    val iso: Int,
    val exposureTime: Long,  // nanoseconds
    val colorTemperature: Int,
    val focusDistance: Float,
    
    // Video info
    val bitrate: Int,
    val frameRate: Int,
    val resolution: String,
    
    // Processing info
    val ispVersion: String = "1.0",
    val encoderCodec: String = "hevc",
    val captureTimestamp: Long = System.currentTimeMillis()
)

class MetadataWriter {
    
    // Generate XMP metadata string to be embedded in the MP4
    // In a real implementation, this string would be written to a 'uuid' atom 
    // or XMP box using MediaMuxer (if supported) or post-muxing tools.
    // Android MediaMuxer has limited support for custom metadata, 
    // so frequently this is written to a separate sidecar or using ISO user data.
    
    fun buildXMPMetadata(metadata: VideoMetadata): String {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
                     xmlns:camera="http://raw-camera/ns/1.0/">
                <rdf:Description rdf:about="">
                    <camera:Model>${metadata.cameraModel}</camera:Model>
                    <camera:ISO>${metadata.iso}</camera:ISO>
                    <camera:ExposureTime>${metadata.exposureTime}</camera:ExposureTime>
                    <camera:ColorTemp>${metadata.colorTemperature}</camera:ColorTemp>
                    <camera:FocusDist>${metadata.focusDistance}</camera:FocusDist>
                    <camera:Bitrate>${metadata.bitrate}</camera:Bitrate>
                    <camera:FPS>${metadata.frameRate}</camera:FPS>
                    <camera:Resolution>${metadata.resolution}</camera:Resolution>
                    <camera:CaptureTime>${formatDate(metadata.captureTimestamp)}</camera:CaptureTime>
                </rdf:Description>
            </rdf:RDF>
        """.trimIndent()
    }
    
    private fun formatDate(timestamp: Long): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).format(Date(timestamp))
    }
}
