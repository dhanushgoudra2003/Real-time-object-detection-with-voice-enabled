package com.example.objdetect

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class OverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val detections = mutableListOf<ObjectDetectorHelper.Detection>()

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 40f
        style = Paint.Style.FILL
        isAntiAlias = true
        setShadowLayer(6f, 0f, 0f, Color.BLACK)
    }

    private val boxPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }

    fun drawDetections(newDetections: List<ObjectDetectorHelper.Detection>) {
        detections.clear()
        detections.addAll(newDetections)
        invalidate() // Re-draws the view
    }

    fun clearDetections() {
        detections.clear()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (detection in detections) {
            val box = detection.boundingBox

            // Draw bounding box
            canvas.drawRect(box, boxPaint)

            // Draw label and score
            val labelText = "${detection.label} ${"%.2f".format(detection.score * 100)}%"
            val textX = box.left + 10
            val textY = box.top - 20

            canvas.drawText(labelText, textX, if (textY > 40) textY else box.top + 40, textPaint)
        }
    }
}
