#include <jni.h>
#include <string>
#include <android/bitmap.h>
#include <android/log.h>
#include "image_processor.h"

#define LOG_TAG "ImageKit"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

extern "C" {

JNIEXPORT jstring JNICALL
Java_peak_chao_imagekit_ImageKitNative_stringFromJNI(
        JNIEnv *env,
        jobject /* this */) {
    std::string hello = "Hello from ImageKit C++";
    return env->NewStringUTF(hello.c_str());
}

JNIEXPORT jboolean JNICALL
Java_peak_chao_imagekit_ImageKitNative_nativeToGrayscale(
        JNIEnv *env,
        jobject /* this */,
        jobject bitmap) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) {
        LOGE("Failed to get bitmap info");
        return JNI_FALSE;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Bitmap format is not RGBA_8888");
        return JNI_FALSE;
    }
    
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) {
        LOGE("Failed to lock pixels");
        return JNI_FALSE;
    }
    
    imagekit::toGrayscale(
        static_cast<uint32_t*>(pixels),
        info.width,
        info.height,
        info.stride
    );
    
    AndroidBitmap_unlockPixels(env, bitmap);
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_peak_chao_imagekit_ImageKitNative_nativeAdjustQuality(
        JNIEnv *env,
        jobject /* this */,
        jobject bitmap,
        jint quality) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) {
        LOGE("Failed to get bitmap info");
        return JNI_FALSE;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Bitmap format is not RGBA_8888");
        return JNI_FALSE;
    }
    
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) {
        LOGE("Failed to lock pixels");
        return JNI_FALSE;
    }
    
    imagekit::adjustQuality(
        static_cast<uint32_t*>(pixels),
        info.width,
        info.height,
        info.stride,
        quality
    );
    
    AndroidBitmap_unlockPixels(env, bitmap);
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_peak_chao_imagekit_ImageKitNative_nativeApplyBlur(
        JNIEnv *env,
        jobject /* this */,
        jobject bitmap,
        jint radius) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) {
        LOGE("Failed to get bitmap info");
        return JNI_FALSE;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Bitmap format is not RGBA_8888");
        return JNI_FALSE;
    }
    
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) {
        LOGE("Failed to lock pixels");
        return JNI_FALSE;
    }
    
    imagekit::applyBlur(
        static_cast<uint32_t*>(pixels),
        info.width,
        info.height,
        info.stride,
        radius
    );
    
    AndroidBitmap_unlockPixels(env, bitmap);
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_peak_chao_imagekit_ImageKitNative_nativeApplySharpen(
        JNIEnv *env,
        jobject /* this */,
        jobject bitmap) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) {
        LOGE("Failed to get bitmap info");
        return JNI_FALSE;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Bitmap format is not RGBA_8888");
        return JNI_FALSE;
    }
    
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) {
        LOGE("Failed to lock pixels");
        return JNI_FALSE;
    }
    
    imagekit::applySharpen(
        static_cast<uint32_t*>(pixels),
        info.width,
        info.height,
        info.stride
    );
    
    AndroidBitmap_unlockPixels(env, bitmap);
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_peak_chao_imagekit_ImageKitNative_nativeApplySepia(
        JNIEnv *env,
        jobject /* this */,
        jobject bitmap) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) {
        LOGE("Failed to get bitmap info");
        return JNI_FALSE;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Bitmap format is not RGBA_8888");
        return JNI_FALSE;
    }
    
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) {
        LOGE("Failed to lock pixels");
        return JNI_FALSE;
    }
    
    imagekit::applySepia(
        static_cast<uint32_t*>(pixels),
        info.width,
        info.height,
        info.stride
    );
    
    AndroidBitmap_unlockPixels(env, bitmap);
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_peak_chao_imagekit_ImageKitNative_nativeAdjustBrightness(
        JNIEnv *env,
        jobject /* this */,
        jobject bitmap,
        jint delta) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) {
        LOGE("Failed to get bitmap info");
        return JNI_FALSE;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Bitmap format is not RGBA_8888");
        return JNI_FALSE;
    }
    
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) {
        LOGE("Failed to lock pixels");
        return JNI_FALSE;
    }
    
    imagekit::adjustBrightness(
        static_cast<uint32_t*>(pixels),
        info.width,
        info.height,
        info.stride,
        delta
    );
    
    AndroidBitmap_unlockPixels(env, bitmap);
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_peak_chao_imagekit_ImageKitNative_nativeAdjustContrast(
        JNIEnv *env,
        jobject /* this */,
        jobject bitmap,
        jfloat factor) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) {
        LOGE("Failed to get bitmap info");
        return JNI_FALSE;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Bitmap format is not RGBA_8888");
        return JNI_FALSE;
    }
    
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) {
        LOGE("Failed to lock pixels");
        return JNI_FALSE;
    }
    
    imagekit::adjustContrast(
        static_cast<uint32_t*>(pixels),
        info.width,
        info.height,
        info.stride,
        factor
    );
    
    AndroidBitmap_unlockPixels(env, bitmap);
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_peak_chao_imagekit_ImageKitNative_nativeApplyFilter(
        JNIEnv *env,
        jobject /* this */,
        jobject bitmap,
        jint filterType) {
    
    AndroidBitmapInfo info;
    void* pixels;
    
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) {
        LOGE("Failed to get bitmap info");
        return JNI_FALSE;
    }
    
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Bitmap format is not RGBA_8888");
        return JNI_FALSE;
    }
    
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) {
        LOGE("Failed to lock pixels");
        return JNI_FALSE;
    }
    
    imagekit::applyFilter(
        static_cast<uint32_t*>(pixels),
        info.width,
        info.height,
        info.stride,
        static_cast<imagekit::FilterType>(filterType)
    );
    
    AndroidBitmap_unlockPixels(env, bitmap);
    return JNI_TRUE;
}

} // extern "C"