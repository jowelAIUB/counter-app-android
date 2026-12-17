package com.example.counter

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private var count = 0
    private lateinit var countView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        count = savedInstanceState?.getInt(KEY_COUNT) ?: 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val plus = Button(this).apply {
            text = "+"
            textSize = 64f
            setOnClickListener { count++; update() }
        }

        countView = TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 96f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.BLACK)
        }

        val minus = Button(this).apply {
            text = "−"
            textSize = 64f
            setOnClickListener { count--; update() }
        }

        fun weighted() = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        root.addView(plus, weighted())
        root.addView(countView, weighted())
        root.addView(minus, weighted())

        setContentView(root)
        update()
    }

    private fun update() {
        countView.text = count.toString()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_COUNT, count)
    }

    companion object {
        private const val KEY_COUNT = "count"
    }
}
