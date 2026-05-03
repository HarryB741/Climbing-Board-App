package com.example.climbingboardapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class HoldOverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val holds = mutableListOf<PointF>()
    // A list that stores the x and y coordinates of every hold the user taps

    private val circlePaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
    } // These define how the circle looks. It will draw a red outline

    private val fillPaint = Paint().apply {
        color = Color.argb(80, 255, 0, 0)
        style = Paint.Style.FILL
        isAntiAlias = true
    } // Fills the circle with a semi transparent red

    private val radius = 20f * resources.displayMetrics.density

    private var onHoldCountChanged: ((Int) -> Unit)? = null

    fun setOnHoldCountChangedListener(listener: (Int) -> Unit) {
        onHoldCountChanged = listener
    }

    override fun onDraw(canvas: Canvas) {
        // This runs every time the view needs to draw itself
        // It loops through every saved hold position and draws a circle at each one
        super.onDraw(canvas)
        for (hold in holds) {
            canvas.drawCircle(hold.x, hold.y, radius, fillPaint)
            canvas.drawCircle(hold.x, hold.y, radius, circlePaint)
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // This detects when the user touches the screen
        if (event.action == MotionEvent.ACTION_DOWN) { // ACTION_DOWN is when the user presses the screen
            holds.add(PointF(event.x, event.y)) // Saves the position to the list
            invalidate()
            onHoldCountChanged?.invoke(holds.size)
            performClick()
            return true
        }
        return super.onTouchEvent(event)
    }

    fun getHolds(): List<PointF> = holds.toList() //

    fun clearHolds() { // Removes all the holds if the user wants to start again
        holds.clear()
        invalidate()
        onHoldCountChanged?.invoke(holds.size)
    }

    fun undoLastHold() { // Removes the last added hold
        if (holds.isNotEmpty()) {
            holds.removeAt(holds.size - 1)
            invalidate()
            onHoldCountChanged?.invoke(holds.size)
        }
    }
}