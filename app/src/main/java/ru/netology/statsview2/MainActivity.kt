package ru.netology.statsview2

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.animation.Animation
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.view.animation.AnimationUtils
import android.widget.TextView


class MainActivity : AppCompatActivity() {

    @SuppressLint("Recycle")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val statsView = findViewById<StatsView>(R.id.statsView)
        statsView.data = listOf(500F, 500F, 500F, 500F)

        val textView = findViewById<TextView>(R.id.label)

        // Загружаем анимацию
        val animation = AnimationUtils.loadAnimation(this, R.anim.stats_animation).apply {
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {
                    textView.text = getString(R.string.animation_start)
                }

                override fun onAnimationEnd(animation: Animation?) {
                    textView.text = getString(R.string.animation_end)
                }

                override fun onAnimationRepeat(animation: Animation?) {
                    textView.text = getString(R.string.animation_repeat)
                }
            })
        }

        // "rotationAngle" → Поворачиваются только дуги (в onDraw), текст рисуется отдельно
        //
        //"rotation" → Поворачивается ВСЯ View целиком, включая фон, текст и все дочерние элементы

        // Анимация поворота
        val rotationAnimator = android.animation.ObjectAnimator.ofFloat(statsView, "rotationAngle", 0f, 360f)
        rotationAnimator.duration = 4000
        rotationAnimator.start()

        // Анимация прогресса рисования дуг
        val progressAnimator = android.animation.ValueAnimator.ofFloat(0f, 1f)
        progressAnimator.duration = 4000
        progressAnimator.addUpdateListener { animator ->
            val progress = animator.animatedValue as Float
            statsView.setAnimationProgress(progress)
        }
        progressAnimator.start()
    }
}


// КОД ИЗ ЛЕКЦИИ
//class MainActivity : AppCompatActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_main)
//
//        val statsView = findViewById<StatsView>(R.id.statsView)
//        statsView.data = listOf(
//            500F,
//            500F,
//            500F,
//            500F,
//        )
//
//        val textView = findViewById<TextView>(R.id.label)
//
//        statsView.startAnimation(
//            AnimationUtils.loadAnimation(this, R.anim.animation).apply {
//                setAnimationListener(object : Animation.AnimationListener {
//
//                    // Действия при начале анимации
//                    override fun onAnimationStart(animation: Animation?) {
//                        textView.text = getString(R.string.animation_start)
//                    }
//
//                    // Действия при завершении анимации
//                    override fun onAnimationEnd(animation: Animation?) {
//                        textView.text = getString(R.string.animation_end)
//                    }
//
//                    // Действия при повторении анимации
//                    override fun onAnimationRepeat(animation: Animation?) {
//                        textView.text = getString(R.string.animation_repeat)
//                    }
//
//                })
//            }
//        )
//    }
//}