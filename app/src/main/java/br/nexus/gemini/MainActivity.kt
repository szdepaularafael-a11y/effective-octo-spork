package br.nexus.gemini

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var info: TextView
    private val violet = Color.parseColor("#7C4DFF")
    private val lime = Color.parseColor("#C6FF00")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setBackgroundColor(Color.parseColor("#07040F"))
        col.setPadding(dp(18), dp(28), dp(18), dp(24))
        col.addView(text("NEXUS GEMINI X", lime, 24f))
        col.addView(text("Painel flutuante com modelos de pedido para IA, abertura do Gemini e medicao do que funciona melhor para voce.", Color.WHITE, 14f))
        col.addView(button("1. Permitir sobreposicao (bolha)") { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + packageName))) })
        col.addView(button("2. Permitir notificacoes") { if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1) })
        col.addView(button("INICIAR PAINEL FLUTUANTE", true) {
            if (Settings.canDrawOverlays(this)) startForegroundService(Intent(this, OrbService::class.java)) else info.text = "Falta a permissao de sobreposicao (passo 1)."
        })
        col.addView(button("PARAR PAINEL") { startService(Intent(this, OrbService::class.java).setAction(OrbService.ACTION_STOP)) })
        col.addView(button("Zerar estatisticas") { Store.saveStats(this, emptyList()); refresh() })
        info = text("", Color.parseColor("#B8A8E0"), 12f)
        col.addView(info)
        setContentView(ScrollView(this).apply { addView(col) })
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val notif = Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED
        val stats = Store.stats(this)
        val sb = StringBuilder()
        sb.append("Sobreposicao: ").append(if (Settings.canDrawOverlays(this)) "OK" else "pendente")
        sb.append("\nNotificacoes: ").append(if (notif) "OK" else "pendente")
        sb.append("\nGemini instalado: ").append(if (packageManager.getLaunchIntentForPackage("com.google.android.apps.bard") != null) "sim" else "nao")
        sb.append("\n\nRANKING DOS MODELOS (seu historico)\n")
        for (id in StatsLogic.rank(Templates.all.map { it.id }, stats)) {
            val r = stats.firstOrNull { it.id == id } ?: Rec(id, 0, 0, 0)
            sb.append(Templates.byId(id)!!.title).append(": ").append(r.uses).append(" usos, ").append(r.ok).append(" ok, ").append(r.fail).append(" falhas, nota ").append(String.format(Locale.US, "%.2f", StatsLogic.score(r))).append("\n")
        }
        sb.append("\nA nota so e estimativa do SEU uso (suavizada); nao mede a qualidade do modelo.")
        info.text = sb.toString()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun text(t: String, c: Int, size: Float): TextView {
        val v = TextView(this)
        v.text = t; v.setTextColor(c); v.textSize = size; v.setPadding(0, dp(8), 0, dp(8))
        return v
    }

    private fun button(t: String, primary: Boolean = false, on: () -> Unit): Button {
        val b = Button(this)
        b.text = t; b.isAllCaps = false; b.minHeight = dp(52); b.minimumHeight = dp(52)
        if (primary) { b.setTextColor(Color.BLACK); b.setBackgroundColor(lime) }
        b.setOnClickListener { on() }
        return b
    }
}
