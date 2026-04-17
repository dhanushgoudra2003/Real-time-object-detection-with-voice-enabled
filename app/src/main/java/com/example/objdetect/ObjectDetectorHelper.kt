package com.example.objdetect

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.task.vision.detector.ObjectDetector

class ObjectDetectorHelper(
    private val context: Context,
    private val listener: DetectorListener
) {
    private var detector: ObjectDetector? = null

    interface DetectorListener {
        fun onError(error: String)
        fun onResults(results: List<Detection>)
    }

    data class Detection(
        val boundingBox: RectF,
        val label: String,
        val score: Float
    )

    init {
        loadModel()
    }

    private fun loadModel() {
        try {
            val options = ObjectDetector.ObjectDetectorOptions.builder()
                .setMaxResults(5)
                .setScoreThreshold(0.5f)
                .build()

            detector = ObjectDetector.createFromFileAndOptions(
                context,
                "2.tflite",
                options
            )
        } catch (e: Exception) {
            listener.onError("Failed to load model: ${e.message}")
        }
    }

    fun detect(image: Bitmap) {
        if (detector == null) {
            listener.onError("Detector not initialized")
            return
        }

        val tensorImage = TensorImage.fromBitmap(image)

        val results = try {
            detector?.detect(tensorImage) ?: emptyList()
        } catch (e: Exception) {
            listener.onError("Detection failed: ${e.message}")
            return
        }

        val detections = results.mapNotNull { result ->
            val category = result.categories.firstOrNull()
            if (category != null) {
                Detection(
                    boundingBox = result.boundingBox,
                    label = category.label ?: "Unknown",
                    score = category.score
                )
            } else {
                null
            }
        }

        listener.onResults(detections)
    }
}
