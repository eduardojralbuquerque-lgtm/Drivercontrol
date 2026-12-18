package com.drivercontrol
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(32), dp(22), dp(22)); setBackgroundColor(0xFF0B1220.toInt()) }
        fun label(s: String, size: Float) = TextView(this).apply { text = s; textSize = size; setTextColor(0xFFFFFFFF.toInt()); setPadding(0, dp(8), 0, dp(8)) }
        root.addView(label("DriverControl", 28f))
        root.addView(label("Assistente experimental de ofertas Uber/99", 18f))
        root.addView(label("Ative as permissões. A leitura ocorre localmente. O app não aceita nem recusa corridas.", 14f))
        root.addView(Button(this).apply {
            text = "1. Permitir janela flutuante"
            setOnClickListener { if (android.os.Build.VERSION.SDK_INT >= 23) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) }
        }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(Button(this).apply {
            text = "2. Ativar leitura de ofertas"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(label("Depois, abra Uber ou 99. A leitura depende de como cada versão expõe o texto da oferta. Confira os valores antes de decidir.", 13f))
        setContentView(root)
    }
}
