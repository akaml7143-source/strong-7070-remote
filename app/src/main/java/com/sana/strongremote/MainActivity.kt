package com.sana.strongremote

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val gold = Color.rgb(224, 177, 63)
    private val dark = Color.rgb(15, 17, 19)
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = dark
        window.navigationBarColor = dark

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(16, 12, 16, 12)
            setBackgroundColor(dark)
        }

        val title = TextView(this).apply {
            text = "STRONG 7070 HD3D"
            textSize = 21f
            setTextColor(gold)
            gravity = Gravity.CENTER
            setPadding(8, 4, 8, 10)
        }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))

        val lcd = TextView(this).apply {
            text = "STRONG  •  7070"
            textSize = 19f
            setTextColor(Color.rgb(116, 255, 130))
            gravity = Gravity.CENTER
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(18, 42, 27))
        }
        root.addView(lcd, LinearLayout.LayoutParams(-1, 54).apply {
            setMargins(8, 0, 8, 12)
        })

        status = TextView(this).apply {
            text = "اختر زراً لاختبار استجابة الواجهة"
            textSize = 12f
            setTextColor(gold)
            gravity = Gravity.CENTER
            setPadding(4, 2, 4, 8)
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2))

        val powerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        powerRow.addView(makeButton("POWER", true), weightedParams())
        powerRow.addView(makeButton("MUTE"), weightedParams())
        root.addView(powerRow)

        val keys = listOf(
            listOf("TV/RADIO", "MENU", "BACK"),
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("FAV", "0", "INFO"),
            listOf("EPG", "AUDIO", "EXIT")
        )
        keys.forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { label -> line.addView(makeButton(label), weightedParams()) }
            root.addView(line)
        }

        val directionTitle = TextView(this).apply {
            text = "التنقّل والتحكم"
            textSize = 14f
            setTextColor(gold)
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 4)
        }
        root.addView(directionTitle)

        val pad = GridLayout(this).apply {
            columnCount = 3
            rowCount = 3
            useDefaultMargins = false
        }
        val directions = listOf(" ", "▲", " ", "◀", "OK", "▶", " ", "▼", " ")
        directions.forEach { label ->
            val b = if (label.isBlank()) TextView(this).apply {
                text = ""
            } else makeButton(label, label == "OK")
            val p = GridLayout.LayoutParams().apply {
                width = 0
                height = 48
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(3, 3, 3, 3)
            }
            pad.addView(b, p)
        }
        root.addView(pad, LinearLayout.LayoutParams(-1, 162).apply {
            setMargins(18, 0, 18, 4)
        })

        val extra = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        listOf("CH+", "VOL+", "VOL-", "CH-").forEach {
            extra.addView(makeButton(it), weightedParams())
        }
        root.addView(extra)

        val note = TextView(this).apply {
            text = "وضع تجريبي: الضغط يسجّل الأمر داخل التطبيق فقط؛ إرسال IR غير مفعّل."
            textSize = 11f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 2)
        }
        root.addView(note, LinearLayout.LayoutParams(-1, -2))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }
        setContentView(scroll)
    }

    private fun weightedParams() = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    ).apply { setMargins(3, 3, 3, 3) }

    private fun makeButton(label: String, important: Boolean = false): Button {
        return Button(this).apply {
            text = label
            textSize = if (label.length > 5) 10f else 12f
            isAllCaps = false
            minHeight = 44
            setTextColor(Color.WHITE)
            setBackgroundColor(
                when {
                    label == "POWER" -> Color.rgb(160, 35, 35)
                    important -> Color.rgb(125, 91, 31)
                    else -> Color.rgb(48, 52, 56)
                }
            )
            setOnClickListener {
                status.text = "آخر زر تم ضغطه: $label"
            }
        }
    }
}
