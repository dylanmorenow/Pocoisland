package com.pocoisland.app.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.TypedValue
import android.view.View

class IslandView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    var contentRotation: Int = 0
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    init {
        contentDescription = "PocoIsland. Ketuk untuk berhenti."
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val saved = canvas.save()
        when (contentRotation) {
            90 -> { canvas.translate(width.toFloat(), 0f); canvas.rotate(90f) }
            180 -> { canvas.translate(width.toFloat(), height.toFloat()); canvas.rotate(180f) }
            270 -> { canvas.translate(0f, height.toFloat()); canvas.rotate(270f) }
        }
        val vertical = contentRotation == 90 || contentRotation == 270
        val drawWidth = if (vertical) height.toFloat() else width.toFloat()
        val drawHeight = if (vertical) width.toFloat() else height.toFloat()
        paint.color = Color.BLACK
        canvas.drawRoundRect(0f, 0f, drawWidth, drawHeight, drawHeight / 2f, drawHeight / 2f, paint)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = minOf(
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14f, resources.displayMetrics),
            drawHeight * 0.4f,
        )
        val text = "PocoIsland"
        val availableWidth = drawWidth * 0.8f
        if (paint.measureText(text) > availableWidth) paint.textSize *= availableWidth / paint.measureText(text)
        val baseline = drawHeight / 2f - (paint.ascent() + paint.descent()) / 2f
        canvas.drawText(text, drawWidth / 2f, baseline, paint)
        canvas.restoreToCount(saved)
    }
}
