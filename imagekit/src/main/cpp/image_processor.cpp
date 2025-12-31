#include "image_processor.h"
#include <cstring>
#include <cmath>
#include <algorithm>
#include <vector>

namespace imagekit {

void toGrayscale(uint32_t* pixels, int width, int height, int stride) {
    int stridePixels = stride / 4;
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            uint32_t* pixel = pixels + y * stridePixels + x;
            Pixel p = extractPixel(*pixel);
            
            // Luminance formula: 0.299*R + 0.587*G + 0.114*B
            uint8_t gray = static_cast<uint8_t>(0.299f * p.r + 0.587f * p.g + 0.114f * p.b);
            *pixel = packPixel(p.a, gray, gray, gray);
        }
    }
}

void adjustQuality(uint32_t* pixels, int width, int height, int stride, int quality) {
    // Simulate compression by reducing color precision
    // Lower quality = fewer color levels
    int stridePixels = stride / 4;
    int levels = 2 + (quality * 254) / 100; // 2-256 levels based on quality
    float step = 256.0f / levels;
    
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            uint32_t* pixel = pixels + y * stridePixels + x;
            Pixel p = extractPixel(*pixel);
            
            // Quantize each channel
            p.r = static_cast<uint8_t>(std::round(p.r / step) * step);
            p.g = static_cast<uint8_t>(std::round(p.g / step) * step);
            p.b = static_cast<uint8_t>(std::round(p.b / step) * step);
            
            *pixel = packPixel(p);
        }
    }
}

void applyBlur(uint32_t* pixels, int width, int height, int stride, int radius) {
    int stridePixels = stride / 4;
    std::vector<uint32_t> temp(width * height);
    
    // Copy original pixels
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            temp[y * width + x] = pixels[y * stridePixels + x];
        }
    }
    
    // Box blur - horizontal pass then vertical pass
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            int sumR = 0, sumG = 0, sumB = 0, sumA = 0;
            int count = 0;
            
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    int nx = x + dx;
                    int ny = y + dy;
                    
                    if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                        Pixel p = extractPixel(temp[ny * width + nx]);
                        sumA += p.a;
                        sumR += p.r;
                        sumG += p.g;
                        sumB += p.b;
                        count++;
                    }
                }
            }
            
            pixels[y * stridePixels + x] = packPixel(
                static_cast<uint8_t>(sumA / count),
                static_cast<uint8_t>(sumR / count),
                static_cast<uint8_t>(sumG / count),
                static_cast<uint8_t>(sumB / count)
            );
        }
    }
}

void applySharpen(uint32_t* pixels, int width, int height, int stride) {
    int stridePixels = stride / 4;
    std::vector<uint32_t> temp(width * height);
    
    // Copy original pixels
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            temp[y * width + x] = pixels[y * stridePixels + x];
        }
    }
    
    // Sharpen kernel: [0, -1, 0], [-1, 5, -1], [0, -1, 0]
    const int kernel[3][3] = {
        {0, -1, 0},
        {-1, 5, -1},
        {0, -1, 0}
    };
    
    for (int y = 1; y < height - 1; y++) {
        for (int x = 1; x < width - 1; x++) {
            int sumR = 0, sumG = 0, sumB = 0;
            uint8_t alpha = extractPixel(temp[y * width + x]).a;
            
            for (int ky = -1; ky <= 1; ky++) {
                for (int kx = -1; kx <= 1; kx++) {
                    Pixel p = extractPixel(temp[(y + ky) * width + (x + kx)]);
                    int k = kernel[ky + 1][kx + 1];
                    sumR += p.r * k;
                    sumG += p.g * k;
                    sumB += p.b * k;
                }
            }
            
            pixels[y * stridePixels + x] = packPixel(
                alpha,
                clamp(sumR),
                clamp(sumG),
                clamp(sumB)
            );
        }
    }
}

void applySepia(uint32_t* pixels, int width, int height, int stride) {
    int stridePixels = stride / 4;
    
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            uint32_t* pixel = pixels + y * stridePixels + x;
            Pixel p = extractPixel(*pixel);
            
            // Sepia transformation matrix
            int newR = static_cast<int>(0.393f * p.r + 0.769f * p.g + 0.189f * p.b);
            int newG = static_cast<int>(0.349f * p.r + 0.686f * p.g + 0.168f * p.b);
            int newB = static_cast<int>(0.272f * p.r + 0.534f * p.g + 0.131f * p.b);
            
            *pixel = packPixel(p.a, clamp(newR), clamp(newG), clamp(newB));
        }
    }
}

void adjustBrightness(uint32_t* pixels, int width, int height, int stride, int delta) {
    int stridePixels = stride / 4;
    
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            uint32_t* pixel = pixels + y * stridePixels + x;
            Pixel p = extractPixel(*pixel);
            
            *pixel = packPixel(
                p.a,
                clamp(p.r + delta),
                clamp(p.g + delta),
                clamp(p.b + delta)
            );
        }
    }
}

void adjustContrast(uint32_t* pixels, int width, int height, int stride, float factor) {
    int stridePixels = stride / 4;
    
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            uint32_t* pixel = pixels + y * stridePixels + x;
            Pixel p = extractPixel(*pixel);
            
            // Apply contrast: newValue = (value - 128) * factor + 128
            int newR = static_cast<int>((p.r - 128) * factor + 128);
            int newG = static_cast<int>((p.g - 128) * factor + 128);
            int newB = static_cast<int>((p.b - 128) * factor + 128);
            
            *pixel = packPixel(p.a, clamp(newR), clamp(newG), clamp(newB));
        }
    }
}

void applyFilter(uint32_t* pixels, int width, int height, int stride, FilterType filterType) {
    switch (filterType) {
        case FilterType::BLUR:
            applyBlur(pixels, width, height, stride, 3);
            break;
        case FilterType::SHARPEN:
            applySharpen(pixels, width, height, stride);
            break;
        case FilterType::SEPIA:
            applySepia(pixels, width, height, stride);
            break;
        case FilterType::BRIGHTNESS_UP:
            adjustBrightness(pixels, width, height, stride, 30);
            break;
        case FilterType::BRIGHTNESS_DOWN:
            adjustBrightness(pixels, width, height, stride, -30);
            break;
        case FilterType::CONTRAST_UP:
            adjustContrast(pixels, width, height, stride, 1.3f);
            break;
        case FilterType::CONTRAST_DOWN:
            adjustContrast(pixels, width, height, stride, 0.7f);
            break;
    }
}

} // namespace imagekit
