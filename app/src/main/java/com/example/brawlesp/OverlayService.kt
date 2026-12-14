package com.example.brawlesp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import kotlin.math.abs

/** Draws synthetic test targets only. It never reads another app's memory or screen. */
class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var drawingView: TestTargetView? = null
    private var control: TextView? = null
    private var enabled = true

    override fun onCreate() {
        super.onCreate()
        val notifications = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notifications.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Test overlay", NotificationManager.IMPORTANCE_LOW)
            )
        }
        startForeground(
            NOTIFICATION_ID,
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle("Overlay test")
                .setContentText("Synthetic test boxes are active")
                .setOngoing(true)
                .build()
        )
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        addDrawingLayer()
        addFloatingControl()
    }

    private fun overlayWindowType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    private fun addDrawingLayer() {
        val view = TestTargetView(this)
        drawingView = view
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        windowManager.addView(view, params)
    }

    private fun addFloatingControl() {
        val button = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 13f
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.argb(225, 25, 35, 45))
            text = controlLabel()
            setOnClickListener {
                enabled = !enabled
                drawingView?.visibility = if (enabled) View.VISIBLE else View.INVISIBLE
                text = controlLabel()
            }
        }
        control = button
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 160
        }
        button.setOnTouchListener(object : View.OnTouchListener {
            private var downX = 0f
            private var downY = 0f
            private var startX = 0
            private var startY = 0
            private var dragging = false

            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.rawX
                        downY = event.rawY
                        startX = params.x
                        startY = params.y
                        dragging = false
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - downX).toInt()
                        val dy = (event.rawY - downY).toInt()
                        if (abs(dx) + abs(dy) > 12) dragging = true
                        if (dragging) {
                            params.x = startX + dx
                            params.y = startY + dy
                            windowManager.updateViewLayout(button, params)
                            return true
                        }
                    }
                    MotionEvent.ACTION_UP -> if (dragging) return true
                    MotionEvent.ACTION_CANCEL -> return dragging
                }
                return false
            }
        })
        windowManager.addView(button, params)
    }

    private fun controlLabel() = if (enabled) "TEST BOXES: ON" else "TEST BOXES: OFF"

    override fun onDestroy() {
        drawingView?.let { if (it.isAttachedToWindow) windowManager.removeView(it) }
        control?.let { if (it.isAttachedToWindow) windowManager.removeView(it) }
        drawingView = null
        control = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private class TestTargetView(context: android.content.Context) : View(context) {
        private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(70, 235, 150)
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(70, 235, 150)
            strokeWidth = 3f
        }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
        }
        private external fun nativeTestRects(screenWidth: Int, screenHeight: Int): FloatArray

        init { System.loadLibrary("brawlesp") }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val rectangles = try {
                nativeTestRects(width, height)
            } catch (_: UnsatisfiedLinkError) {
                floatArrayOf()
            }
            var index = 0
            while (index + 3 < rectangles.size) {
                val x = rectangles[index]
                val y = rectangles[index + 1]
                val rectWidth = rectangles[index + 2]
                val rectHeight = rectangles[index + 3]
                if (x.isFinite() && y.isFinite() && rectWidth > 0f && rectHeight > 0f) {
                    canvas.drawRect(x, y, x + rectWidth, y + rectHeight, boxPaint)
                    canvas.drawLine(width / 2f, height.toFloat(), x + rectWidth / 2f, y + rectHeight, linePaint)
                    canvas.drawText("SYNTHETIC TARGET", x, (y - 8f).coerceAtLeast(26f), textPaint)
                }
                index += 4
            }
        }
    }

    companion object {
        private const val CHANNEL_ID = "overlay_test_channel"
        private const val NOTIFICATION_ID = 41
    }
}
