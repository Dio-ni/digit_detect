package com.example.myapplication.ui

import android.content.Context
import android.graphics.*
import android.view.View
import com.example.myapplication.ml.BoundingBox

class OverlayView(context: Context) : View(context) {
    private var boxes: List<BoundingBox> = emptyList()

    private val paint = Paint().apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

//    fun setResults(results: List<BoundingBox>) {
//        boxes.clear()
//        boxes.addAll(results)
//        invalidate()
//    }
    fun setResults(results: List<BoundingBox>) {
        this.boxes = boxes
        invalidate()
    }

    fun clearResults() {
        boxes = emptyList()
        invalidate()
    }


    override fun onDraw(canvas: Canvas) {
        for (b in boxes) {
            canvas.drawRect(
                b.x1 * width,
                b.y1 * height,
                b.x2 * width,
                b.y2 * height,
                paint
            )
        }
    }
}
