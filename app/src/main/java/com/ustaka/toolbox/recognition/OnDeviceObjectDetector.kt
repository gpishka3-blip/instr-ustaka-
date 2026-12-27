package com.ustaka.toolbox.recognition

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions

/** On-device ML Kit object detector wired to CameraX ImageAnalysis. */
class OnDeviceObjectDetector {
    private val options = ObjectDetectorOptions.Builder()
        .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
        .enableClassification()
        .build()

    private val detector = ObjectDetection.getClient(options)

    fun analyze(
        image: InputImage,
        imageWidth: Int,
        imageHeight: Int,
        onResult: (DetectionFrame) -> Unit,
        onError: (Exception) -> Unit = {},
        onComplete: () -> Unit = {}
    ) {
        detector.process(image)
            .addOnSuccessListener { objects ->
                val items = objects
                    .mapNotNull { obj ->
                        val label = obj.labels.maxByOrNull { it.confidence }
                        val conf = label?.confidence ?: 0f
                        if (conf < 0.45f) return@mapNotNull null
                        DetectedItem(
                            label = translateLabel(label?.text),
                            confidence = conf,
                            left = obj.boundingBox.left,
                            top = obj.boundingBox.top,
                            right = obj.boundingBox.right,
                            bottom = obj.boundingBox.bottom
                        )
                    }
                    .sortedByDescending { it.confidence }
                    .take(1)
                onResult(DetectionFrame(items, imageWidth, imageHeight))
            }
            .addOnFailureListener { onError(it) }
            .addOnCompleteListener { onComplete() }
    }

    @OptIn(ExperimentalGetImage::class)
    fun createAnalyzer(
        enabledProvider: () -> Boolean,
        onResult: (DetectionFrame) -> Unit
    ): ImageAnalysis.Analyzer = ImageAnalysis.Analyzer { proxy: ImageProxy ->
        if (!enabledProvider()) {
            proxy.close()
            return@Analyzer
        }
        val mediaImage = proxy.image
        if (mediaImage == null) {
            proxy.close()
            return@Analyzer
        }
        val rotation = proxy.imageInfo.rotationDegrees
        val inputImage = InputImage.fromMediaImage(mediaImage, rotation)
        val rotatedW = if (rotation == 90 || rotation == 270) proxy.height else proxy.width
        val rotatedH = if (rotation == 90 || rotation == 270) proxy.width else proxy.height
        analyze(
            image = inputImage,
            imageWidth = rotatedW,
            imageHeight = rotatedH,
            onResult = onResult,
            onComplete = { proxy.close() }
        )
    }

    fun close() = detector.close()

    private fun translateLabel(raw: String?): String = when (raw?.lowercase()) {
        "home good" -> "Предмет быта"
        "fashion good" -> "Одежда / аксессуар"
        "food" -> "Еда / упаковка"
        "plant" -> "Растение"
        "place" -> "Поверхность / место"
        null, "" -> "Объект"
        else -> raw
    }
}

data class DetectedItem(
    val label: String,
    val confidence: Float,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
)

data class DetectionFrame(
    val items: List<DetectedItem>,
    val imageWidth: Int,
    val imageHeight: Int
)
