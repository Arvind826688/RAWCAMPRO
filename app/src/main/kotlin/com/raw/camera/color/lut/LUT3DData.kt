package com.raw.camera.color.lut

/**
 * Data class representing a 3D Lookup Table (LUT).
 * Standard sizes are 17x17x17, 33x33x33, or 65x65x65.
 */
data class LUT3DData(
    val name: String,
    val gridSize: Int,
    val data: FloatArray, // RGB values flattened. Size = gridSize^3 * 3
    val description: String = ""
) {
    init {
        val expectedSize = gridSize * gridSize * gridSize * 3
        if (data.size != expectedSize) {
            throw IllegalArgumentException("Invalid LUT data size. Expected $expectedSize, got ${data.size}")
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as LUT3DData

        if (name != other.name) return false
        if (gridSize != other.gridSize) return false
        if (!data.contentEquals(other.data)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + gridSize
        result = 31 * result + data.contentHashCode()
        return result
    }
}
