package com.ustaka.toolbox.recognition

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions

/** On-device ML Kit object detector. It does not identify every trade-specific tool; a custom model is a later upgrade. */
class OnDeviceObjectDetector {
    private val options = ObjectDetectorOptions.Builder()
        .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
        .enableClassification()
        .build()
    private val detector = ObjectDetection.getClient(options)

    fun analyze(image: InputImage, onResult: (List<DetectedItem>) -> Unit, onError: (Exception) -> Unit = {}) {
        detector.process(image)
            .addOnSuccessListener { objects ->
                onResult(objects.map { obj ->
                    val label = obj.labels.maxByOrNull { it.confidence }
                    DetectedItem(label?.text ?: "Объект", label?.confidence ?: 0f,
                        obj.boundingBox.left, obj.boundingBox.top, obj.boundingBox.right, obj.boundingBox.bottom)
                })
            }
            .addOnFailureListener { onError(it) }
    }

    fun close() = detector.close()
}

data class DetectedItem(val label: String, val confidence: Float, val left: Int, val top: Int, val right: Int, val bottom: Int)
