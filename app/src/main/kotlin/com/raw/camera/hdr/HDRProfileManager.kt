package com.raw.camera.hdr

import android.media.MediaFormat
import android.os.Build
import androidx.annotation.RequiresApi

enum class HDRProfile(
    val profileName: String,
    val colorTransfer: Int,
    val colorRange: Int,
    val colorSpace: Int,
    val bitDepth: Int,
    val isDisplayProfile: Boolean
) {
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    HLG10(
        profileName = "HLG10",
        colorTransfer = MediaFormat.COLOR_TRANSFER_HLG,
        colorRange = MediaFormat.COLOR_RANGE_FULL,
        colorSpace = MediaFormat.COLOR_STANDARD_BT2020,
        bitDepth = 10,
        isDisplayProfile = true
    ),
    
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    HDR10(
        profileName = "HDR10",
        colorTransfer = MediaFormat.COLOR_TRANSFER_ST2084,
        colorRange = MediaFormat.COLOR_RANGE_LIMITED,
        colorSpace = MediaFormat.COLOR_STANDARD_BT2020,
        bitDepth = 10,
        isDisplayProfile = false
    ),
    
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    HDR10PLUS(
        profileName = "HDR10+",
        colorTransfer = MediaFormat.COLOR_TRANSFER_ST2084,
        colorRange = MediaFormat.COLOR_RANGE_LIMITED,
        colorSpace = MediaFormat.COLOR_STANDARD_BT2020,
        bitDepth = 10,
        isDisplayProfile = false
    ),
    
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    DOLBY_VISION(
        profileName = "Dolby Vision",
        colorTransfer = MediaFormat.COLOR_TRANSFER_ST2084,
        colorRange = MediaFormat.COLOR_RANGE_FULL,
        colorSpace = MediaFormat.COLOR_STANDARD_BT2020,
        bitDepth = 10,
        isDisplayProfile = true
    ),
    
    SDR(
        profileName = "SDR",
        colorTransfer = MediaFormat.COLOR_TRANSFER_SDR_VIDEO,
        colorRange = MediaFormat.COLOR_RANGE_LIMITED,
        colorSpace = MediaFormat.COLOR_STANDARD_BT709,
        bitDepth = 8,
        isDisplayProfile = true
    );
    
    companion object {
        fun fromName(name: String): HDRProfile {
            return entries.find { it.profileName.equals(name, ignoreCase = true) } ?: SDR
        }
    }
}

class HDRProfileManager {
    private var selectedProfile: HDRProfile = HDRProfile.SDR

    fun setProfile(profile: HDRProfile) {
        selectedProfile = profile
    }

    fun getProfile(): HDRProfile = selectedProfile

    fun isHDRProfile(): Boolean = selectedProfile != HDRProfile.SDR

    fun getMediaFormatSettings(): Triple<Int, Int, Int> {
        return Triple(
            selectedProfile.colorTransfer,
            selectedProfile.colorRange,
            selectedProfile.colorSpace
        )
    }
}
