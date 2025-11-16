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

class StatsView @JvmOverloads constructor(
    context: Context,
    attributeSet: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int= 0
): View(
    context,
    attributeSet,
    defStyleAttr,
    defStyleRes
) {

    private var textSize = AndroidUtils.dp(context, 20).toFloat()
    private var lineWidth = AndroidUtils.dp(context, 5)
    private var colors = emptyList<Int>()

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

        // Рассчитываем доли (проценты) на основе абсолютных значений
        val total = data.sum()
        if (total == 0f) {
            return // избегаем деления на ноль
        }

        val proportions = data.map { it / total }
        var startAngle = -90F

        // Сначала рисуем основные 4 дуги
        proportions.forEachIndexed { index, proportion ->
            val angle = proportion * 360F
            paint.color = colors.getOrElse(index) { generateRandomColor() }
            canvas.drawArc(oval, startAngle, angle, false, paint)
            startAngle += angle
        }

        // Затем рисуем пятую дугу того же цвета, что и первая, длиной 30 градусов
        paint.color = colors.firstOrNull() ?: generateRandomColor()
        canvas.drawArc(oval, -90F, 30F, false, paint)

//        // Вариант с отступом 1/2 ширины линии
//        // -------------------
//        // Рассчитываем угол в градусах, соответствующий lineWidth/2
//        val lineWidthAngle = (lineWidth / (2 * Math.PI * radius)) * 360
//
//        proportions.forEachIndexed { index, proportion ->
//            var angle = proportion * 360F
//
//            // Для последней дуги уменьшаем угол на lineWidth/2
//            if (index == proportions.size - 1) {
//                angle -= lineWidthAngle.toFloat()
//            }
//
//            paint.color = colors.getOrElse(index) { generateRandomColor() }
//            canvas.drawArc(oval, startAngle, angle, false, paint)
//            startAngle += angle
//        }
//        // -------------------

//        // КОД ИЗ ЛЕКЦИИ
//        proportions.forEachIndexed { index, proportion ->
//            val angle = proportion * 360F
//            paint.color = colors.getOrElse(index) { generateRandomColor() }
//            canvas.drawArc(oval, startAngle, angle, false, paint)
//            startAngle += angle
//        }

        // Отображаем 100% загрузки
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
//    //private val lineWidth = AndroidUtils.dp(context, 5)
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
//    override fun onDraw(canvas: Canvas) {
//
//        if(data.isEmpty()) {
//            return
//        }
//
//        var startAngle = -90F
//        data.forEachIndexed { index, datum ->
//            val angle = datum * 360F
//            paint.color = colors.getOrElse(index) {generateRandomColor()}
//            canvas.drawArc(oval,startAngle, angle, false, paint)
//            startAngle += angle
//        }
//
//        canvas.drawText(
//            "%.2f%%".format(data.sum() * 100),
//            center.x,
//            center.y + textPaint.textSize / 4,
//            textPaint
//        )
//
//    }
//
//    private fun generateRandomColor() = Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())
//
//}