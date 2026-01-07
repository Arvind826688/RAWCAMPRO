package com.raw.camera.processing

import com.raw.camera.capture.ImageReaderHandler
import java.nio.ByteBuffer

data class ISPConfig(
    val enableDemosaicing: Boolean = true,
    val enableColorCorrection: Boolean = true,
    val colorTemperature: Int = 6500,
    val brightness: Float = 0f,
    val gammaMode: Int = 1, // sRGB
    val outputFormat: OutputFormat = OutputFormat.RGB_8BIT
)

enum class OutputFormat {
    RGB_8BIT,
    YUV_420
}

data class ISPResult(
    val success: Boolean,
    val timestamp: Long,
    val processingTimeMs: Double,
    val outputBuffer: ByteBuffer? = null,
    val errorMessage: String? = null
)

class ISPPipeline(
    private val width: Int,
    private val height: Int,
    private val config: ISPConfig
) {

    private val colorController = ColorCorrectionController(width, height)
    
    fun processFrame(
        rawFrame: ImageReaderHandler.RawFrameData,
        outputBuffer: ByteBuffer
    ): ISPResult {
         val startTime = System.nanoTime()
         
         try {
             val rawByteBuffer = rawFrame.image.planes[0].buffer 
             
             if (!outputBuffer.isDirect) {
                 return ISPResult(false, rawFrame.timestamp, 0.0, errorMessage = "Output must be DirectByteBuffer")
             }
             
             // 1. Demosaic
             if (config.enableDemosaicing) {
                 val patterns = NativeProcessor.BayerPattern.values()
                 val pattern = patterns.getOrElse(rawFrame.metadata.bayerPattern) { NativeProcessor.BayerPattern.RGGB }
                 
                 NativeProcessor.demosaicFrame(
                     rawByteBuffer,
                     outputBuffer,
                     width, height,
                     pattern,
                     rawFrame.metadata.blackLevel,
                     rawFrame.metadata.whiteLevel
                 )
             }
             
             // 2. Color Correction
             if (config.enableColorCorrection) {
                 colorController.applyCorrection(
                     outputBuffer,
                     ColorCorrectionSettings(
                         colorTemperature = config.colorTemperature,
                         brightness = config.brightness,
                         gammaMode = config.gammaMode
                     )
                 )
             }
             
             val duration = (System.nanoTime() - startTime) / 1_000_000.0
             return ISPResult(true, rawFrame.timestamp, duration)
             
         } catch (e: Exception) {
             return ISPResult(false, rawFrame.timestamp, 0.0, errorMessage = e.message)
         }
    }
}
