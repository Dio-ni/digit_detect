package com.example.myapplication.ui

import android.graphics.*
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.ml.BoundingBox
import com.example.myapplication.ml.Detector
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var mainDetector: Detector      // первая модель (счётчик)
    private lateinit var digitDetector: Detector     // вторая модель (цифры)
    private lateinit var resultView: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(com.example.myapplication.R.layout.activity_main)

        resultView = findViewById(com.example.myapplication.R.id.resultView)

        // === 1️⃣ Первая модель: детекция области счётчика ===
        mainDetector = Detector(
            context = this,
            modelPath = "model.tflite",
            labelPath = "labels.txt",
            listener = object : Detector.DetectorListener {
                override fun onDetect(boxes: List<BoundingBox>, timeMs: Long) {
                    Log.d("MainDetector", "Detected ${boxes.size} objects in $timeMs ms")

                    if (boxes.isNotEmpty()) {
                        val firstBox = boxes[0]

                        val bitmap = loadBitmapFromAssets("test_3.jpg") ?: return

                        // Координаты в пикселях
                        val rectLeft = (firstBox.x1 * bitmap.width).toInt().coerceAtLeast(0)
                        val rectTop = (firstBox.y1 * bitmap.height).toInt().coerceAtLeast(0)
                        val rectRight = (firstBox.x2 * bitmap.width).toInt().coerceAtMost(bitmap.width)
                        val rectBottom = (firstBox.y2 * bitmap.height).toInt().coerceAtMost(bitmap.height)

                        val width = (rectRight - rectLeft).coerceAtLeast(1)
                        val height = (rectBottom - rectTop).coerceAtLeast(1)

                        // Обрезаем область
                        val cropped = Bitmap.createBitmap(bitmap, rectLeft, rectTop, width, height)

                        // === 2️⃣ Вторая модель: детекция цифр на обрезке ===
                        detectDigits(cropped)
                    }
                }

                override fun onEmptyDetect() {
                    Log.d("MainDetector", "No objects detected")
                }
            }
        )

        // === Вторая модель: цифры + точка (инициализация без запуска) ===
        digitDetector = Detector(
            context = this,
            modelPath = "digit_model.tflite",
            labelPath = "digit_labels.txt",
            listener = object : Detector.DetectorListener {
                override fun onDetect(boxes: List<BoundingBox>, timeMs: Long) { /* не используется */ }
                override fun onEmptyDetect() { Log.d("DigitDetector", "No digits detected") }
            }
        )

        // Запуск детекции первой модели
        val bitmap = loadBitmapFromAssets("test_3.jpg")
        if (bitmap != null) {
            mainDetector.detect(bitmap)
        } else {
            Log.e("MainActivity", "Failed to load test_image.jpg")
        }
    }

    private fun detectDigits(cropped: Bitmap) {
        // Вторая модель с правильным listener
        digitDetector = Detector(
            context = this,
            modelPath = "digit_model.tflite",
            labelPath = "digit_labels.txt",
            listener = object : Detector.DetectorListener {
                override fun onDetect(boxes: List<BoundingBox>, timeMs: Long) {
                    if (boxes.isEmpty()) {
                        Log.d("DigitDetector", "No digits detected")
                        return
                    }

                    // Сортируем цифры слева направо
                    val sortedBoxes = boxes.sortedBy { it.x1 }
                    val digits = sortedBoxes.map { it.label }

                    // Рисуем боксы на обрезанном изображении
                    val bitmapWithBoxes = cropped.copy(Bitmap.Config.ARGB_8888, true)
                    val canvas = Canvas(bitmapWithBoxes)
                    val paint = Paint().apply {
                        color = Color.RED
                        style = Paint.Style.STROKE
                        strokeWidth = 3f
                    }

                    sortedBoxes.forEach { box ->
                        val left = (box.x1 * cropped.width).toInt()
                        val top = (box.y1 * cropped.height).toInt()
                        val right = (box.x2 * cropped.width).toInt()
                        val bottom = (box.y2 * cropped.height).toInt()
                        canvas.drawRect(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat(), paint)

                        Log.d("DigitDetector", "Digit: ${box.label}, Conf: ${box.confidence}, Rect: [$left,$top,$right,$bottom]")
                    }

                    // Показываем результат
                    resultView.setImageBitmap(bitmapWithBoxes)
                    resultView.visibility = ImageView.VISIBLE

                    // Итоговое число
                    Log.d("DigitDetector", "Detected number: ${digits.joinToString("")}")
                }

                override fun onEmptyDetect() {
                    Log.d("DigitDetector", "No digits detected")
                }
            }
        )

        // Передаем **обрезанную область**
        digitDetector.detect(cropped)
    }

    private fun loadBitmapFromAssets(fileName: String): Bitmap? {
        return try {
            val inputStream = assets.open(fileName)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try { mainDetector.close() } catch (_: Exception) {}
        try { digitDetector.close() } catch (_: Exception) {}
    }
}
