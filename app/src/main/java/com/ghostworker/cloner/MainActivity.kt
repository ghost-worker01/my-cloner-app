package com.ghostworker.cloner

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "Clone App\nKerangka awal siap (Android 16 / arm64-v8a)"
            textSize = 18f
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        setContentView(layout)
    }
}
