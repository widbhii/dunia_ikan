package com.widya.duniaikan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

class HomeWaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.rgb(248, 252, 254)
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * resources.displayMetrics.density
        color = Color.rgb(85, 201, 237)
    }

    private var isLightTheme = true

    // Dipanggil dari MainActivity ketika tema berubah.
    fun setTheme(isLight: Boolean) {
        isLightTheme = isLight

        fillPaint.color = if (isLightTheme) {
            Color.rgb(248, 252, 254)
        } else {
            Color.rgb(7, 14, 27)
        }

        linePaint.color = if (isLightTheme) {
            Color.rgb(85, 201, 237)
        } else {
            Color.rgb(35, 104, 145)
        }

        invalidate()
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
