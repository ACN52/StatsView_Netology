package ru.netology.statsview2

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(R.layout.activity_main)

        findViewById<StatsView>(R.id.statsView).data = listOf(
            500F,
            500F,
            500F,
            500F,
        )

        // КОД ИЗ ЛЕКЦИИ
//        findViewById<StatsView>(R.id.statsView).data = listOf(
//        0.25F,
//        0.25F,
//        0.25F,
//        0.25F
//        )
    }
}