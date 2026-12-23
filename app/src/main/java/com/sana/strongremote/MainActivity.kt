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
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        window.decorView.systemUiVisibility = 0

        val bitmap = assets.open("remote.jpg").use { BitmapFactory.decodeStream(it) }
        val surface = RemoteSurface(this, bitmap)
        setContentView(surface)
    }

    private class RemoteSurface(
        private val activity: Activity,
        private val bitmap: Bitmap
    ) : FrameLayout(activity) {
        private val crop = Rect(300, 85, 560, 1000)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val irManager = activity.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        private val hasBuiltInIr = irManager?.hasIrEmitter() == true
        private var target = RectF()

        private data class Key(val name: String, val x: Float, val y: Float, val w: Float, val h: Float)

        private val keys = listOf(
            Key("POWER",354f,157f,44f,42f), Key("OK / SAT",513f,157f,42f,42f),
            Key("1",360f,206f,48f,34f), Key("2",431f,206f,48f,34f), Key("3",505f,206f,48f,34f),
            Key("4",360f,251f,48f,34f), Key("5",431f,251f,48f,34f), Key("6",505f,251f,48f,34f),
            Key("7",360f,296f,48f,34f), Key("8",431f,296f,48f,34f), Key("9",505f,296f,48f,34f),
            Key("FIND",360f,343f,48f,34f), Key("0",431f,343f,48f,34f), Key("RECALL",505f,343f,48f,34f),
            Key("TMOK",350f,390f,43f,38f), Key("INFO",410f,390f,43f,38f),
            Key("AUDIO",461f,390f,43f,38f), Key("SLEEP",515f,390f,43f,38f),
            Key("FAV",397f,443f,43f,42f), Key("SAT",468f,443f,43f,42f),
            Key("PAGE UP",351f,470f,40f,38f), Key("PAGE DOWN",514f,470f,40f,38f),
            Key("INFO",397f,497f,43f,38f), Key("GUIDE",468f,497f,43f,38f),
            Key("MUTE",350f,551f,47f,40f), Key("SUB",403f,551f,44f,38f),
            Key("MENU COLOR",459f,551f,46f,38f), Key("RES",513f,551f,43f,40f),
            Key("UP",431f,592f,58f,34f), Key("LEFT",368f,652f,35f,58f),
            Key("OK",431f,652f,62f,62f), Key("RIGHT",494f,652f,35f,58f),
            Key("DOWN",431f,716f,58f,34f),
            Key("MENU",345f,725f,38f,35f), Key("EXIT",520f,725f,38f,35f),
            Key("ZOOM",352f,782f,42f,28f), Key("V FORMAT",511f,782f,42f,28f),
            Key("FILE LIST",352f,827f,42f,28f), Key("USER REMOVE",405f,827f,42f,28f),
            Key("DVR LIST",459f,827f,42f,28f), Key("DVR INFO",512f,827f,42f,28f),
            Key("REWIND",352f,870f,42f,28f), Key("FAST FORWARD",405f,870f,42f,28f),
            Key("PREVIOUS",459f,870f,42f,28f), Key("NEXT",512f,870f,42f,28f),
            Key("STOP",352f,912f,42f,28f), Key("PAUSE",405f,912f,42f,28f),
            Key("PLAY",459f,912f,42f,28f), Key("STOP",512f,912f,42f,28f)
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
                val message = if (hasBuiltInIr) {
                    "الهاتف يدعم مرسل IR؛ شفرات STRONG 7070 HD3D لم تُثبت بعد"
                } else {
                    "واجهة الريموت جاهزة؛ لا يوجد مرسل IR داخلي في الهاتف"
                }
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
            }
            keys.forEach { key ->
                val hit = View(activity).apply {
                    isClickable = true
                    contentDescription = key.name
                    setOnClickListener {
                        val message = if (hasBuiltInIr) {
                            "تم اختيار ${key.name}؛ يلزم تأكيد شفرة هذا الطراز قبل الإرسال"
                        } else {
                            "تم اختيار ${key.name}؛ هاتفك لا يحتوي مرسل IR داخلياً"
                        }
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
                val right = left + key.w * sx
                val bottom = top + key.h * sy
                child.layout(left.toInt(), top.toInt(), right.toInt(), bottom.toInt())
            }
        }
    }
}
