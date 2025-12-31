#ifndef IMAGE_PROCESSOR_H
#define IMAGE_PROCESSOR_H

#include <cstdint>

namespace imagekit {

// Filter types
enum class FilterType {
    BLUR = 0,
    SHARPEN = 1,
    SEPIA = 2,
    BRIGHTNESS_UP = 3,
    BRIGHTNESS_DOWN = 4,
    CONTRAST_UP = 5,
    CONTRAST_DOWN = 6
};

// ARGB pixel structure
struct Pixel {
    uint8_t a;
    uint8_t r;
    uint8_t g;
    uint8_t b;
};

// Image processing functions

/**
 * Convert image to grayscale using luminance formula
 * @param pixels Pointer to pixel data (ARGB_8888 format)
 * @param width Image width
 * @param height Image height
 * @param stride Row stride in bytes
 */
void toGrayscale(uint32_t* pixels, int width, int height, int stride);

/**
 * Adjust image quality (simulated compression by reducing color depth)
 * @param pixels Pointer to pixel data
 * @param width Image width
 * @param height Image height
 * @param stride Row stride in bytes
 * @param quality Quality level (0-100)
 */
void adjustQuality(uint32_t* pixels, int width, int height, int stride, int quality);

/**
 * Apply blur filter using box blur algorithm
 * @param pixels Pointer to pixel data
 * @param width Image width
 * @param height Image height
 * @param stride Row stride in bytes
 * @param radius Blur radius
 */
void applyBlur(uint32_t* pixels, int width, int height, int stride, int radius);

/**
 * Apply sharpen filter
 * @param pixels Pointer to pixel data
 * @param width Image width
 * @param height Image height
 * @param stride Row stride in bytes
 */
void applySharpen(uint32_t* pixels, int width, int height, int stride);

/**
 * Apply sepia tone filter
 * @param pixels Pointer to pixel data
 * @param width Image width
 * @param height Image height
 * @param stride Row stride in bytes
 */
void applySepia(uint32_t* pixels, int width, int height, int stride);

/**
 * Adjust brightness
 * @param pixels Pointer to pixel data
 * @param width Image width
 * @param height Image height
 * @param stride Row stride in bytes
 * @param delta Brightness adjustment (-255 to 255)
 */
void adjustBrightness(uint32_t* pixels, int width, int height, int stride, int delta);

/**
 * Adjust contrast
 * @param pixels Pointer to pixel data
 * @param width Image width
 * @param height Image height
 * @param stride Row stride in bytes
 * @param factor Contrast factor (0.0 to 2.0, 1.0 = no change)
 */
void adjustContrast(uint32_t* pixels, int width, int height, int stride, float factor);

/**
 * Apply filter by type
 * @param pixels Pointer to pixel data
 * @param width Image width
 * @param height Image height
 * @param stride Row stride in bytes
 * @param filterType Type of filter to apply
 */
void applyFilter(uint32_t* pixels, int width, int height, int stride, FilterType filterType);

// Helper functions
inline uint8_t clamp(int value) {
    return static_cast<uint8_t>(value < 0 ? 0 : (value > 255 ? 255 : value));
}

inline Pixel extractPixel(uint32_t color) {
    Pixel p;
    p.a = (color >> 24) & 0xFF;
    p.r = (color >> 16) & 0xFF;
    p.g = (color >> 8) & 0xFF;
    p.b = color & 0xFF;
    return p;
}

inline uint32_t packPixel(const Pixel& p) {
    return (static_cast<uint32_t>(p.a) << 24) |
           (static_cast<uint32_t>(p.r) << 16) |
           (static_cast<uint32_t>(p.g) << 8) |
           static_cast<uint32_t>(p.b);
}

inline uint32_t packPixel(uint8_t a, uint8_t r, uint8_t g, uint8_t b) {
    return (static_cast<uint32_t>(a) << 24) |
           (static_cast<uint32_t>(r) << 16) |
           (static_cast<uint32_t>(g) << 8) |
           static_cast<uint32_t>(b);
}

} // namespace imagekit

#endif // IMAGE_PROCESSOR_H
