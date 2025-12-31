package peak.chao.imagekit

import android.graphics.Bitmap

/**
 * Native library interface for ImageKit image processing.
 * This class provides direct access to C++ image processing functions.
 */
internal object ImageKitNative {

    init {
        System.loadLibrary("imagekit")
    }

    /**
     * Get a test string from native code.
     */
    external fun stringFromJNI(): String

    /**
     * Convert bitmap to grayscale.
     * @param bitmap Mutable ARGB_8888 bitmap to modify
     * @return true if successful
     */
    external fun nativeToGrayscale(bitmap: Bitmap): Boolean

    /**
     * Adjust image quality (reduces color precision).
     * @param bitmap Mutable ARGB_8888 bitmap to modify
     * @param quality Quality level (0-100)
     * @return true if successful
     */
    external fun nativeAdjustQuality(bitmap: Bitmap, quality: Int): Boolean

    /**
     * Apply blur filter.
     * @param bitmap Mutable ARGB_8888 bitmap to modify
     * @param radius Blur radius
     * @return true if successful
     */
    external fun nativeApplyBlur(bitmap: Bitmap, radius: Int): Boolean

    /**
     * Apply sharpen filter.
     * @param bitmap Mutable ARGB_8888 bitmap to modify
     * @return true if successful
     */
    external fun nativeApplySharpen(bitmap: Bitmap): Boolean

    /**
     * Apply sepia tone filter.
     * @param bitmap Mutable ARGB_8888 bitmap to modify
     * @return true if successful
     */
    external fun nativeApplySepia(bitmap: Bitmap): Boolean

    /**
     * Adjust brightness.
     * @param bitmap Mutable ARGB_8888 bitmap to modify
     * @param delta Brightness adjustment (-255 to 255)
     * @return true if successful
     */
    external fun nativeAdjustBrightness(bitmap: Bitmap, delta: Int): Boolean

    /**
     * Adjust contrast.
     * @param bitmap Mutable ARGB_8888 bitmap to modify
     * @param factor Contrast factor (0.0 to 2.0, 1.0 = no change)
     * @return true if successful
     */
    external fun nativeAdjustContrast(bitmap: Bitmap, factor: Float): Boolean

    /**
     * Apply filter by type.
     * @param bitmap Mutable ARGB_8888 bitmap to modify
     * @param filterType Filter type ordinal
     * @return true if successful
     */
    external fun nativeApplyFilter(bitmap: Bitmap, filterType: Int): Boolean
}
