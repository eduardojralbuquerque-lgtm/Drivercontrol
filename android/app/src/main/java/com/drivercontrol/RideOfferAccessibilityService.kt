package com.drivercontrol
import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView
import java.util.Locale

class RideOfferAccessibilityService : AccessibilityService() {
    private var wm: WindowManager? = null
    private var panel: TextView? = null
    private val ridePackages = setOf("com.ubercab.driver", "com.didi.driver", "com.ubercab", "com.app99")

    override fun onServiceConnected() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        show("DriverControl ativo\nAguardando oferta…")
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val consent = getSharedPreferences("drivercontrol_privacy", MODE_PRIVATE)
            .getBoolean("offer_reading_consent", false)
        if (!consent) {
            panel?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
            panel = null
            return
        }
        if (event == null || event.packageName?.toString() !in ridePackages) return
        val root = rootInActiveWindow ?: return
        val found = mutableListOf<String>()
        collect(root, found)
        val text = found.distinct().joinToString(" · ")
        if (text.isNotBlank()) show(parseOffer(text))
    }
    private fun collect(node: AccessibilityNodeInfo?, out: MutableList<String>) {
        if (node == null || out.size >= 250) return
        node.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(out::add)
        node.contentDescription?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let(out::add)
        for (i in 0 until node.childCount) collect(node.getChild(i), out)
    }
    private fun parseOffer(raw: String): String {
        val fareText = Regex("R\\$\\s?\\d{1,4}(?:[.,]\\d{2})?").find(raw)?.value
        val kmValues = Regex("\\d+(?:[.,]\\d+)?\\s?km", RegexOption.IGNORE_CASE).findAll(raw)
            .mapNotNull { it.value.replace(",", ".").replace(Regex("[^0-9.]"), "").toDoubleOrNull() }.toList()
        val minutes = Regex("\\d+\\s?(?:min|minutos)", RegexOption.IGNORE_CASE).find(raw)?.value
            ?.replace(Regex("[^0-9]"), "")?.toIntOrNull()
        val lines = mutableListOf("DriverControl · oferta detectada")
        if (fareText != null) lines.add("Valor: $fareText")
        if (kmValues.isNotEmpty()) lines.add("Distância(s): " + kmValues.joinToString(" + ") { String.format(Locale("pt","BR"), "%.1f km", it) })
        if (minutes != null) lines.add("Tempo identificado: $minutes min")
        val fare = fareText?.replace("R$", "")?.replace(" ", "")?.replace(".", "")?.replace(",", ".")?.toDoubleOrNull()
        if (fare != null && kmValues.isNotEmpty() && kmValues.sum() > 0) {
            lines.add(String.format(Locale("pt","BR"), "Bruto estimado: R$ %.2f/km", fare / kmValues.sum()))
        } else lines.add("Dados incompletos: confira a oferta manualmente.")
        lines.add("Leitura experimental — confirme todos os dados.")
        return lines.joinToString("\n")
    }
    private fun show(message: String) {
        val manager = wm ?: return
        if (panel == null) {
            val view = TextView(this).apply { textSize = 13f; setTextColor(0xFFFFFFFF.toInt()); setBackgroundColor(0xEE101827.toInt()); setPadding(22,16,22,16); elevation = 12f }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP or Gravity.END; x = 16; y = 120 }
            try { manager.addView(view, params); panel = view } catch (_: Exception) { return }
        }
        panel?.text = message
    }
    override fun onInterrupt() {}
    override fun onDestroy() {
        panel?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }
}
