package com.dnp.afnonote.ui.memos

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class DrawingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var drawPath = Path()
    private var drawPaint = Paint()
    private var canvasPaint = Paint(Paint.DITHER_FLAG)
    private var drawCanvas: Canvas? = null
    private var canvasBitmap: Bitmap? = null
    
    private val paths = mutableListOf<PathData>()
    private var currentColor = Color.BLACK
    private var currentStrokeWidth = 8f

    data class PathData(
        val path: Path,
        val paint: Paint
    )

    init {
        setupDrawing()
    }

    private fun setupDrawing() {
        drawPaint.apply {
            color = currentColor
            isAntiAlias = true
            strokeWidth = currentStrokeWidth
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        drawCanvas = Canvas(canvasBitmap!!)
        drawCanvas?.drawColor(Color.WHITE)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawBitmap(canvasBitmap!!, 0f, 0f, canvasPaint)
        
        // Draw all saved paths
        for (pathData in paths) {
            canvas.drawPath(pathData.path, pathData.paint)
        }
        
        // Draw current path
        canvas.drawPath(drawPath, drawPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val touchX = event.x
        val touchY = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                drawPath.moveTo(touchX, touchY)
            }
            MotionEvent.ACTION_MOVE -> {
                drawPath.lineTo(touchX, touchY)
            }
            MotionEvent.ACTION_UP -> {
                // Save the current path
                val paint = Paint(drawPaint)
                paths.add(PathData(Path(drawPath), paint))
                
                // Draw on canvas bitmap
                drawCanvas?.drawPath(drawPath, drawPaint)
                
                // Reset path for next drawing
                drawPath.reset()
            }
            else -> return false
        }

        invalidate()
        return true
    }

    fun setColor(color: Int) {
        currentColor = color
        drawPaint.color = currentColor
    }

    fun setStrokeWidth(width: Float) {
        currentStrokeWidth = width
        drawPaint.strokeWidth = currentStrokeWidth
    }

    fun clear() {
        paths.clear()
        drawPath.reset()
        canvasBitmap?.eraseColor(Color.WHITE)
        drawCanvas?.drawColor(Color.WHITE)
        invalidate()
    }

    fun undo() {
        if (paths.isNotEmpty()) {
            paths.removeAt(paths.size - 1)
            redrawCanvas()
        }
    }

    private fun redrawCanvas() {
        canvasBitmap?.eraseColor(Color.WHITE)
        drawCanvas?.drawColor(Color.WHITE)
        
        for (pathData in paths) {
            drawCanvas?.drawPath(pathData.path, pathData.paint)
        }
        
        invalidate()
    }

    fun getBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        
        for (pathData in paths) {
            canvas.drawPath(pathData.path, pathData.paint)
        }
        
        return bitmap
    }
    
    fun loadBitmap(bitmap: Bitmap) {
        // Clear current drawing
        paths.clear()
        drawPath.reset()
        
        // Draw the loaded bitmap onto the canvas
        canvasBitmap?.eraseColor(Color.WHITE)
        drawCanvas?.drawColor(Color.WHITE)
        drawCanvas?.drawBitmap(bitmap, 0f, 0f, null)
        
        invalidate()
    }
}
