package com.example.sicnorp

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telecom.Call
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class CallActivity : Activity() {

    private lateinit var call: Call
    private lateinit var root: LinearLayout

    private val callback = object : Call.Callback() {
        override fun onStateChanged(c: Call, state: Int) = render()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        call = CallHolder.call ?: run { finish(); return }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#262626"))
        }
        setContentView(root)
        call.registerCallback(callback)
        render()
    }

    override fun onDestroy() {
        if (::call.isInitialized) call.unregisterCallback(callback)
        super.onDestroy()
    }

    private fun render() {
        if (call.state == Call.STATE_DISCONNECTED) { finish(); return }
        root.removeAllViews()

        val number = call.details.handle?.schemeSpecificPart ?: "Скрытый номер"
        root.addView(label(number, 26f, 0, 0, 0, 64))

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        if (call.state == Call.STATE_RINGING) {
            row.addView(circleButton("✖", "Decline", "#E5501A") { call.reject(false, null) })
            row.addView(circleButton("✔", "Accept", "#1FDB54") {
                call.answer(VideoProfile.STATE_AUDIO_ONLY)
            })
            row.addView(circleButton("↻", "Sicnorp", "#4A1FE0") { sicnorp() })
        } else {
            row.addView(circleButton("✖", "Завершить", "#E5501A") { call.disconnect() })
        }
        root.addView(row)
    }

    /** Сбросить входящий и сразу перезвонить на тот же номер. */
    private fun sicnorp() {
        val number = call.details.handle?.schemeSpecificPart
        if (number.isNullOrBlank()) {
            Toast.makeText(this, "Номер скрыт, перезвонить нельзя", Toast.LENGTH_LONG).show()
            call.reject(false, null)
            return
        }
        val app = applicationContext
        call.reject(false, null)
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                app.getSystemService(TelecomManager::class.java)
                    .placeCall(Uri.fromParts("tel", number, null), Bundle())
            } catch (e: SecurityException) {
                Toast.makeText(app, "Нет разрешения на звонки", Toast.LENGTH_LONG).show()
            }
        }, 400)
    }

    private fun circleButton(icon: String, text: String, color: String, onClick: () -> Unit): View {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(10), 0)
        }
        val circle = TextView(this).apply {
            this.text = icon
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(color))
            }
            layoutParams = LinearLayout.LayoutParams(dp(80), dp(80))
            setOnClickListener { onClick() }
        }
        col.addView(circle)
        col.addView(label(text, 15f, 0, 8, 0, 0))
        return col
    }

    private fun label(t: String, size: Float, l: Int, tp: Int, r: Int, b: Int) =
        TextView(this).apply {
            text = t
            textSize = size
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(l), dp(tp), dp(r), dp(b))
        }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
