package com.sana.strongremote

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val gold = Color.rgb(224, 177, 63)
    private val dark = Color.rgb(25, 27, 29)
    private val labels = listOf(
        "POWER", "MUTE", "TV/RADIO", "MENU",
        "1", "2", "3", "BACK",
        "4", "5", "6", "EXIT",
        "7", "8", "9", "EPG",
        "FAV", "0", "INFO", "AUDIO"
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = dark
        window.navigationBarColor = dark
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(12, 13, 14))
        }
        val title = TextView(this).apply {
            text = "STRONG 7070 HD3D"
            textSize = 22f
            setTextColor(gold)
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 18)
        }
        root.addView(title)
        val grid = GridLayout(this).apply {
            columnCount = 4
            rowCount = 5
        }
        labels.forEach { label ->
            val b = Button(this).apply {
                text = label
                textSize = 12f
                setTextColor(Color.WHITE)
                setBackgroundColor(if (label == "POWER") Color.rgb(170, 35, 35) else Color.rgb(48, 51, 54))
                isAllCaps = false
                setOnClickListener {
                    // IR transmission will be connected after identifying a compatible USB-C IR transmitter.
                }
            }
            val p = GridLayout.LayoutParams().apply {
                width = 0
                height = 62
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(4, 4, 4, 4)
            }
            grid.addView(b, p)
        }
        root.addView(grid, LinearLayout.LayoutParams(-1, -2))
        val nav = TextView(this).apply {
            text = "▲\n◀       OK       ▶\n▼"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 18, 12, 18)
            setBackgroundColor(Color.rgb(38, 41, 44))
        }
        root.addView(nav, LinearLayout.LayoutParams(-1, 190).apply { setMargins(0, 14, 0, 10) })
        val note = TextView(this).apply {
            text = "واجهة تجريبية — إرسال الأشعة تحت الحمراء غير مفعّل بعد"
            textSize = 13f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        root.addView(note)
        setContentView(root)
    }
}
