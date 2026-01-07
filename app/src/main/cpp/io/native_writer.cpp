#include <jni.h>
#include <unistd.h>
#include <fcntl.h>
#include <android/log.h>

#define TAG "NativeWriter"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

class NativeWriterContext {
public:
    int fd;
    
    NativeWriterContext(int fileDescriptor) : fd(fileDescriptor) {
        // Optimize for sequential write - advise kernel not to cache heavily if possible
        // Or leave default. For USB SSDs, O_DIRECT might be too strict regarding alignment, 
        // so standard buffered write is usually fine if buffer is large.
        // posix_fadvise(fd, 0, 0, POSIX_FADV_SEQUENTIAL | POSIX_FADV_NOREUSE);
    }
    
    int writeBuffer(void* buffer, size_t size) {
        if (fd < 0) return -1;
        
        size_t written = 0;
        char* ptr = (char*)buffer;
        
        while (written < size) {
            ssize_t result = write(fd, ptr + written, size - written);
            if (result < 0) {
                LOGE("Write failed error: %d", errno);
                return -1;
            }
            written += result;
        }
        return (int)written;
    }
    
    void closeFile() {
        if (fd >= 0) {
            fsync(fd);
            // We usually don't close(fd) here if Java side owns PFD and will close it 
            // via PFD.close(). However, detached FD means WE own it.
            // UsbStorageManager said "detachFd()". So C++ MUST close it.
            close(fd);
            fd = -1;
        }
    }
};

extern "C"
JNIEXPORT void JNICALL
Java_com_raw_camera_storage_NativeWriter_init(JNIEnv *env, jobject thiz, jint fd) {
    NativeWriterContext* ctx = new NativeWriterContext(fd);
    
    // Store pointer in Java field "nativeHandle" (long)
    jclass clazz = env->GetObjectClass(thiz);
    jfieldID fid = env->GetFieldID(clazz, "nativeHandle", "J");
    env->SetLongField(thiz, fid, (jlong)ctx);
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_raw_camera_storage_NativeWriter_writeDirect(JNIEnv *env, jobject thiz, jobject byteBuffer, jint size) {
    jclass clazz = env->GetObjectClass(thiz);
    jfieldID fid = env->GetFieldID(clazz, "nativeHandle", "J");
    jlong handle = env->GetLongField(thiz, fid);
    NativeWriterContext* ctx = (NativeWriterContext*)handle;
    
    if (ctx == nullptr) return -1;
    
    void* bufferAddress = env->GetDirectBufferAddress(byteBuffer);
    if (bufferAddress == nullptr) {
        LOGE("Buffer is not direct!");
        return -1;
    }
    
    return ctx->writeBuffer(bufferAddress, size);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_raw_camera_storage_NativeWriter_close(JNIEnv *env, jobject thiz) {
    jclass clazz = env->GetObjectClass(thiz);
    jfieldID fid = env->GetFieldID(clazz, "nativeHandle", "J");
    jlong handle = env->GetLongField(thiz, fid);
    NativeWriterContext* ctx = (NativeWriterContext*)handle;
    
    if (ctx != nullptr) {
        ctx->closeFile();
        delete ctx;
        env->SetLongField(thiz, fid, 0);
    }
}
