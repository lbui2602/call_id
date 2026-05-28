package com.callerid.call.blocker.security.ui.splash

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View

class CustomSeekbarSplash : View {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    private var w = 0f
    private var rectF = RectF()
    private var path = Path()
    private var paintBg: Paint
    private var paintProgress: Paint
    private var paintText: Paint
    var progress = 0
    private var max = 100
    private var sizeThumb = 0f
    private var sizeBg = 0f
    private var sizePos = 0f
    private var isFirstShader = false
    private var radius = 0f
    private var isCreate = true
    private var isRunning = true // Kiểm soát việc chạy progress

    private var colorBg = intArrayOf(Color.WHITE, Color.parseColor("#0A1381FF"))
    private var colorPr = intArrayOf(
        Color.parseColor("#1381FF"),
        Color.parseColor("#1381FF"),
    )

    var onProgress: ICallBackProgress? = null

    init {
        w = resources.displayMetrics.widthPixels / 100f
        sizeBg = 3.33f * w
        sizePos = 2.22f * w
        radius = 3.33f * w

        paintBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
        paintProgress = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
        paintText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.TRANSPARENT
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (isCreate) {
            isCreate = false
            rectF.set(radius * 2f, (height - radius) / 2f, width - radius * 2f, (height + radius) / 2f)
            path.addRoundRect(rectF, radius / 2f, radius / 2f, Path.Direction.CW)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        paintBg.apply {
            color = colorBg[0]
            strokeWidth = sizeBg
        }
        canvas.drawLine(sizeThumb / 2 + radius, height / 2f, width - sizeThumb / 2 - radius, height / 2f, paintBg)
        paintBg.apply {
            color = colorBg[1]
            strokeWidth = 2 * sizeBg / 3
        }
        canvas.drawLine(sizeThumb / 2 + radius, height / 2f, width - sizeThumb / 2 - radius, height / 2f, paintBg)

        if (!isFirstShader) {
            paintProgress.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), colorPr, null, Shader.TileMode.CLAMP)
            isFirstShader = true
        }
        paintProgress.strokeWidth = sizePos
        val p = (width - sizeThumb - 2 * radius) * progress / max + sizeThumb / 2f + radius
        canvas.drawLine(sizeThumb / 2f + radius, height / 2f, p, height / 2f, paintProgress)

        // Vẽ text phần trăm
        paintText.textSize = height * 0.5f
        val textX = p.coerceIn(sizeThumb / 2 + radius, width - sizeThumb / 2 - radius)
        val textY = height / 2f - (paintText.descent() + paintText.ascent()) / 2
        canvas.drawText("$progress% ", textX, textY, paintText)

        // Nếu đang chạy thì tiếp tục update
        if (isRunning && progress < 100) {
            progress++
            onProgress?.onProgress(progress)
            postInvalidateDelayed(25)
        }
    }

    // Hàm bắt đầu chạy progress
    fun startProgress() {
        isRunning = true
        invalidate()
    }

    // Hàm dừng progress
    fun stopProgress() {
        isRunning = false
    }

    fun setColorProgress(colors: IntArray) {
        this.colorPr = colors
        invalidate()
    }

    fun setColorBg(colors: IntArray) {
        this.colorBg = colors
        invalidate()
    }

    fun setProgressCur(progress: Int) {
        this.progress = progress
        invalidate()
    }

    fun setMax(max: Int) {
        this.max = max
        invalidate()
    }
}
