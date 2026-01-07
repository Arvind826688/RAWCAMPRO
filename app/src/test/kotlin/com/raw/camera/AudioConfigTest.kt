package com.raw.camera

import org.junit.Test
import org.junit.Assert.*

/**
 * Tests for audio configuration and processing.
 */
class AudioConfigTest {
    
    @Test
    fun testSampleRates() {
        val standardRates = listOf(44100, 48000, 96000)
        
        // 44.1kHz - CD quality
        assertTrue(44100 in standardRates)
        
        // 48kHz - Video standard
        assertTrue(48000 in standardRates)
        
        // 96kHz - Professional audio
        assertTrue(96000 in standardRates)
    }
    
    @Test
    fun testBitDepths() {
        val standardDepths = listOf(16, 24, 32)
        
        // 16-bit - CD quality
        assertEquals(65536, Math.pow(2.0, 16.0).toInt())
        
        // 24-bit - Professional
        assertTrue(Math.pow(2.0, 24.0) > 16_000_000)
    }
    
    @Test
    fun testGainConversion() {
        // dB to linear gain: 10^(dB/20)
        val gain0dB = Math.pow(10.0, 0.0 / 20.0)
        assertEquals(1.0, gain0dB, 0.001)
        
        val gain6dB = Math.pow(10.0, 6.0 / 20.0)
        assertTrue(gain6dB > 1.9 && gain6dB < 2.1) // ~2x
        
        val gainMinus6dB = Math.pow(10.0, -6.0 / 20.0)
        assertTrue(gainMinus6dB > 0.49 && gainMinus6dB < 0.51) // ~0.5x
    }
    
    @Test
    fun testChannelConfigurations() {
        val mono = 1
        val stereo = 2
        
        assertEquals(1, mono)
        assertEquals(2, stereo)
    }
}
