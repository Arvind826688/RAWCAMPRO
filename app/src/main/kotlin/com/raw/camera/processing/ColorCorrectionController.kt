package com.raw.camera.processing

import java.nio.ByteBuffer

data class ColorCorrectionSettings(
    val colorTemperature: Int = 6500,    // Kelvin
    val brightness: Float = 0f,           // -1.0 to +1.0
    val enableDenoise: Boolean = false,
    val gammaMode: Int = 1 // 1=sRGB
)

class ColorCorrectionController(
    private val width: Int,
    private val height: Int
) {
    fun applyCorrection(
        rgbData: ByteBuffer,
        settings: ColorCorrectionSettings
    ) {
        // Calculate gains from color temperature
        val (r, g, b) = calculateWhiteBalanceGains(settings.colorTemperature)
        
        NativeProcessor.applyColorCorrection(
            rgbData,
            width * height,
            r, g, b,
            settings.brightness,
            settings.gammaMode
        )
    }
    
    private fun calculateWhiteBalanceGains(
        kelvin: Int
    ): Triple<Float, Float, Float> {
        // Approximations for standard illuminants
        return when {
            kelvin <= 3000 -> Triple(1.5f, 1.0f, 0.4f)  // Tungsten
            kelvin <= 4000 -> Triple(1.3f, 1.0f, 0.5f)  // Incandescent
            kelvin <= 5500 -> Triple(1.1f, 1.0f, 0.9f)  // Daylight
            kelvin <= 6500 -> Triple(1.0f, 1.0f, 1.0f)  // D65
            kelvin <= 7500 -> Triple(0.9f, 1.0f, 1.1f)  // Cooler
            else -> Triple(0.7f, 1.0f, 1.4f)            // Cloudy/Blue Sky
        }
    }
}
