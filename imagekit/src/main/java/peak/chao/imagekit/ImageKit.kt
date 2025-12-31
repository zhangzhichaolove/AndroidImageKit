package peak.chao.imagekit

import android.graphics.Bitmap

/**
 * ImageKit - Android Image Processing Library
 * 
 * Provides high-performance image processing operations implemented in C++.
 * All operations modify the bitmap in-place for better memory efficiency.
 * 
 * Usage example:
 * ```kotlin
 * val bitmap = // your mutable ARGB_8888 bitmap
 * ImageKit.toGrayscale(bitmap)
 * ImageKit.applyFilter(bitmap, ImageFilter.BLUR)
 * ```
 */
object ImageKit {

    /**
     * Get library version info.
     */
    fun getVersion(): String = ImageKitNative.stringFromJNI()

    /**
     * Convert an image to grayscale.
     * Uses luminance formula: 0.299*R + 0.587*G + 0.114*B
     * 
     * @param bitmap Mutable ARGB_8888 bitmap to convert
     * @return The same bitmap (modified in-place), or null if failed
     */
    fun toGrayscale(bitmap: Bitmap): Bitmap? {
        return if (ensureMutableArgb8888(bitmap) && ImageKitNative.nativeToGrayscale(bitmap)) {
            bitmap
        } else null
    }

    /**
     * Adjust image quality by reducing color precision.
     * Lower quality values result in more visible banding.
     * 
     * @param bitmap Mutable ARGB_8888 bitmap to adjust
     * @param quality Quality level (0-100, where 100 is original quality)
     * @return The same bitmap (modified in-place), or null if failed
     */
    fun adjustQuality(bitmap: Bitmap, quality: Int): Bitmap? {
        val clampedQuality = quality.coerceIn(0, 100)
        return if (ensureMutableArgb8888(bitmap) && ImageKitNative.nativeAdjustQuality(bitmap, clampedQuality)) {
            bitmap
        } else null
    }

    /**
     * Apply blur filter to an image.
     * 
     * @param bitmap Mutable ARGB_8888 bitmap to blur
     * @param radius Blur radius (1-10 recommended)
     * @return The same bitmap (modified in-place), or null if failed
     */
    fun blur(bitmap: Bitmap, radius: Int = 3): Bitmap? {
        val clampedRadius = radius.coerceIn(1, 10)
        return if (ensureMutableArgb8888(bitmap) && ImageKitNative.nativeApplyBlur(bitmap, clampedRadius)) {
            bitmap
        } else null
    }

    /**
     * Apply sharpen filter to an image.
     * 
     * @param bitmap Mutable ARGB_8888 bitmap to sharpen
     * @return The same bitmap (modified in-place), or null if failed
     */
    fun sharpen(bitmap: Bitmap): Bitmap? {
        return if (ensureMutableArgb8888(bitmap) && ImageKitNative.nativeApplySharpen(bitmap)) {
            bitmap
        } else null
    }

    /**
     * Apply sepia tone (vintage) filter to an image.
     * 
     * @param bitmap Mutable ARGB_8888 bitmap to apply sepia
     * @return The same bitmap (modified in-place), or null if failed
     */
    fun sepia(bitmap: Bitmap): Bitmap? {
        return if (ensureMutableArgb8888(bitmap) && ImageKitNative.nativeApplySepia(bitmap)) {
            bitmap
        } else null
    }

    /**
     * Adjust image brightness.
     * 
     * @param bitmap Mutable ARGB_8888 bitmap to adjust
     * @param delta Brightness adjustment (-255 to 255, positive = brighter)
     * @return The same bitmap (modified in-place), or null if failed
     */
    fun adjustBrightness(bitmap: Bitmap, delta: Int): Bitmap? {
        val clampedDelta = delta.coerceIn(-255, 255)
        return if (ensureMutableArgb8888(bitmap) && ImageKitNative.nativeAdjustBrightness(bitmap, clampedDelta)) {
            bitmap
        } else null
    }

    /**
     * Adjust image contrast.
     * 
     * @param bitmap Mutable ARGB_8888 bitmap to adjust
     * @param factor Contrast factor (0.0 to 2.0, where 1.0 = no change)
     * @return The same bitmap (modified in-place), or null if failed
     */
    fun adjustContrast(bitmap: Bitmap, factor: Float): Bitmap? {
        val clampedFactor = factor.coerceIn(0f, 2f)
        return if (ensureMutableArgb8888(bitmap) && ImageKitNative.nativeAdjustContrast(bitmap, clampedFactor)) {
            bitmap
        } else null
    }

    /**
     * Apply a predefined filter to an image.
     * 
     * @param bitmap Mutable ARGB_8888 bitmap to process
     * @param filter The filter to apply
     * @return The same bitmap (modified in-place), or null if failed
     */
    fun applyFilter(bitmap: Bitmap, filter: ImageFilter): Bitmap? {
        return if (ensureMutableArgb8888(bitmap) && ImageKitNative.nativeApplyFilter(bitmap, filter.ordinal)) {
            bitmap
        } else null
    }

    /**
     * Crop an image to a specified region.
     * This creates a new bitmap with the cropped content.
     * 
     * @param bitmap Source bitmap
     * @param x Left coordinate of crop region
     * @param y Top coordinate of crop region
     * @param width Width of crop region
     * @param height Height of crop region
     * @return New cropped bitmap, or null if parameters are invalid
     */
    fun crop(bitmap: Bitmap, x: Int, y: Int, width: Int, height: Int): Bitmap? {
        // Validate crop region
        if (x < 0 || y < 0 || width <= 0 || height <= 0) return null
        if (x + width > bitmap.width || y + height > bitmap.height) return null
        
        return try {
            Bitmap.createBitmap(bitmap, x, y, width, height)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Create a mutable copy of a bitmap in ARGB_8888 format.
     * Use this to prepare immutable bitmaps for processing.
     * 
     * @param bitmap Source bitmap
     * @return Mutable ARGB_8888 copy of the bitmap
     */
    fun prepareBitmap(bitmap: Bitmap): Bitmap {
        return bitmap.copy(Bitmap.Config.ARGB_8888, true)
    }

    /**
     * Check if a bitmap is suitable for native processing.
     */
    private fun ensureMutableArgb8888(bitmap: Bitmap): Boolean {
        return bitmap.isMutable && bitmap.config == Bitmap.Config.ARGB_8888
    }
}
