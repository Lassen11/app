package com.example.mobileapp.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.mobileapp.R

class ProgressBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress: Float = 0f
    private var maxProgress: Float = 100f
    private var showPercentage: Boolean = true
    private var showText: Boolean = true
    private var text: String = ""
    
    // Colors
    private var backgroundColor: Int = ContextCompat.getColor(context, R.color.progress_background)
    private var progressColor: Int = ContextCompat.getColor(context, R.color.progress_start)
    private var textColor: Int = ContextCompat.getColor(context, R.color.text_primary_light)
    
    // Paints
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    // Rectangles
    private val backgroundRect = RectF()
    private val progressRect = RectF()
    
    init {
        setupPaints()
    }
    
    private fun setupPaints() {
        backgroundPaint.color = backgroundColor
        backgroundPaint.style = Paint.Style.FILL
        
        progressPaint.color = progressColor
        progressPaint.style = Paint.Style.FILL
        
        textPaint.color = textColor
        textPaint.textSize = 36f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.DEFAULT_BOLD
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val width = width.toFloat()
        val height = height.toFloat()
        val cornerRadius = height / 2
        
        // Draw background
        backgroundRect.set(0f, 0f, width, height)
        canvas.drawRoundRect(backgroundRect, cornerRadius, cornerRadius, backgroundPaint)
        
        // Draw progress
        val progressWidth = (width * (progress / maxProgress)).coerceAtMost(width)
        if (progressWidth > 0) {
            progressRect.set(0f, 0f, progressWidth, height)
            canvas.drawRoundRect(progressRect, cornerRadius, cornerRadius, progressPaint)
        }
        
        // Draw text
        if (showText) {
            val textToShow = if (showPercentage) {
                "${(progress / maxProgress * 100).toInt()}%"
            } else {
                text
            }
            
            val textY = height / 2 + textPaint.textSize / 3
            canvas.drawText(textToShow, width / 2, textY, textPaint)
        }
    }
    
    fun setProgress(progress: Float) {
        this.progress = progress.coerceIn(0f, maxProgress)
        invalidate()
    }
    
    fun setMaxProgress(maxProgress: Float) {
        this.maxProgress = maxProgress
        invalidate()
    }
    
    fun setShowPercentage(show: Boolean) {
        this.showPercentage = show
        invalidate()
    }
    
    fun setShowText(show: Boolean) {
        this.showText = show
        invalidate()
    }
    
    fun setText(text: String) {
        this.text = text
        invalidate()
    }
    
    fun setProgressColor(color: Int) {
        this.progressColor = color
        progressPaint.color = color
        invalidate()
    }
    
    override fun setBackgroundColor(color: Int) {
        this.backgroundColor = color
        backgroundPaint.color = color
        invalidate()
    }
    
    fun setTextColor(color: Int) {
        this.textColor = color
        textPaint.color = color
        invalidate()
    }
    
    fun getProgress(): Float = progress
    fun getMaxProgress(): Float = maxProgress
    fun getProgressPercentage(): Float = (progress / maxProgress * 100).coerceIn(0f, 100f)
}
