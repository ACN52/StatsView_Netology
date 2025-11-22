package ru.netology.statsview2

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import ru.netology.statsview2.utils.AndroidUtils
import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random
import android.graphics.Path
import androidx.core.graphics.withRotation

class StatsView @JvmOverloads constructor(
    context: Context,
    attributeSet: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0
) : View(
    context,
    attributeSet,
    defStyleAttr,
    defStyleRes
) {

    private var textSize = AndroidUtils.dp(context, 20).toFloat()
    private var lineWidth = AndroidUtils.dp(context, 5)
    private var colors = emptyList<Int>()

    // Добавляем переменные для анимации
    private var animationProgress = 1f // Прогресс анимации от 0 до 1
    private var rotationAngle = 0f // Угол поворота

    init {
        context.withStyledAttributes(attributeSet, R.styleable.StatsView) {
            textSize = getDimension(R.styleable.StatsView_textSize, textSize)
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth.toFloat()).toInt()

            colors = listOf(
                getColor(R.styleable.StatsView_color1, generateRandomColor()),
                getColor(R.styleable.StatsView_color2, generateRandomColor()),
                getColor(R.styleable.StatsView_color3, generateRandomColor()),
                getColor(R.styleable.StatsView_color4, generateRandomColor())
            )
        }
    }

    var data: List<Float> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    // Методы для управления анимацией
    fun setAnimationProgress(progress: Float) {
        animationProgress = progress.coerceIn(0f, 1f)
        invalidate()
    }

    fun setRotationAngle(angle: Float) {
        rotationAngle = angle
        invalidate()
    }

    private var radius = 0F
    private var center = PointF()
    private var oval = RectF()

    private val paint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        strokeWidth = lineWidth.toFloat()
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint(
        Paint.ANTI_ALIAS_FLAG
    ).apply {
        textSize = this@StatsView.textSize
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        radius = min(w, h) / 2F - lineWidth
        center = PointF(w / 2F, h / 2F)
        oval = RectF(
            center.x - radius,
            center.y - radius,
            center.x + radius,
            center.y + radius
        )
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        if (data.isEmpty()) {
            return
        }

        // Используем KTX extension for rotation
        canvas.withRotation(
            degrees = rotationAngle,
            pivotX = center.x,
            pivotY = center.y
        ) {
            // Вся отрисовка дуг внутри этого блока будет повернута
            drawArcs(this)
        }

        // Текст рисуется ВНЕ блока withRotation, поэтому не поворачивается
        drawText(canvas)
    }

    private fun drawArcs(canvas: Canvas) {
        // Рассчитываем доли (проценты) на основе абсолютных значений
        val total = data.sum()
        if (total == 0f) {
            return
        }

        val proportions = data.map { it / total }
        var startAngle = -90F

        // Сначала рисуем основные 4 дуги с анимацией
        proportions.forEachIndexed { index, proportion ->
            val fullAngle = proportion * 360F
            val animatedAngle = fullAngle * animationProgress

            paint.color = colors.getOrElse(index) { generateRandomColor() }
            canvas.drawArc(oval, startAngle, animatedAngle, false, paint)
            startAngle += fullAngle // Используем полный угол для позиционирования
        }

        // Затем рисуем пятую дугу с анимацией
        val fifthArcAngle = 30F * animationProgress
        paint.color = colors.firstOrNull() ?: generateRandomColor()
        canvas.drawArc(oval, -90F, fifthArcAngle, false, paint)
    }

    private fun drawText(canvas: Canvas) {
        // Текст рисуется без поворота - всегда неподвижен
        canvas.drawText(
            "100%",
            center.x,
            center.y + textPaint.textSize / 4,
            textPaint
        )
    }

    private fun generateRandomColor() = Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())
}



// КОД ИЗ ЛЕКЦИИ
//package ru.netology.statsview2
//
//import android.annotation.SuppressLint
//import android.content.Context
//import android.graphics.Canvas
//import android.graphics.Paint
//import android.graphics.PointF
//import android.graphics.RectF
//import android.util.AttributeSet
//import android.view.View
//import androidx.core.content.withStyledAttributes
//import ru.netology.statsview2.utils.AndroidUtils
//import kotlin.math.abs
//import kotlin.math.min
//import kotlin.random.Random
//import android.graphics.Path
//
//class StatsView @JvmOverloads constructor(
//    context: Context,
//    attributeSet: AttributeSet? = null,
//    defStyleAttr: Int = 0,
//    defStyleRes: Int= 0
//): View(
//    context,
//    attributeSet,
//    defStyleAttr,
//    defStyleRes
//) {
//
//    private var textSize = AndroidUtils.dp(context, 20).toFloat()
//    private var lineWidth = AndroidUtils.dp(context, 5)
//    private var colors = emptyList<Int>()
//
//    init {
//        context.withStyledAttributes(attributeSet, R.styleable.StatsView) {
//            textSize = getDimension(R.styleable.StatsView_textSize, textSize)
//            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth.toFloat()).toInt()
//
//            colors = listOf(
//                getColor(R.styleable.StatsView_color1, generateRandomColor()),
//                getColor(R.styleable.StatsView_color2, generateRandomColor()),
//                getColor(R.styleable.StatsView_color3, generateRandomColor()),
//                getColor(R.styleable.StatsView_color4, generateRandomColor())
//            )
//        }
//    }
//
//    var data: List<Float> = emptyList()
//        set(value) {
//            field = value
//            invalidate()
//        }
//
//    private var radius = 0F
//    private var center = PointF()
//    private var oval = RectF()
//
//    private val paint = Paint(
//        Paint.ANTI_ALIAS_FLAG
//    ).apply {
//        strokeWidth = lineWidth.toFloat()
//        style = Paint.Style.STROKE
//        strokeJoin = Paint.Join.ROUND
//        strokeCap = Paint.Cap.ROUND
//    }
//
//    private val textPaint = Paint(
//        Paint.ANTI_ALIAS_FLAG
//    ).apply {
//        textSize = this@StatsView.textSize
//        style = Paint.Style.FILL
//        textAlign = Paint.Align.CENTER
//    }
//
//    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
//        radius = min(w, h) / 2F - lineWidth
//        center = PointF(w / 2F, h / 2F)
//        oval = RectF(
//            center.x - radius,
//            center.y - radius,
//            center.x + radius,
//            center.y + radius
//        )
//    }
//
//    @SuppressLint("DrawAllocation")
//    override fun onDraw(canvas: Canvas) {
//        if (data.isEmpty()) {
//            return
//        }
//
//        // Рассчитываем доли (проценты) на основе абсолютных значений
//        val total = data.sum()
//        if (total == 0f) {
//            return // избегаем деления на ноль
//        }
//
//        val proportions = data.map { it / total }
//        var startAngle = -90F
//
//        // Сначала рисуем основные 4 дуги
//        proportions.forEachIndexed { index, proportion ->
//            val angle = proportion * 360F
//            paint.color = colors.getOrElse(index) { generateRandomColor() }
//            canvas.drawArc(oval, startAngle, angle, false, paint)
//            startAngle += angle
//        }
//
//        // Затем рисуем пятую дугу того же цвета, что и первая, длиной 30 градусов
//        paint.color = colors.firstOrNull() ?: generateRandomColor()
//        canvas.drawArc(oval, -90F, 30F, false, paint)
//
//
//
//        // Отображаем 100% загрузки
//        canvas.drawText(
//            "100%",
//            center.x,
//            center.y + textPaint.textSize / 4,
//            textPaint
//        )
//    }
//
//    private fun generateRandomColor() = Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())
//}
