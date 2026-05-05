package com.example.climbingboardapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

class HoldOverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    enum class Mode { MAPPING, CLIMB }

    var mode: Mode = Mode.MAPPING

    private val holds = mutableListOf<PointF>()
    private val selectedHolds = mutableSetOf<Int>()

    private val holdRadius = 40f
    private val touchThreshold = 60f

    private val mapCirclePaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
    }
    private val mapFillPaint = Paint().apply {
        color = Color.argb(80, 255, 0, 0)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val selectedCirclePaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
    }
    private val selectedFillPaint = Paint().apply {
        color = Color.argb(80, 0, 255, 0)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private var onHoldCountChanged: ((Int) -> Unit)? = null
    private var onSelectionChanged: ((Int) -> Unit)? = null

    fun setOnHoldCountChangedListener(listener: (Int) -> Unit) {
        onHoldCountChanged = listener
    }

    fun setOnSelectionChangedListener(listener: (Int) -> Unit) {
        onSelectionChanged = listener
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for ((index, hold) in holds.withIndex()) {
            if (selectedHolds.contains(index)) {
                canvas.drawCircle(hold.x, hold.y, holdRadius, selectedFillPaint)
                canvas.drawCircle(hold.x, hold.y, holdRadius, selectedCirclePaint)
            } else {
                canvas.drawCircle(hold.x, hold.y, holdRadius, mapFillPaint)
                canvas.drawCircle(hold.x, hold.y, holdRadius, mapCirclePaint)
            }
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            when (mode) {
                Mode.MAPPING -> {
                    holds.add(PointF(event.x, event.y))
                    invalidate()
                    onHoldCountChanged?.invoke(holds.size)
                    performClick()
                    return true
                }
                Mode.CLIMB -> {
                    val tappedIndex = findNearestHold(event.x, event.y)
                    if (tappedIndex != -1) {
                        if (selectedHolds.contains(tappedIndex)) {
                            selectedHolds.remove(tappedIndex)
                        } else {
                            selectedHolds.add(tappedIndex)
                        }
                        invalidate()
                        onSelectionChanged?.invoke(selectedHolds.size)
                        performClick()
                        return true
                    }
                }
            }
        }
        return super.onTouchEvent(event)
    }

    private fun findNearestHold(x: Float, y: Float): Int {
        var nearestIndex = -1
        var minDistance = touchThreshold

        for ((index, hold) in holds.withIndex()) {
            val distance = hypot(x - hold.x, y - hold.y)
            if (distance < minDistance) {
                minDistance = distance
                nearestIndex = index
            }
        }
        return nearestIndex
    }

    fun setHolds(newHolds: List<PointF>) {
        holds.clear()
        holds.addAll(newHolds)
        invalidate()
    }

    fun getSelectedHolds(): List<PointF> = selectedHolds.map { holds[it] }

    fun getHolds(): List<PointF> = holds.toList()

    fun clearSelection() {
        selectedHolds.clear()
        invalidate()
        onSelectionChanged?.invoke(0)
    }

    fun clearHolds() {
        holds.clear()
        selectedHolds.clear()
        invalidate()
        onHoldCountChanged?.invoke(0)
        onSelectionChanged?.invoke(0)
    }

    fun undoLastHold() {
        if (holds.isNotEmpty()) {
            val lastIndex = holds.size - 1
            holds.removeAt(lastIndex)
            selectedHolds.remove(lastIndex)
            invalidate()
            onHoldCountChanged?.invoke(holds.size)
            onSelectionChanged?.invoke(selectedHolds.size)
        }
    }
}
