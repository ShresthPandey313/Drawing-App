package com.example.drawingapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView


class DrawingView (context: Context , attr: AttributeSet): View(context,attr) {

    private lateinit var drawPath: fingerPath
    private lateinit var canvasPaint: Paint
    private lateinit var drawPaint: Paint
    private lateinit var canvas: Canvas
    private  var color = Color.BLACK
    private lateinit var canvasBitmap: Bitmap
    private var brushSize : Float = 0.toFloat()
    private var paths = mutableListOf<fingerPath>()



    init {
        setUpDrawing()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        canvasBitmap = Bitmap.createBitmap(w,h, Bitmap.Config.ARGB_8888)
        canvas = Canvas(canvasBitmap)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawBitmap(canvasBitmap,0f,0f,drawPaint)

        for (path in paths){
            drawPaint.strokeWidth = path.brushThickenss
            drawPaint.color = path.color
            canvas.drawPath(path,drawPaint)
        }

        if(!drawPath.isEmpty){
            drawPaint.strokeWidth = drawPath.brushThickenss
            drawPaint.color = drawPath.color
            canvas.drawPath(drawPath,drawPaint)

        }

    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {

        val touchX =event?.x
        val touchY =event?.y

        when(event?.action){

            // this action fire the movement you put the finger on the screen

            MotionEvent.ACTION_DOWN -> {
                drawPath = fingerPath(color,brushSize)
                drawPath.reset()
                drawPath.moveTo(touchX!!,touchY!!)
            }

            //this action fire when you move your finger on the screen

            MotionEvent.ACTION_MOVE -> {

               drawPath.lineTo(touchX!!,touchY!!)
            }

            //this action fire when you put up the finger from the screen

            MotionEvent.ACTION_UP -> {

                paths.add(drawPath)
                drawPath = fingerPath(color, brushSize)
            }
            else -> return false
        }

        invalidate()     // refreshing the layout to refresh the layout change
        return true

    }

    fun setUpDrawing(){
        drawPath = fingerPath(color,brushSize)
        drawPaint = Paint()
        drawPaint.color = color
        drawPaint.style = Paint.Style.STROKE
        drawPaint.strokeJoin = Paint.Join.ROUND
        drawPaint.strokeCap = Paint.Cap.ROUND
        brushSize = 20.toFloat()

        canvasPaint = Paint(Paint.DITHER_FLAG)
    }

    fun changeBrushSize(NewSize: Float){
         brushSize = TypedValue.applyDimension(
             TypedValue.COMPLEX_UNIT_DIP,
             NewSize, resources.displayMetrics
         )
        drawPaint.strokeWidth = brushSize

    }

    fun changeColor (newColor :Int){
        color = newColor
    }

    fun undoPath(){
        if(paths.size > 0) {
            paths.removeAt(paths.size - 1)
            invalidate()
        }
    }

    fun totalReset(){
        if(paths.isNotEmpty()){
            paths.clear()
            val img = findViewById<ImageView>(R.id.gallery_image)
            invalidate()
        }
    }



    internal inner class fingerPath(var color:Int ,var brushThickenss: Float) : Path()
}

