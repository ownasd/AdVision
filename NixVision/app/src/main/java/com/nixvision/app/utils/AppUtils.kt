package com.nixvision.app.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * Utility object for common operations
 */
object AppUtils {

    private const val TAG = "AppUtils"

    /**
     * Copy text to clipboard
     */
    fun copyToClipboard(context: Context, text: String, label: String = "NixVision") {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText(label, text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to copy", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Get text from clipboard
     */
    fun getFromClipboard(context: Context): String? {
        return try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.primaryClip?.getItemAt(0)?.text?.toString()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Save bitmap to file
     */
    fun saveBitmapToFile(context: Context, bitmap: Bitmap, filename: String? = null): File? {
        return try {
            val imagesDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "NixVision"
            )
            
            if (!imagesDir.exists()) {
                imagesDir.mkdirs()
            }

            val actualFilename = filename ?: "IMG_${getTimestamp()}.jpg"
            val file = File(imagesDir, actualFilename)
            
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            
            // Notify media scanner
            notifyMediaScanner(context, file)
            
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Save text to file
     */
    fun saveTextToFile(context: Context, text: String, filename: String? = null): File? {
        return try {
            val documentsDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "NixVision"
            )
            
            if (!documentsDir.exists()) {
                documentsDir.mkdirs()
            }

            val actualFilename = filename ?: "report_${getTimestamp()}.txt"
            val file = File(documentsDir, actualFilename)
            
            file.writeText(text)
            
            // Notify media scanner
            notifyMediaScanner(context, file)
            
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Export detection results to CSV
     */
    fun exportToCsv(context: Context, data: List<Map<String, Any>>, filename: String? = null): File? {
        return try {
            if (data.isEmpty()) return null
            
            val documentsDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "NixVision"
            )
            
            if (!documentsDir.exists()) {
                documentsDir.mkdirs()
            }

            val actualFilename = filename ?: "export_${getTimestamp()}.csv"
            val file = File(documentsDir, actualFilename)
            
            val headers = data.first().keys.joinToString(",")
            val rows = data.map { row ->
                row.values.joinToString(",") { value ->
                    when (value) {
                        is String -> "\"${value.replace("\"", "\"\"")}\""
                        else -> value.toString()
                    }
                }
            }.joinToString("\n")
            
            file.writeText("$headers\n$rows")
            
            notifyMediaScanner(context, file)
            
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Share a file
     */
    fun shareFile(context: Context, file: File, mimeType: String = "*/*") {
        try {
            val uri = getFileUri(context, file)
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(android.content.Intent.createChooser(intent, "Share"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to share", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Get URI for file using FileProvider
     */
    fun getFileUri(context: Context, file: File): Uri {
        return androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    /**
     * Notify media scanner about new file
     */
    private fun notifyMediaScanner(context: Context, file: File) {
        try {
            val mediaScanIntent = android.content.Intent(android.content.Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
            mediaScanIntent.data = Uri.fromFile(file)
            context.sendBroadcast(mediaScanIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Get current timestamp string
     */
    fun getTimestamp(): String {
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        return sdf.format(Date())
    }

    /**
     * Format file size
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }

    /**
     * Calculate FPS from frame timestamps
     */
    fun calculateFps(frameTimestamps: MutableList<Long>): Float {
        if (frameTimestamps.size < 2) return 0f
        
        val now = System.currentTimeMillis()
        // Remove old timestamps (older than 1 second)
        frameTimestamps.removeAll { now - it > 1000 }
        
        return frameTimestamps.size.toFloat()
    }

    /**
     * Check if storage permission is granted
     */
    fun hasStoragePermission(context: Context): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.READ_MEDIA_IMAGES) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            context.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Request storage permission
     */
    fun requestStoragePermission(activity: androidx.activity.ComponentActivity, requestCode: Int) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            activity.requestPermissions(
                arrayOf(
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO
                ),
                requestCode
            )
        } else {
            activity.requestPermissions(
                arrayOf(
                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                requestCode
            )
        }
    }

    /**
     * Convert dp to pixels
     */
    fun dpToPx(context: Context, dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }

    /**
     * Convert pixels to dp
     */
    fun pxToDp(context: Context, px: Int): Int {
        return (px / context.resources.displayMetrics.density).toInt()
    }

    /**
     * Get color name from RGB values
     */
    fun getColorName(r: Int, g: Int, b: Int): String {
        // Simple color naming based on dominant channel
        return when {
            r > 200 && g > 200 && b > 200 -> "White"
            r < 50 && g < 50 && b < 50 -> "Black"
            r > 200 && g < 100 && b < 100 -> "Red"
            r < 100 && g > 200 && b < 100 -> "Green"
            r < 100 && g < 100 && b > 200 -> "Blue"
            r > 200 && g > 200 && b < 100 -> "Yellow"
            r > 200 && g < 100 && b > 200 -> "Magenta"
            r < 100 && g > 200 && b > 200 -> "Cyan"
            r > 150 && g > 100 && b < 100 -> "Orange"
            r > 150 && g < 100 && b > 150 -> "Purple"
            else -> "Mixed Color"
        }
    }

    /**
     * Vibrate device (haptic feedback)
     */
    fun vibrate(context: Context, durationMs: Long = 50) {
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(android.os.VibrationEffect.createOneShot(durationMs, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Show toast message
     */
    fun showToast(context: Context, message: String, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(context, message, duration).show()
    }
}
