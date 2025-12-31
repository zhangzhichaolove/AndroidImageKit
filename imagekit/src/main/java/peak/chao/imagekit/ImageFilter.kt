package peak.chao.imagekit

/**
 * Available image filters.
 */
enum class ImageFilter {
    /** Blur filter with radius 3 */
    BLUR,
    /** Sharpen filter using convolution kernel */
    SHARPEN,
    /** Sepia tone vintage effect */
    SEPIA,
    /** Increase brightness by 30 */
    BRIGHTNESS_UP,
    /** Decrease brightness by 30 */
    BRIGHTNESS_DOWN,
    /** Increase contrast by factor 1.3 */
    CONTRAST_UP,
    /** Decrease contrast by factor 0.7 */
    CONTRAST_DOWN
}
