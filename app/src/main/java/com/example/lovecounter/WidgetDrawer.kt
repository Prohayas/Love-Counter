package com.example.lovecounter

import android.content.Context
import android.graphics.* 
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat

class WidgetDrawer(private val context: Context) {

    fun drawWidgetImage(width: Int, height: Int, days: String, monthsary: String, anniversary: String): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background Gradient
        val gradient = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            Color.parseColor("#E91E63"), // Hot Pink
            Color.parseColor("#673AB7"), // Deep Purple
            Shader.TileMode.CLAMP
        )
        val paint = Paint().apply { this.shader = gradient }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Main Counter Text
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 120f
            textAlign = Paint.Align.CENTER
            typeface = ResourcesCompat.getFont(context, R.font.fancy_font)
        }
        
        // Centering Logic
        val centerX = canvas.width / 2f
        val centerY = canvas.height / 2f
        
        // Move the main content slightly up to make room at the bottom
        val yPos = (centerY - (textPaint.descent() + textPaint.ascent()) / 2f) - 110
        canvas.drawText(days, centerX, yPos, textPaint)

        // "Days you love each other" Label
        textPaint.textSize = 25f
        canvas.drawText("Days you love each other", centerX, yPos + 40, textPaint)

        // Divider Line
        paint.shader = null
        paint.color = Color.WHITE
        paint.alpha = 100 // Semi-transparent
        paint.strokeWidth = 2f
        val startX = (width * 0.2f)
        val stopX = (width * 0.8f)
        val lineY = yPos + 80f
        canvas.drawLine(startX, lineY, stopX, lineY, paint)

        // --- Single Column Layout ---
        val bottomSectionY = lineY + 60f

        // Your Next Monthsary
        textPaint.textSize = 24f
        canvas.drawText("Next Monthsary", centerX, bottomSectionY, textPaint)
        textPaint.textSize = 22f
        canvas.drawText(monthsary, centerX, bottomSectionY + 35, textPaint)
        
        // Your Anniversary
        textPaint.textSize = 24f
        canvas.drawText("Anniversary", centerX, bottomSectionY + 75, textPaint)
        textPaint.textSize = 22f
        canvas.drawText(anniversary, centerX, bottomSectionY + 110, textPaint)

        return bitmap
    }
}