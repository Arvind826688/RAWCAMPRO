package com.raw.camera.storage

import java.io.File
import java.time.Instant

/**
 * Generates Adobe XMP sidecar files for video/raw integration.
 */
class XmpSidecarGenerator {

    data class XmpMetadata(
        val framerate: Float,
        val width: Int,
        val height: Int,
        val iso: Int,
        val whiteBalanceMode: String,
        val note: String = ""
    )

    fun generateXmp(outputVideoFile: File, metadata: XmpMetadata) {
        // Sidecar usually has same name as video but .xmp extension
        val xmpFile = File(outputVideoFile.parent, "${outputVideoFile.nameWithoutExtension}.xmp")
        
        val xmpContent = """
            <x:xmpmeta xmlns:x="adobe:ns:meta/" x:xmptk="Adobe XMP Core 5.6-c140 79.160451, 2017/05/06-01:08:21        ">
             <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">
              <rdf:Description rdf:about=""
                xmlns:xmp="http://ns.adobe.com/xap/1.0/"
                xmlns:tiff="http://ns.adobe.com/tiff/1.0/"
                xmlns:exif="http://ns.adobe.com/exif/1.0/"
                xmlns:crs="http://ns.adobe.com/camera-raw-settings/1.0/">
               <xmp:CreatorTool>RawCamPro Mobile</xmp:CreatorTool>
               <xmp:CreateDate>${Instant.now()}</xmp:CreateDate>
               <xmp:Rating>0</xmp:Rating>
               <xmp:Label>Select</xmp:Label>
               <xmp:Description>${metadata.note}</xmp:Description>
               <tiff:Make>Android</tiff:Make>
               <tiff:Model>RawCamPro Device</tiff:Model>
               <exif:PixelXDimension>${metadata.width}</exif:PixelXDimension>
               <exif:PixelYDimension>${metadata.height}</exif:PixelYDimension>
               <exif:ISOSpeedRatings>
                <rdf:Seq>
                 <rdf:li>${metadata.iso}</rdf:li>
                </rdf:Seq>
               </exif:ISOSpeedRatings>
               <crs:WhiteBalance>${metadata.whiteBalanceMode}</crs:WhiteBalance>
              </rdf:Description>
             </rdf:RDF>
            </x:xmpmeta>
        """.trimIndent()

        try {
            xmpFile.writeText(xmpContent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
