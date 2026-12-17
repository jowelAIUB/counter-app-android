package com.example.counter

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var db: CounterDb
    private var session: CounterSession? = null
    private var count = 0

    private lateinit var sessionView: TextView
    private lateinit var countView: TextView
    private lateinit var plus: Button
    private lateinit var minus: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = CounterDb(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        // Header: session name + Clear button
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(32, 24, 16, 24)
        }
        sessionView = TextView(this).apply {
            textSize = 20f
            setTextColor(Color.DKGRAY)
            setTypeface(typeface, Typeface.BOLD)
        }
        val clear = Button(this).apply {
            text = "Clear"
            setOnClickListener { confirmClear() }
        }
        header.addView(sessionView, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(clear)

        plus = Button(this).apply {
            text = "+"
            textSize = 64f
            setOnClickListener { change(+1) }
        }
        countView = TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 96f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.BLACK)
        }
        minus = Button(this).apply {
            text = "−"
            textSize = 64f
            setOnClickListener { change(-1) }
        }

        fun weighted() = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        root.addView(header, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        root.addView(plus, weighted())
        root.addView(countView, weighted())
        root.addView(minus, weighted())
        setContentView(root)

        session = db.currentSession()
        count = session?.count ?: 0
        update()
        if (session == null) askSessionName()
    }

    private fun change(delta: Int) {
        val s = session ?: return askSessionName()
        count += delta
        db.saveCount(s.id, count)   // persisted on every press
        update()
    }

    private fun update() {
        val s = session
        sessionView.text = s?.name ?: "No session"
        countView.text = count.toString()
        plus.isEnabled = s != null
        minus.isEnabled = s != null
    }

    private fun askSessionName() {
        val input = EditText(this).apply {
            hint = "Session name"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setSingleLine()
        }
        val container = LinearLayout(this).apply {
            setPadding(48, 16, 48, 0)
            addView(input, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        AlertDialog.Builder(this)
            .setTitle("New session")
            .setView(container)
            .setCancelable(false)
            .setPositiveButton("Start") { _, _ ->
                val name = input.text.toString().trim().ifEmpty { "Session" }
                session = db.createSession(name)
                count = 0
                update()
            }
            .show()
    }

    private fun confirmClear() {
        val s = session ?: return askSessionName()
        AlertDialog.Builder(this)
            .setTitle("Clear \"${s.name}\"?")
            .setMessage("This deletes the session and its count (${count}).")
            .setPositiveButton("Clear") { _, _ ->
                db.clearSession(s.id)
                session = null
                count = 0
                update()
                askSessionName()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}
