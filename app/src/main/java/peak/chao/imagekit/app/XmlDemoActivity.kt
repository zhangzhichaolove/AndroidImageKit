package peak.chao.imagekit.app

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import peak.chao.imagekit.ImageFilter
import peak.chao.imagekit.ImageKit
import peak.chao.imagekit.app.databinding.ActivityXmlDemoBinding
import peak.chao.imagekit.app.databinding.DialogCompressionCompareBinding
import java.io.ByteArrayOutputStream

/**
 * Demo Activity using traditional XML layouts.
 * Demonstrates all ImageKit features with button-based interactions.
 */
class XmlDemoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityXmlDemoBinding
    
    private var originalBitmap: Bitmap? = null
    private var currentBitmap: Bitmap? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { loadImage(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityXmlDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {
            btnPickImage.setOnClickListener {
                pickImage.launch("image/*")
            }

            btnReset.setOnClickListener {
                resetImage()
            }

            btnSave.setOnClickListener {
                saveImageToGallery()
            }

            // Basic Operations
            btnGrayscale.setOnClickListener {
                applyOperation { ImageKit.toGrayscale(it) }
            }

            btnCompress.setOnClickListener {
                showCompressionDialog()
            }

            // Filters
            btnBlur.setOnClickListener {
                applyOperation { ImageKit.applyFilter(it, ImageFilter.BLUR) }
            }

            btnSharpen.setOnClickListener {
                applyOperation { ImageKit.applyFilter(it, ImageFilter.SHARPEN) }
            }

            btnSepia.setOnClickListener {
                applyOperation { ImageKit.applyFilter(it, ImageFilter.SEPIA) }
            }

            // Adjustments
            btnBrightnessUp.setOnClickListener {
                applyOperation { ImageKit.applyFilter(it, ImageFilter.BRIGHTNESS_UP) }
            }

            btnBrightnessDown.setOnClickListener {
                applyOperation { ImageKit.applyFilter(it, ImageFilter.BRIGHTNESS_DOWN) }
            }

            btnContrastUp.setOnClickListener {
                applyOperation { ImageKit.applyFilter(it, ImageFilter.CONTRAST_UP) }
            }

            btnContrastDown.setOnClickListener {
                applyOperation { ImageKit.applyFilter(it, ImageFilter.CONTRAST_DOWN) }
            }

            // Crop
            btnCrop.setOnClickListener {
                currentBitmap?.let { bitmap ->
                    val cropWidth = bitmap.width / 2
                    val cropHeight = bitmap.height / 2
                    val x = (bitmap.width - cropWidth) / 2
                    val y = (bitmap.height - cropHeight) / 2
                    
                    ImageKit.crop(bitmap, x, y, cropWidth, cropHeight)?.let { cropped ->
                        currentBitmap = ImageKit.prepareBitmap(cropped)
                        updateImagePreview()
                    }
                } ?: showToast("Please pick an image first")
            }
        }
    }

    private fun showCompressionDialog() {
        val bitmap = currentBitmap ?: run {
            showToast("Please pick an image first")
            return
        }

        val dialogBinding = DialogCompressionCompareBinding.inflate(layoutInflater)
        
        // Store compressed bitmap for applying later
        var compressedBitmap: Bitmap? = null
        
        // Calculate and display original size
        val originalSize = estimateJpegSize(bitmap, 100)
        dialogBinding.imageOriginal.setImageBitmap(bitmap)
        dialogBinding.textOriginalSize.text = getString(R.string.original_size, formatFileSize(originalSize))
        
        // Function to update compressed preview
        fun updateCompressedPreview(quality: Int) {
            val workingCopy = ImageKit.prepareBitmap(bitmap)
            ImageKit.adjustQuality(workingCopy, quality)
            compressedBitmap = workingCopy
            
            val compressedSize = estimateJpegSize(workingCopy, quality)
            dialogBinding.imageCompressed.setImageBitmap(workingCopy)
            dialogBinding.textCompressedSize.text = getString(R.string.compressed_size, formatFileSize(compressedSize))
            dialogBinding.textQuality.text = getString(R.string.quality, quality)
        }
        
        // Initial preview with default quality
        updateCompressedPreview(30)
        dialogBinding.textQuality.text = getString(R.string.quality, 30)
        
        // Quality slider listener
        dialogBinding.sliderQuality.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                updateCompressedPreview(value.toInt())
            }
        }
        
        // Create dialog
        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .create()
        
        // Button click handlers
        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        dialogBinding.btnApply.setOnClickListener {
            compressedBitmap?.let {
                currentBitmap = it
                updateImagePreview()
            }
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    /**
     * Estimate JPEG file size for a bitmap at given quality
     */
    private fun estimateJpegSize(bitmap: Bitmap, quality: Int): Long {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        return stream.size().toLong()
    }
    
    /**
     * Format file size to human readable string
     */
    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
            bytes >= 1024 -> String.format("%.1f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }
    
    /**
     * Save the current processed image to gallery
     */
    private fun saveImageToGallery() {
        val bitmap = currentBitmap ?: run {
            showToast(getString(R.string.pick_image))
            return
        }
        
        try {
            val filename = "ImageKit_${System.currentTimeMillis()}.jpg"
            
            val savedUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ use MediaStore
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ImageKit")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                
                val uri = contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, 
                    contentValues
                )
                
                uri?.let {
                    contentResolver.openOutputStream(it)?.use { stream ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
                    }
                    
                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    contentResolver.update(it, contentValues, null, null)
                }
                
                uri
            } else {
                // Legacy storage for Android 9 and below
                @Suppress("DEPRECATION")
                val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val imageKitDir = java.io.File(imagesDir, "ImageKit")
                if (!imageKitDir.exists()) imageKitDir.mkdirs()
                
                val file = java.io.File(imageKitDir, filename)
                java.io.FileOutputStream(file).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
                }
                
                // Notify media scanner
                MediaStore.Images.Media.insertImage(
                    contentResolver, 
                    file.absolutePath, 
                    filename, 
                    "Processed by ImageKit"
                )
                
                Uri.fromFile(file)
            }
            
            if (savedUri != null) {
                showToast(getString(R.string.save_success))
            } else {
                showToast(getString(R.string.save_failed))
            }
        } catch (e: Exception) {
            showToast("${getString(R.string.save_failed)}: ${e.message}")
        }
    }

    private fun loadImage(uri: Uri) {
        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = true
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            }
            
            originalBitmap = ImageKit.prepareBitmap(bitmap)
            currentBitmap = ImageKit.prepareBitmap(bitmap)
            updateImagePreview()
        } catch (e: Exception) {
            showToast("Failed to load image: ${e.message}")
        }
    }

    private fun resetImage() {
        originalBitmap?.let {
            currentBitmap = ImageKit.prepareBitmap(it)
            updateImagePreview()
        } ?: showToast("No image to reset")
    }

    private fun applyOperation(operation: (Bitmap) -> Bitmap?) {
        currentBitmap?.let { bitmap ->
            // Create a working copy
            val workingCopy = ImageKit.prepareBitmap(bitmap)
            operation(workingCopy)?.let {
                currentBitmap = it
                updateImagePreview()
            } ?: showToast("Operation failed")
        } ?: showToast("Please pick an image first")
    }

    private fun updateImagePreview() {
        binding.imagePreview.setImageBitmap(currentBitmap)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

