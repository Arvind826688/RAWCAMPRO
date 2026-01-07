package com.raw.camera.storage

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * A minimalist TIFF/DNG writer.
 * DNG is essentially TIFF 6.0 with specific tags.
 */
class TiffWriter(private val file: File) {
    private val output = RandomAccessFile(file, "rw")
    private val entries = mutableListOf<TiffEntry>()
    
    // Standard TIFF Types
    companion object {
        const val TYPE_BYTE: Short = 1
        const val TYPE_ASCII: Short = 2
        const val TYPE_SHORT: Short = 3
        const val TYPE_LONG: Short = 4
        const val TYPE_RATIONAL: Short = 5
    }

    data class TiffEntry(val tag: Int, val type: Short, val count: Int, val valueOrOffset: Int)

    fun writeUncompressedRaw(width: Int, height: Int, bitDepth: Int, bayerPattern: ByteArray) {
        // Write Little Endian Header
        output.seek(0)
        output.write("II".toByteArray()) // Intel byte order
        output.writeShort(42)            // 42
        output.writeInt(8)               // Offset to first IFD (immediately after header)
        
        // Start building IFD 0
        // We need to buffer tags, then write them.
        // Data usually goes after the IFD tags.
        
        // Essential DNG Tags
        addEntry(254, TYPE_LONG, 1, 0) // NewSubfileType (0=Full res)
        addEntry(256, TYPE_LONG, 1, width) // ImageWidth
        addEntry(257, TYPE_LONG, 1, height) // ImageLength
        addEntry(258, TYPE_SHORT, 1, bitDepth) // BitsPerSample
        addEntry(259, TYPE_SHORT, 1, 1) // Compression (1=None)
        addEntry(262, TYPE_SHORT, 1, 32803) // PhotometricInterpretation (CFA)
        
        addEntry(273, TYPE_LONG, 1, 0) // StripOffsets (Placeholder, will fill later)
        addEntry(277, TYPE_SHORT, 1, 1) // SamplesPerPixel
        addEntry(278, TYPE_LONG, 1, height) // RowsPerStrip (One strip)
        addEntry(279, TYPE_LONG, 1, 0) // StripByteCounts (Placeholder)
        
        // DNG Version (50706) - 1,4,0,0
        // Four bytes. Type BYTE=1. Count=4. Value fits in 4 bytes (offset field) if packed?
        // Actually for count > 4 bytes total size, we need offset. 
        // 4 * 1 byte = 4 bytes. Fits in value field.
        // Value: 1, 4, 0, 0 -> 0x00000401 (Little Endian)
        addEntry(50706, TYPE_BYTE, 4, 0x01040001) 
        
        // UniqueCameraModel (50708) - ASCII
        // Needs external data storage
        
        writeIFD()
    }
    
    private fun addEntry(tag: Int, type: Short, count: Int, value: Int) {
        entries.add(TiffEntry(tag, type, count, value))
    }
    
    private fun writeIFD() {
        val ifdStart = 8L
        output.seek(ifdStart)
        
        // Write entry count
        val entryCount = entries.size.toShort()
        // Accessing writeShort via Helper or manual byte logic... RandomAccessFile has writeShort (Big Endian usually?)
        // Java RAF random access file read/write primitives are generally Big Endian (DataInput/Output interface).
        // BUT TIFF 'II' specifies Little Endian.
        // So we must manually handle endianness or use a wrapper.
        // For simplicity in this snippet, implementing manual LE writeHelper.
        
        writeShortLE(entryCount)
        
        var nextDataOffset = ifdStart + 2 + (entries.size * 12) + 4 // Header + Count + Entries + NextIFD
        
        for (entry in entries) {
            writeShortLE(entry.tag.toShort())
            writeShortLE(entry.type)
            writeIntLE(entry.count)
            writeIntLE(entry.valueOrOffset) // If data > 4 bytes, this logic needs expansion to point to nextDataOffset
        }
        
        writeIntLE(0) // Next IFD (0)
        
        // For Strip data, we would write at nextDataOffset
    }
    
    private fun writeShortLE(value: Short) {
        output.write(value.toInt() and 0xFF)
        output.write((value.toInt() shr 8) and 0xFF)
    }
    
    private fun writeIntLE(value: Int) {
        output.write(value and 0xFF)
        output.write((value shr 8) and 0xFF)
        output.write((value shr 16) and 0xFF)
        output.write((value shr 24) and 0xFF)
    }
    
    fun writeStrip(data: ByteArray) {
        // Find end of IFD area
        val dataOffset = output.length().coerceAtLeast(8L + 2 + entries.size * 12 + 4)
        output.seek(dataOffset)
        output.write(data)
        
        // Update tags
        // StripOffsets (Tag 273)
        // StripByteCounts (Tag 279)
        // Need to loop entries, find them, and rewrite. 
        // Efficient way: store index?
        // Doing linear scan is fine for small IFD.
        
        val ifdStart = 8L
        
        for (i in entries.indices) {
            val entry = entries[i]
            if (entry.tag == 273) {
                // Update Offset
                val entryPos = ifdStart + 2 + (i * 12)
                output.seek(entryPos + 8) // Skip Tag (2), Type (2), Count (4) -> Offset (4)
                writeIntLE(dataOffset.toInt())
            }
            if (entry.tag == 279) {
                // Update ByteCount
                val entryPos = ifdStart + 2 + (i * 12)
                output.seek(entryPos + 8)
                writeIntLE(data.size)
            }
        }
    }
    
    fun close() {
        output.close()
    }
}

class DngExporter(private val context: Context) {
    fun exportFrame(
        rawBuffer: ByteArray, 
        width: Int, 
        height: Int, 
        bitDepth: Int,
        outputFile: File
    ) {
        val tiff = TiffWriter(outputFile)
        tiff.writeUncompressedRaw(width, height, bitDepth, ByteArray(0)) // Bayer pattern TODO
        tiff.writeStrip(rawBuffer)
        tiff.close()
    }
}
