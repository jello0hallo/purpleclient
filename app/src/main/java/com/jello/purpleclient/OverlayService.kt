
package com.jello.purpleclient

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var panel: LinearLayout

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 16, 20, 16)
            setBackgroundColor(Color.rgb(65, 25, 110))
        }

        val title = TextView(this).apply {
            text = "PURPLE CLIENT  ✕"
            textSize = 18f
            setTextColor(Color.WHITE)
            setOnClickListener { stopSelf() }
        }

        panel.addView(title)

        listOf(
            "CPS Counter",
            "Crosshair",
            "Armor HUD",
            "Potion HUD",
            "Keystrokes",
            "Coordinates"
        ).forEach { name ->
            var enabled = false
            val item = TextView(this).apply {
                text = "$name: OFF"
                textSize = 15f
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
                setOnClickListener {
                    enabled = !enabled
                    text = "$name: ${if (enabled) "ON" else "OFF"}"
                }
            }
            panel.addView(item)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 150
        }

        panel.setOnTouchListener(object : android.view.View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f

            override fun onTouch(v: android.view.View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x
                        startY = params.y
                        touchX = event.rawX
                        touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (event.rawX - touchX).toInt()
                        params.y = startY + (event.rawY - touchY).toInt()
                        windowManager.updateViewLayout(panel, params)
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(panel, params)
    }

    override fun onDestroy() {
        if (::panel.isInitialized && panel.isAttachedToWindow) {
            windowManager.removeView(panel)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
