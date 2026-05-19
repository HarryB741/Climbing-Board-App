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


// A custom View that draws hold circles over a board image.
// There are 3 modes: MAPPING, CLIMB and VIEW.
// one to map the holds, one to create climbs, one to view climbs

class HoldOverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    // Defines whether the user is mapping holds, selecting them for a climb, or viewing a climb
    enum class Mode { MAPPING, CLIMB, VIEW }

    var mode: Mode = Mode.MAPPING

    // Stores the coordinates of all mapped holds
    private val holds = mutableListOf<PointF>()

    // Stores the indices of holds currently selected in CLIMB mode
    private val selectedHolds = mutableSetOf<Int>()

    // Drawing and interaction constants
    private val holdRadius = 30f
    private val touchThreshold = 60f

    // Paint styles for mapping mode (Red)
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

    // Paint styles for unselected holds in climb mode (Gray/Transparent)
    private val unselectedCirclePaint = Paint().apply {
        color = Color.argb(150, 128, 128, 128)
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }
    private val unselectedFillPaint = Paint().apply {
        color = Color.argb(60, 128, 128, 128)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // Paint styles for selected holds in climb mode (Green)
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

    // Callbacks for when the hold collection or selection changes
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
        // Draw each hold on the canvas
        for ((index, hold) in holds.withIndex()) {
            when {
                mode == Mode.MAPPING -> {
                    // In mapping mode, all holds are red
                    canvas.drawCircle(hold.x, hold.y, holdRadius, mapFillPaint)
                    canvas.drawCircle(hold.x, hold.y, holdRadius, mapCirclePaint)
                }

                selectedHolds.contains(index) -> {
                    // In climb mode, selected holds are green
                    canvas.drawCircle(hold.x, hold.y, holdRadius, selectedFillPaint)
                    canvas.drawCircle(hold.x, hold.y, holdRadius, selectedCirclePaint)
                }

                else -> {
                    // In climb mode, unselected holds are gray and transparent
                    canvas.drawCircle(hold.x, hold.y, holdRadius, unselectedFillPaint)
                    canvas.drawCircle(hold.x, hold.y, holdRadius, unselectedCirclePaint)
                }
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
                    // In mapping mode, any tap adds a new hold coordinate
                    holds.add(PointF(event.x, event.y))
                    invalidate() // Redraw the view
                    onHoldCountChanged?.invoke(holds.size)
                    performClick()
                    return true
                }

                Mode.CLIMB -> {
                    // In climb mode, find the nearest hold to the tap position
                    val tappedIndex = findNearestHold(event.x, event.y)
                    if (tappedIndex != -1) {
                        // Toggle selection of the tapped hold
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

                Mode.VIEW -> {
                    return false
                }
            }
        }
        return super.onTouchEvent(event)
    }

    //Calculates the nearest hold index within the touchThreshold.
    fun findNearestHold(x: Float, y: Float): Int {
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


    //Replaces the current list of holds (typically called when transitioning between screens).
    fun setHolds(newHolds: List<PointF>) {
        holds.clear()
        holds.addAll(newHolds)
        invalidate()
    }


    //Returns the list of PointF coordinates for holds that are currently selected.
    fun getSelectedHolds(): List<PointF> = selectedHolds.map { holds[it] }


    // Returns the full list of mapped holds.
    fun getHolds(): List<PointF> = holds.toList()


    // Deselects all holds in CLIMB mode.
    fun clearSelection() {
        selectedHolds.clear()
        invalidate()
        onSelectionChanged?.invoke(0)
    }


    // Clears all holds and selections.
    fun clearHolds() {
        holds.clear()
        selectedHolds.clear()
        invalidate()
        onHoldCountChanged?.invoke(0)
        onSelectionChanged?.invoke(0)
    }


    // Removes the most recently added hold.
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


    fun setSelectedHoldPositions(selected: List<PointF>) {
        selectedHolds.clear()
        for (selectedHold in selected) {
            val index = holds.indexOfFirst { hold ->
                (kotlin.math.abs(hold.x - selectedHold.x) < 1f) &&
                        (kotlin.math.abs(hold.y - selectedHold.y) < 1f)
            }
            if (index != -1) selectedHolds.add(index)
        }
        invalidate()
    }
}
