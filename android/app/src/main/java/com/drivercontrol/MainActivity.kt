package com.drivercontrol

import android.app.Activity
import android.app.AlertDialog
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
        val prefs = getSharedPreferences("drivercontrol_privacy", MODE_PRIVATE)
        if (prefs.getBoolean("offer_reading_consent", false)) {
            showMainScreen()
        } else {
            showDisclosure()
        }
    }

    private fun showDisclosure() {
        AlertDialog.Builder(this)
            .setTitle("Como o DriverControl usa a acessibilidade")
            .setMessage(
                "Para identificar ofertas enquanto você usa Uber ou 99, o DriverControl precisa ler textos e descrições que esses aplicativos exibem na tela. " +
                "Essas informações são processadas no próprio aparelho para estimar valor por quilômetro e tempo. " +
                "O DriverControl não envia o conteúdo da tela para servidores, não grava áudio, não toca nos botões da corrida e não aceita nem recusa viagens. " +
                "A leitura só acontece nas telas dos aplicativos de corrida reconhecidos. " +
                "Os resultados são experimentais; confira os dados antes de decidir. " +
                "Ao tocar em “Concordo e continuar”, você autoriza essa leitura."
            )
            .setCancelable(false)
            .setPositiveButton("Concordo e continuar") { _, _ ->
                getSharedPreferences("drivercontrol_privacy", MODE_PRIVATE)
                    .edit().putBoolean("offer_reading_consent", true).apply()
                showMainScreen()
            }
            .setNegativeButton("Não concordo") { _, _ ->
                showDeclinedScreen()
            }
            .show()
    }

    private fun showDeclinedScreen() {
        val root = baseLayout()
        root.addView(label("Sem autorização, a leitura das ofertas e a janela flutuante não serão ativadas.", 16f))
        root.addView(Button(this).apply {
            text = "Ler explicação novamente"
            setOnClickListener { showDisclosure() }
        })
        setContentView(root)
    }

    private fun baseLayout() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(32), dp(22), dp(22))
        setBackgroundColor(0xFF0B1220.toInt())
    }

    private fun label(s: String, size: Float) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(0xFFFFFFFF.toInt())
        setPadding(0, dp(8), 0, dp(8))
    }

    private fun showMainScreen() {
        val root = baseLayout()
        root.addView(label("DriverControl", 28f))
        root.addView(label("Assistente experimental de ofertas Uber/99", 18f))
        root.addView(label("A leitura autorizada ocorre localmente e somente nas telas dos aplicativos de corrida reconhecidos. O app não aceita nem recusa corridas.", 14f))
        root.addView(Button(this).apply {
            text = "1. Permitir janela flutuante"
            setOnClickListener {
                if (android.os.Build.VERSION.SDK_INT >= 23) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(Button(this).apply {
            text = "2. Ativar leitura de ofertas"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(label("Depois, abra Uber ou 99. A leitura depende de como cada versão expõe o texto da oferta. Confira os valores antes de decidir.", 13f))
        root.addView(Button(this).apply {
            text = "Revogar autorização de leitura"
            setOnClickListener {
                getSharedPreferences("drivercontrol_privacy", MODE_PRIVATE)
                    .edit().remove("offer_reading_consent").apply()
                showDeclinedScreen()
            }
        }, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        setContentView(root)
    }
}
