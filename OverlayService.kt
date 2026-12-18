package br.com.drivercontrol

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var panel: View? = null
    private lateinit var params: WindowManager.LayoutParams
    private var expanded = true

    override fun onCreate() {
        super.onCreate()
        startAsForeground()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun startAsForeground() {
        val channelId = "drivercontrol_overlay"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "DriverControl ativo", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val notification: Notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
                .setContentTitle("DriverControl está ativo")
                .setContentText("A janela flutuante foi iniciada por você.")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("DriverControl está ativo")
                .setContentText("A janela flutuante foi iniciada por você.")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build()
        }
        startForeground(31, notification)
    }

    private fun showPanel() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(15, 29, 47))
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "DriverControl"
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 20, 8)
        }
        val minimize = TextView(this).apply {
            text = "—"
            textSize = 22f
            setTextColor(Color.rgb(56, 220, 157))
            setPadding(12, 0, 12, 8)
            setOnClickListener { togglePanel() }
        }
        val close = TextView(this).apply {
            text = "×"
            textSize = 24f
            setTextColor(Color.WHITE)
            setPadding(12, 0, 0, 8)
            setOnClickListener { stopSelf() }
        }
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(minimize)
        top.addView(close)

        val status = TextView(this).apply {
            text = "JANELA FLUTUANTE ATIVA"
            textSize = 11f
            setTextColor(Color.rgb(56, 220, 157))
            setPadding(0, 8, 0, 8)
        }
        val info = TextView(this).apply {
            text = "Próxima etapa: leitura autorizada da oferta.\n\nAinda não estamos lendo Uber ou 99."
            textSize = 14f
            setTextColor(Color.rgb(220, 229, 240))
            setPadding(0, 4, 0, 4)
        }
        container.addView(top)
        container.addView(status)
        container.addView(info)

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 18
            y = 180
        }

        container.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX - (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(container, params)
                        return true
                    }
                }
                return false
            }
        })

        panel = container
        windowManager.addView(container, params)
    }

    private fun togglePanel() {
        val view = panel ?: return
        val childInfo = (view as LinearLayout).getChildAt(2)
        expanded = !expanded
        childInfo.visibility = if (expanded) View.VISIBLE else View.GONE
    }

    override fun onDestroy() {
        panel?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        panel = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
