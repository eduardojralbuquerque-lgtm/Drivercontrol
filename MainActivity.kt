package br.com.drivercontrol

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val overlayRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(0xFF0B1422.toInt())
        }

        val title = TextView(this).apply {
            text = "DriverControl"
            textSize = 30f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Versão Android 3.0 — primeira etapa"
            textSize = 16f
            setTextColor(0xFFB7C4D5.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 28)
        }
        val explanation = TextView(this).apply {
            text = "Esta versão inicial testa somente a janela flutuante. A leitura automática das ofertas da Uber e 99 ainda será desenvolvida e testada separadamente."
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 28)
        }
        val start = Button(this).apply {
            text = "Ativar janela flutuante"
            setOnClickListener { requestOverlayAndStart() }
        }
        val stop = Button(this).apply {
            text = "Fechar janela flutuante"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                Toast.makeText(this@MainActivity, "Janela fechada", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(explanation)
        root.addView(start)
        root.addView(stop)
        setContentView(root)
    }

    private fun requestOverlayAndStart() {
        if (Settings.canDrawOverlays(this)) {
            startOverlay()
        } else {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, overlayRequest)
        }
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == overlayRequest) {
            if (Settings.canDrawOverlays(this)) startOverlay()
            else Toast.makeText(this, "Permissão não concedida. A janela não foi ativada.", Toast.LENGTH_LONG).show()
        }
    }

    private fun startOverlay() {
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
        else startService(intent)
        Toast.makeText(this, "Janela flutuante ativada", Toast.LENGTH_SHORT).show()
    }
}
