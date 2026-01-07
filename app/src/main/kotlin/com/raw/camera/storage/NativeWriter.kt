package com.raw.camera.storage

/**
 * JNI Helper for writing directly to a File Descriptor from C++.
 * This bypasses the Java Heap and Stream overhead.
 */
class NativeWriter {

    // Helper to load the library "raw_camera_io"
    companion object {
        init {
            System.loadLibrary("raw_camera_io")
        }
    }

    private var nativeHandle: Long = 0

    /**
     * Initializes the native writer with a Linux File Descriptor.
     * @param fd The file descriptor obtained from UsbStorageManager.
     */
    external fun init(fd: Int)

    /**
     * Writes specific buffer to the file.
     * @param data Direct ByteBuffer (allocated via allocateDirect)
     * @param size Number of bytes to write
     */
    external fun writeDirect(data: java.nio.ByteBuffer, size: Int): Int

    /**
     * Closes the FD native side (if needed) or just cleans up structures.
     * Note: ParcelFileDescriptor owner usually allows us to just close the PFD in Java,
     * but we might need to fsync() in C++ first.
     */
    external fun close()
}
