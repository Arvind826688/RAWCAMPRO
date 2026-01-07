package com.raw.camera.capture

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LensSwitcher(
    private val lensManager: LensManager,
    private val sessionRestarter: suspend (String) -> Unit // Callback to restart camera
) {

    private var currentLensIndex = 0
    private var lenses: List<LensInfo> = emptyList()

    suspend fun initialize() {
        lenses = lensManager.discoverLenses()
        // Default to Wide (mid-range focal length)
        currentLensIndex = lenses.indexOfFirst { it.type == LensType.WIDE }.takeIf { it != -1 } ?: 0
    }

    suspend fun switchLens(targetType: LensType) {
        val targetIndex = lenses.indexOfFirst { it.type == targetType }
        if (targetIndex != -1 && targetIndex != currentLensIndex) {
            currentLensIndex = targetIndex
            performSwitch(lenses[currentLensIndex].id)
        }
    }

    suspend fun nextLens() {
        if (lenses.isNotEmpty()) {
            currentLensIndex = (currentLensIndex + 1) % lenses.size
            performSwitch(lenses[currentLensIndex].id)
        }
    }

    private suspend fun performSwitch(cameraId: String) = withContext(Dispatchers.Main) {
        // Trigger session restart
        sessionRestarter(cameraId)
    }

    fun getCurrentLens(): LensInfo? = lenses.getOrNull(currentLensIndex)
    
    fun getAvailableTypes(): List<LensType> = lenses.map { it.type }
}
