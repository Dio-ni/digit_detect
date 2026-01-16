package com.example.myapplication.ml

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.CompatibilityList
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.BufferedReader
import java.io.InputStreamReader

class Detector(
    context: Context,
    modelPath: String,
    labelPath: String,
    private val listener: DetectorListener
) {

    private val interpreter: Interpreter
    private val labels = mutableListOf<String>()

    private var inputW = 0
    private var inputH = 0
    private var numChannels = 0
    private var numElements = 0

    private val processor = ImageProcessor.Builder()
        .add(NormalizeOp(0f, 255f))
        .build()

    init {
        val options = Interpreter.Options()
        val compat = CompatibilityList()

        if (compat.isDelegateSupportedOnThisDevice) {
            options.addDelegate(GpuDelegate(compat.bestOptionsForThisDevice))
        } else {
            options.setNumThreads(4)
        }

        interpreter = Interpreter(
            FileUtil.loadMappedFile(context, modelPath),
            options
        )

        val inputShape = interpreter.getInputTensor(0).shape()
        val outputShape = interpreter.getOutputTensor(0).shape()

        inputW = inputShape[1]
        inputH = inputShape[2]

        numChannels = outputShape[1]
        numElements = outputShape[2]

        BufferedReader(InputStreamReader(context.assets.open(labelPath))).use {
            it.forEachLine { line -> labels.add(line) }
        }
    }

    fun detect(bitmap: Bitmap) {
        val start = SystemClock.uptimeMillis()

        val resized = Bitmap.createScaledBitmap(bitmap, inputW, inputH, false)
        val image = TensorImage(DataType.FLOAT32)
        image.load(resized)

        val output = TensorBuffer.createFixedSize(
            intArrayOf(1, numChannels, numElements),
            DataType.FLOAT32
        )

        interpreter.run(processor.process(image).buffer, output.buffer)

        val boxes = parseOutput(output.floatArray)

        if (boxes.isEmpty()) {
            listener.onEmptyDetect() // ← добавим этот метод
        } else {
            listener.onDetect(boxes, SystemClock.uptimeMillis() - start)
        }
    }
    private fun parseOutput(array: FloatArray): List<BoundingBox> {
        val result = mutableListOf<BoundingBox>()

        for (i in 0 until numElements) {
            var bestScore = 0f
            var cls = -1

            for (c in 4 until numChannels) {
                val score = array[i + numElements * c]
                if (score > bestScore) {
                    bestScore = score
                    cls = c - 4
                }
            }

            if (bestScore > 0.5f) {
                val cx = array[i]
                val cy = array[i + numElements]
                val w = array[i + numElements * 2]
                val h = array[i + numElements * 3]

                result.add(
                    BoundingBox(
                        (cx - w / 2).coerceIn(0f, 1f),
                        (cy - h / 2).coerceIn(0f, 1f),
                        (cx + w / 2).coerceIn(0f, 1f),
                        (cy + h / 2).coerceIn(0f, 1f),
                        labels[cls],
                        bestScore
                    )
                )
            }
        }
        return result
    }

    interface DetectorListener {
        fun onDetect(boxes: List<BoundingBox>, timeMs: Long)
        fun onEmptyDetect() // ← добавляем сюда
    }

    fun close() {
        interpreter.close()
    }
}
