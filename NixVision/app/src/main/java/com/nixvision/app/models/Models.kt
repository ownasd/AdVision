package com.nixvision.app.models

/**
 * Represents a tool in the NixVision toolbox
 */
data class Tool(
    val id: String,
    val name: String,
    val description: String,
    val iconResId: Int,
    val accentColor: Int,
    val activityClass: Class<*>,
    var lastUsedTimestamp: Long = 0L,
    val isPremium: Boolean = false,
    val category: ToolCategory = ToolCategory.DETECTION
) {
    /**
     * Check if tool has been used
     */
    fun hasBeenUsed(): Boolean = lastUsedTimestamp > 0

    /**
     * Get formatted last used string
     */
    fun getLastUsedFormatted(context: android.content.Context): String {
        if (!hasBeenUsed()) return "Never used"
        
        val now = System.currentTimeMillis()
        val diff = now - lastUsedTimestamp
        
        return when {
            diff < 60_000 -> "Just now"
            diff < 3600_000 -> "${diff / 60_000} minutes ago"
            diff < 86400_000 -> "${diff / 3600_000} hours ago"
            else -> "${diff / 86400_000} days ago"
        }
    }
}

/**
 * Tool categories for organization
 */
enum class ToolCategory {
    DETECTION,
    SCANNING,
    ANALYSIS,
    UTILITY
}

/**
 * Detection result from camera processing
 */
data class DetectionResult(
    val label: String,
    val confidence: Float,
    val boundingBox: android.graphics.RectF? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val additionalData: Map<String, Any> = emptyMap()
) {
    /**
     * Get confidence as percentage
     */
    fun getConfidencePercentage(): Int = (confidence * 100).toInt()
    
    /**
     * Check if detection meets threshold
     */
    fun meetsThreshold(threshold: Float): Boolean = confidence >= threshold
}

/**
 * Shape detection result
 */
data class ShapeDetectionResult(
    val shapeType: ShapeType,
    val confidence: Float,
    val boundingBox: android.graphics.RectF,
    val contourPoints: List<android.graphics.PointF> = emptyList()
) {
    fun getLabel(): String = shapeType.displayName
}

enum class ShapeType(val displayName: String) {
    CIRCLE("Circle"),
    SQUARE("Square"),
    RECTANGLE("Rectangle"),
    TRIANGLE("Triangle"),
    UNKNOWN("Unknown")
}

/**
 * Color detection result
 */
data class ColorDetectionResult(
    val rgb: Int,
    val colorName: String,
    val confidence: Float,
    val boundingBox: android.graphics.RectF? = null
) {
    fun getRed(): Int = android.graphics.Color.red(rgb)
    fun getGreen(): Int = android.graphics.Color.green(rgb)
    fun getBlue(): Int = android.graphics.Color.blue(rgb)
    
    fun getRGBString(): String = "RGB(${getRed()}, ${getGreen()}, ${getBlue()})"
    
    fun getHexColor(): String = String.format("#%02X%02X%02X", getRed(), getGreen(), getBlue())
}

/**
 * Motion detection result
 */
data class MotionDetectionResult(
    val isMotionDetected: Boolean,
    val motionIntensity: Float,
    val motionRegions: List<android.graphics.RectF> = emptyList(),
    val frameDifference: Double = 0.0
)

/**
 * OCR Text recognition result
 */
data class OcrResult(
    val text: String,
    val confidence: Float = 1.0f,
    val boundingBox: android.graphics.Rect? = null,
    val lines: List<OcrLine> = emptyList()
) {
    data class OcrLine(
        val text: String,
        val confidence: Float,
        val boundingBox: android.graphics.Rect? = null
    )
    
    fun isEmpty(): Boolean = text.isBlank()
    
    fun getWordCount(): Int = text.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
}

/**
 * QR/Barcode scan result
 */
data class ScanResult(
    val rawValue: String,
    val format: ScanFormat,
    val displayValue: String? = null,
    val boundingBox: android.graphics.Rect? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getDisplayText(): String = displayValue ?: rawValue
}

enum class ScanFormat {
    QR_CODE,
    EAN_13,
    EAN_8,
    UPC_A,
    UPC_E,
    CODE_128,
    CODE_39,
    CODE_93,
    CODABAR,
    ITF,
    AZTEC,
    DATA_MATRIX,
    PDF_417,
    UNKNOWN
}

/**
 * Object detection result for TensorFlow Lite
 */
data class ObjectDetectionResult(
    val label: String,
    val confidence: Float,
    val boundingBox: android.graphics.RectF,
    val index: Int = 0
) {
    companion object {
        val COMMON_OBJECTS = listOf(
            "person", "bicycle", "car", "motorcycle", "airplane", "bus", "train", "truck", "boat",
            "traffic light", "fire hydrant", "stop sign", "parking meter", "bench", "bird", "cat",
            "dog", "horse", "sheep", "cow", "elephant", "bear", "zebra", "giraffe", "backpack",
            "umbrella", "handbag", "tie", "suitcase", "frisbee", "skis", "snowboard", "sports ball",
            "kite", "baseball bat", "baseball glove", "skateboard", "surfboard", "tennis racket",
            "bottle", "wine glass", "cup", "fork", "knife", "spoon", "bowl", "banana", "apple",
            "sandwich", "orange", "broccoli", "carrot", "hot dog", "pizza", "donut", "cake",
            "chair", "couch", "potted plant", "bed", "dining table", "toilet", "tv", "laptop",
            "mouse", "remote", "keyboard", "cell phone", "microwave", "oven", "toaster", "sink",
            "refrigerator", "book", "clock", "vase", "scissors", "teddy bear", "hair drier", "toothbrush"
        )
    }
}

/**
 * IR detection result
 */
data class IRDetectionResult(
    val isIRDetected: Boolean,
    val irIntensity: Float,
    val irLocations: List<android.graphics.PointF> = emptyList(),
    val brightnessThreshold: Float = 0.8f
)

/**
 * History entry for detections
 */
data class DetectionHistoryEntry(
    val id: Long = 0,
    val toolId: String,
    val toolName: String,
    val result: String,
    val confidence: Float,
    val imagePath: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val metadata: Map<String, String> = emptyMap()
) {
    fun getFormattedDate(): String {
        val sdf = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }
}

/**
 * Camera settings
 */
data class CameraSettings(
    val resolution: Resolution = Resolution.HD,
    val lensFacing: LensFacing = LensFacing.BACK,
    val flashMode: FlashMode = FlashMode.OFF,
    val enableImageAnalysis: Boolean = true,
    val targetFrameRate: Int = 30
) {
    enum class Resolution(val width: Int, val height: Int, val displayName: String) {
        SD(640, 480, "SD (480p)"),
        HD(1280, 720, "HD (720p)"),
        FHD(1920, 1080, "FHD (1080p)"),
        UHD(3840, 2160, "UHD (4K)")
    }
    
    enum class LensFacing {
        FRONT, BACK
    }
    
    enum class FlashMode {
        ON, OFF, AUTO
    }
}

/**
 * App preferences
 */
data class AppPreferences(
    val isDarkMode: Boolean = true,
    val autoSaveDetections: Boolean = false,
    val highQualityMode: Boolean = false,
    val enableNotifications: Boolean = true,
    val defaultConfidenceThreshold: Float = 0.5f,
    val maxHistoryEntries: Int = 100,
    val enableHapticFeedback: Boolean = true
)
