package com.raw.camera.processing

import java.nio.ByteBuffer

object NativeProcessor {
    init {
        try {
            System.loadLibrary("raw_processor")
        } catch (e: UnsatisfiedLinkError) {
            e.printStackTrace()
        }
    }
    
    enum class BayerPattern(val code: Int) {
        RGGB(0), GRBG(1), GBRG(2), BGGR(3)
    }

    external fun initProcessor()
    
    fun demosaicFrame(
        rawBuffer: ByteBuffer,
        rgbBuffer: ByteBuffer,
        width: Int,
        height: Int,
        pattern: BayerPattern,
        blackLevel: Int,
        whiteLevel: Int
    ) {
        if (!rawBuffer.isDirect || !rgbBuffer.isDirect) {
            throw IllegalArgumentException("Buffers must be direct ByteBuffers")
        }
        
        demosaicFrame(
            rawBuffer, rgbBuffer, width, height,
            pattern.code, blackLevel, whiteLevel
        )
    }
    
    private external fun demosaicFrame(
        rawBuffer: ByteBuffer,
        rgbBuffer: ByteBuffer,
        width: Int,
        height: Int,
        bayerPattern: Int,
        blackLevel: Int,
        whiteLevel: Int
    )
    
    fun applyColorCorrection(
        rgbBuffer: ByteBuffer,
        pixelCount: Int,
        redGain: Float,
        greenGain: Float,
        blueGain: Float,
        brightness: Float,
        gammaMode: Int
    ) {
        if (!rgbBuffer.isDirect) {
             throw IllegalArgumentException("Buffers must be direct ByteBuffers")
        }
        applyColorCorrectionNative(rgbBuffer, pixelCount, redGain, greenGain, blueGain, brightness, gammaMode)
    }

    private external fun applyColorCorrectionNative(
        rgbBuffer: ByteBuffer,
        pixelCount: Int,
        redGain: Float,
        greenGain: Float,
        blueGain: Float,
        brightness: Float,
        gammaMode: Int
    )

    fun convertRgbToYuv420(
        rgbBuffer: ByteBuffer,
        yuvBuffer: ByteBuffer,
        width: Int,
        height: Int
    ) {
        if (!rgbBuffer.isDirect || !yuvBuffer.isDirect) {
            throw IllegalArgumentException("Buffers must be direct")
        }
        convertRgbToYuv420Native(rgbBuffer, yuvBuffer, width, height)
    }

    private external fun convertRgbToYuv420Native(
        rgbBuffer: ByteBuffer,
        yuvBuffer: ByteBuffer,
        width: Int,
        height: Int
    )
}
