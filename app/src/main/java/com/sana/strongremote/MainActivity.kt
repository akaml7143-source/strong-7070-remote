package com.sana.strongremote

import android.app.Activity
import android.content.Context
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        window.decorView.systemUiVisibility = 0
        val bitmap = assets.open("remote.jpg").use { BitmapFactory.decodeStream(it) }
        setContentView(RemoteSurface(this, bitmap))
    }

    private class RemoteSurface(private val activity: Activity, private val bitmap: Bitmap) : FrameLayout(activity) {
        private val crop = Rect(0, 0, bitmap.width, bitmap.height)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val irManager = activity.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        private val hasBuiltInIr = irManager?.hasIrEmitter() == true
        private var target = RectF()
        private data class Key(val name: String, val x: Float, val y: Float, val w: Float, val h: Float)

        private val keys = listOf(
            Key("POWER",306f,190f,38f,39f), Key("SAT",456f,190f,38f,39f),
            Key("1",306f,239f,49f,34f), Key("2",375f,239f,49f,34f), Key("3",444f,239f,49f,34f),
            Key("4",306f,282f,49f,34f), Key("5",375f,282f,49f,34f), Key("6",444f,282f,49f,34f),
            Key("7",306f,325f,49f,34f), Key("8",375f,325f,49f,34f), Key("9",444f,325f,49f,34f),
            Key("FIND",306f,368f,49f,34f), Key("0",375f,368f,49f,34f), Key("RECALL",444f,368f,49f,34f),
            Key("TMOK",301f,411f,46f,38f), Key("INFO",352f,411f,45f,38f), Key("AUDIO",404f,411f,45f,38f), Key("SLEEP",456f,411f,45f,38f),
            Key("FAV",344f,456f,42f,40f), Key("SATELLITE",411f,456f,42f,40f),
            Key("PAGE UP",302f,486f,42f,38f), Key("PAGE DOWN",456f,486f,42f,38f),
            Key("INFO",344f,511f,42f,39f), Key("GUIDE",411f,511f,42f,39f),
            Key("MUTE",298f,568f,44f,40f), Key("SUB",350f,568f,44f,40f), Key("MENU COLOR",402f,568f,44f,40f), Key("RES",454f,568f,44f,40f),
            Key("UP",373f,600f,53f,35f), Key("LEFT",318f,650f,37f,54f), Key("OK",370f,650f,60f,58f), Key("RIGHT",451f,650f,37f,54f), Key("DOWN",373f,719f,53f,35f),
            Key("MENU",295f,726f,42f,37f), Key("EXIT",461f,726f,42f,37f),
            Key("ZOOM",300f,778f,47f,27f), Key("V FORMAT",451f,778f,47f,27f),
            Key("FILE LIST",300f,811f,47f,31f), Key("USER REMOVE",350f,811f,47f,31f), Key("DVR LIST",401f,811f,47f,31f), Key("DVR INFO",451f,811f,47f,31f),
            Key("REWIND",300f,850f,47f,29f), Key("FAST FORWARD",350f,850f,47f,29f), Key("PREVIOUS",401f,850f,47f,29f), Key("NEXT",451f,850f,47f,29f),
            Key("STOP",300f,891f,47f,30f), Key("PAUSE",350f,891f,47f,30f), Key("PLAY",401f,891f,47f,30f), Key("STOP",451f,891f,47f,30f)
        )

        init {
            setBackgroundColor(android.graphics.Color.BLACK)
            isFocusable = true
            val background = object : View(activity) {
                override fun onDraw(canvas: Canvas) {
                    super.onDraw(canvas)
                    canvas.drawBitmap(bitmap, crop, target, paint)
                }
            }
            addView(background, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
            post {
                val message = if (hasBuiltInIr) "الواجهة جاهزة؛ يلزم اعتماد شفرات STRONG قبل الإرسال"
                    else "تم تحميل ريموت STRONG؛ هاتفك لا يحتوي مرسل IR داخلياً"
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
            }
            keys.forEach { key ->
                val hit = View(activity).apply {
                    isClickable = true
                    isFocusable = true
                    contentDescription = key.name
                    setOnClickListener {
                        val message = if (hasBuiltInIr) "تم الضغط على " + key.name + "؛ لم تُعتمد شفرة الإرسال بعد"
                            else "تم الضغط على " + key.name
                        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
                    }
                }
                addView(hit)
            }
        }

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            val scale = minOf(w.toFloat() / crop.width(), h.toFloat() / crop.height())
            val dw = crop.width() * scale
            val dh = crop.height() * scale
            val left = (w - dw) / 2f
            val top = (h - dh) / 2f
            target = RectF(left, top, left + dw, top + dh)
            invalidate()
        }

        override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
            val bg = getChildAt(0)
            bg.layout(0, 0, width, height)
            val sx = target.width() / crop.width().toFloat()
            val sy = target.height() / crop.height().toFloat()
            keys.forEachIndexed { index, key ->
                val child = getChildAt(index + 1)
                val left = target.left + (key.x - crop.left) * sx
                val top = target.top + (key.y - crop.top) * sy
                child.layout(left.toInt(), top.toInt(), (left + key.w * sx).toInt(), (top + key.h * sy).toInt())
            }
        }
    }
}