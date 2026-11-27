package com.widya.duniaikan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

class HeroWaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(249, 247, 255)
        style = Paint.Style.FILL
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(24, 91, 85)
        style = Paint.Style.STROKE
        strokeWidth = 2f * resources.displayMetrics.density
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        val wave = Path().apply {
            moveTo(0f, h * 0.40f)
            quadTo(w * 0.25f, -h * 0.20f, w * 0.52f, h * 0.30f)
            quadTo(w * 0.78f, h * 0.70f, w, h * 0.28f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        canvas.drawPath(wave, fillPaint)

        val line = Path().apply {
            moveTo(0f, h * 0.40f)
            quadTo(w * 0.25f, -h * 0.20f, w * 0.52f, h * 0.30f)
            quadTo(w * 0.78f, h * 0.70f, w, h * 0.28f)
        }

        canvas.drawPath(line, linePaint)
    }
}
