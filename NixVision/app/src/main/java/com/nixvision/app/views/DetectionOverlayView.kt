package com.nixvision.app.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.nixvision.app.models.*

/**
 * Custom view for drawing detection overlays on camera preview
 */
class DetectionOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val boundingBoxPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = Color.parseColor("#00E5FF")
        strokeCap = Paint.Cap.ROUND
    }

    private val labelBgPaint = Paint().apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#CC00E5FF")
    }

    private val labelTextPaint = Paint().apply {
        color = Color.BLACK
        textSize = 36f
        typeface = Typeface.DEFAULT_BOLD
    }

    private val pointPaint = Paint().apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#FF9100")
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }

    private val motionRegionPaint = Paint().apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#40FF5252")
    }

    private var detections: List<DetectionResult> = emptyList()
    private var shapeDetections: List<ShapeDetectionResult> = emptyList()
    private var colorDetections: List<ColorDetectionResult> = emptyList()
    private var objectDetections: List<ObjectDetectionResult> = emptyList()
    private var irLocations: List<PointF> = emptyList()
    private var motionRegions: List<RectF> = emptyList()
    private var overlayMode: OverlayMode = OverlayMode.NONE

    enum class OverlayMode {
        NONE,
        OBJECT_DETECTION,
        SHAPE_DETECTION,
        COLOR_DETECTION,
        IR_DETECTION,
        MOTION_DETECTION,
        QR_SCAN
    }

    fun setOverlayMode(mode: OverlayMode) {
        overlayMode = mode
        invalidate()
    }

    fun setObjectDetections(detections: List<ObjectDetectionResult>) {
        this.objectDetections = detections
        overlayMode = OverlayMode.OBJECT_DETECTION
        invalidate()
    }

    fun setShapeDetections(detections: List<ShapeDetectionResult>) {
        this.shapeDetections = detections
        overlayMode = OverlayMode.SHAPE_DETECTION
        invalidate()
    }

    fun setColorDetections(detections: List<ColorDetectionResult>) {
        this.colorDetections = detections
        overlayMode = OverlayMode.COLOR_DETECTION
        invalidate()
    }

    fun setIRDetections(locations: List<PointF>) {
        this.irLocations = locations
        overlayMode = OverlayMode.IR_DETECTION
        invalidate()
    }

    fun setMotionRegions(regions: List<RectF>) {
        this.motionRegions = regions
        overlayMode = OverlayMode.MOTION_DETECTION
        invalidate()
    }

    fun clearDetections() {
        detections = emptyList()
        shapeDetections = emptyList()
        colorDetections = emptyList()
        objectDetections = emptyList()
        irLocations = emptyList()
        motionRegions = emptyList()
        overlayMode = OverlayMode.NONE
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        when (overlayMode) {
            OverlayMode.OBJECT_DETECTION -> drawObjectDetections(canvas)
            OverlayMode.SHAPE_DETECTION -> drawShapeDetections(canvas)
            OverlayMode.COLOR_DETECTION -> drawColorDetections(canvas)
            OverlayMode.IR_DETECTION -> drawIRDetections(canvas)
            OverlayMode.MOTION_DETECTION -> drawMotionRegions(canvas)
            else -> {}
        }
    }

    private fun drawObjectDetections(canvas: Canvas) {
        for (detection in objectDetections) {
            val rect = scaleRect(detection.boundingBox)
            
            // Draw bounding box
            boundingBoxPaint.color = getAccentColorForLabel(detection.label)
            canvas.drawRect(rect, boundingBoxPaint)

            // Draw label background
            val label = "${detection.label} ${detection.getConfidencePercentage()}%"
            val labelBounds = Rect()
            labelTextPaint.getTextBounds(label, 0, label.length, labelBounds)
            
            val labelRect = RectF(
                rect.left,
                rect.top - labelBounds.height() - 16f,
                rect.left + labelBounds.width() + 16f,
                rect.top
            )
            canvas.drawRect(labelRect, labelBgPaint)

            // Draw label text
            canvas.drawText(label, rect.left + 8f, rect.top - 8f, labelTextPaint)
        }
    }

    private fun drawShapeDetections(canvas: Canvas) {
        for (detection in shapeDetections) {
            val rect = scaleRect(detection.boundingBox)
            
            boundingBoxPaint.color = getAccentColorForShape(detection.shapeType)
            
            when (detection.shapeType) {
                ShapeType.CIRCLE -> {
                    val radius = (rect.width() + rect.height()) / 4
                    val centerX = rect.centerX()
                    val centerY = rect.centerY()
                    canvas.drawCircle(centerX, centerY, radius, boundingBoxPaint)
                }
                ShapeType.SQUARE, ShapeType.RECTANGLE -> {
                    canvas.drawRect(rect, boundingBoxPaint)
                }
                ShapeType.TRIANGLE -> {
                    val path = Path()
                    path.moveTo(rect.centerX(), rect.top)
                    path.lineTo(rect.left, rect.bottom)
                    path.lineTo(rect.right, rect.bottom)
                    path.close()
                    canvas.drawPath(path, boundingBoxPaint)
                }
                else -> {
                    canvas.drawRect(rect, boundingBoxPaint)
                }
            }

            // Draw label
            val label = "${detection.getLabel()} ${detection.getConfidencePercentage()}%"
            val labelBounds = Rect()
            labelTextPaint.getTextBounds(label, 0, label.length, labelBounds)
            
            val labelRect = RectF(
                rect.left,
                rect.top - labelBounds.height() - 16f,
                rect.left + labelBounds.width() + 16f,
                rect.top
            )
            canvas.drawRect(labelRect, labelBgPaint)
            canvas.drawText(label, rect.left + 8f, rect.top - 8f, labelTextPaint)
        }
    }

    private fun drawColorDetections(canvas: Canvas) {
        for (detection in colorDetections) {
            val rect = detection.boundingBox?.let { scaleRect(it) }
                ?: RectF(width() / 2f - 100f, height() / 2f - 100f, width() / 2f + 100f, height() / 2f + 100f)
            
            // Draw bounding box with detected color
            boundingBoxPaint.color = detection.rgb
            canvas.drawRect(rect, boundingBoxPaint)

            // Draw color swatch
            val swatchRect = RectF(rect.left, rect.top - 60f, rect.left + 50f, rect.top - 10f)
            val swatchPaint = Paint().apply {
                style = Paint.Style.FILL
                color = detection.rgb
            }
            canvas.drawRect(swatchRect, swatchPaint)

            // Draw label
            val label = "${detection.colorName}\n${detection.getRGBString()}"
            val textBounds = Rect()
            labelTextPaint.getTextBounds(label, 0, label.length, textBounds)
            
            val labelRect = RectF(
                rect.left + 60f,
                rect.top - textBounds.height() - 16f,
                rect.left + 60f + textBounds.width() + 16f,
                rect.top
            )
            canvas.drawRect(labelRect, labelBgPaint)
            canvas.drawText(label, rect.left + 68f, rect.top - 8f, labelTextPaint)
        }
    }

    private fun drawIRDetections(canvas: Canvas) {
        for (location in irLocations) {
            val scaledX = location.x * width()
            val scaledY = location.y * height()
            
            // Draw IR spot indicator
            canvas.drawCircle(scaledX, scaledY, 20f, pointPaint)
            
            // Draw glow effect
            val glowPaint = Paint().apply {
                style = Paint.Style.FILL
                color = Color.parseColor("#40FF9100")
                maskFilter = BlurMaskFilter(30f, BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawCircle(scaledX, scaledY, 40f, glowPaint)
        }
    }

    private fun drawMotionRegions(canvas: Canvas) {
        for (region in motionRegions) {
            val rect = scaleRect(region)
            canvas.drawRect(rect, motionRegionPaint)
            
            // Draw border
            boundingBoxPaint.color = Color.parseColor("#FF5252")
            canvas.drawRect(rect, boundingBoxPaint)
        }
    }

    private fun scaleRect(rect: RectF): RectF {
        // Assuming image is 640x480 and scaling to view size
        val scaleX = width() / 640f
        val scaleY = height() / 480f
        
        return RectF(
            rect.left * scaleX,
            rect.top * scaleY,
            rect.right * scaleX,
            rect.bottom * scaleY
        )
    }

    private fun getAccentColorForLabel(label: String): Int {
        return when (label.lowercase()) {
            "person" -> Color.parseColor("#00E5FF")
            "bottle" -> Color.parseColor("#00FFA3")
            "mobile", "cell phone" -> Color.parseColor("#7C4DFF")
            "chair" -> Color.parseColor("#FF9100")
            "laptop" -> Color.parseColor("#448AFF")
            "keyboard" -> Color.parseColor("#FF5252")
            else -> Color.parseColor("#00E5FF")
        }
    }

    private fun getAccentColorForShape(shapeType: ShapeType): Int {
        return when (shapeType) {
            ShapeType.CIRCLE -> Color.parseColor("#00FFA3")
            ShapeType.SQUARE -> Color.parseColor("#00E5FF")
            ShapeType.RECTANGLE -> Color.parseColor("#7C4DFF")
            ShapeType.TRIANGLE -> Color.parseColor("#FF9100")
            else -> Color.WHITE
        }
    }
}
