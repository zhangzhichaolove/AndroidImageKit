package peak.chao.imagekit.app

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import peak.chao.imagekit.ImageFilter
import peak.chao.imagekit.ImageKit

/**
 * Compose demo screen showcasing all ImageKit features.
 */
@Composable
fun ComposeDemoScreen() {
    val context = LocalContext.current
    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                originalBitmap = ImageKit.prepareBitmap(bitmap)
                currentBitmap = ImageKit.prepareBitmap(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun applyOperation(operation: (Bitmap) -> Bitmap?) {
        currentBitmap?.let { bitmap ->
            val workingCopy = ImageKit.prepareBitmap(bitmap)
            operation(workingCopy)?.let {
                currentBitmap = it
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Image Preview Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                currentBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "预览",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } ?: Text(
                    text = "请选择一张图片开始",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pick Image Button
        Button(
            onClick = { pickImageLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("选择图片")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Reset Button
        OutlinedButton(
            onClick = {
                originalBitmap?.let {
                    currentBitmap = ImageKit.prepareBitmap(it)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("重置")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Basic Operations Section
        Text(
            text = "基础操作",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.toGrayscale(it) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("灰度")
            }
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.adjustQuality(it, 30) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("压缩")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Filters Section
        Text(
            text = "滤镜效果",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.applyFilter(it, ImageFilter.BLUR) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("模糊")
            }
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.applyFilter(it, ImageFilter.SHARPEN) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("锐化")
            }
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.applyFilter(it, ImageFilter.SEPIA) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("复古")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Adjustments Section
        Text(
            text = "调整",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.applyFilter(it, ImageFilter.BRIGHTNESS_UP) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("亮度 +")
            }
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.applyFilter(it, ImageFilter.BRIGHTNESS_DOWN) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("亮度 -")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.applyFilter(it, ImageFilter.CONTRAST_UP) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("对比度 +")
            }
            FilledTonalButton(
                onClick = { applyOperation { ImageKit.applyFilter(it, ImageFilter.CONTRAST_DOWN) } },
                modifier = Modifier.weight(1f)
            ) {
                Text("对比度 -")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Crop Section
        Text(
            text = "裁剪",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        FilledTonalButton(
            onClick = {
                currentBitmap?.let { bitmap ->
                    val cropWidth = bitmap.width / 2
                    val cropHeight = bitmap.height / 2
                    val x = (bitmap.width - cropWidth) / 2
                    val y = (bitmap.height - cropHeight) / 2
                    
                    ImageKit.crop(bitmap, x, y, cropWidth, cropHeight)?.let { cropped ->
                        currentBitmap = ImageKit.prepareBitmap(cropped)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("中心裁剪 (50%)")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
