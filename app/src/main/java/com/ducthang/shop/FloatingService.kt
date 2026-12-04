package com.ducthang.shop

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Switch

class FloatingService : Service() {
    private lateinit var windowManager: WindowManager
    private var switchView: Switch? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showFloatingSwitch()
    }

    private fun showFloatingSwitch() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 50
        params.y = 200

        switchView = Switch(this).apply {
            text = "AIM"
            setTextColor(Color.GREEN)
            isChecked = AimbotService.isAimbotActive
            setOnCheckedChangeListener { _, isChecked ->
                AimbotService.isAimbotActive = isChecked
            }
        }
        windowManager.addView(switchView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (switchView != null) windowManager.removeView(switchView)
    }
}
