package br.nexus.gemini

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/** Painel flutuante: copia modelos de pedido, abre o app Gemini e mede qual modelo funciona melhor para voce. */
class PanelUi(private val ctx: Context, private val maxHeightPx: Int, private val onClose: () -> Unit, private val onStop: () -> Unit) {
    private val lime = Color.parseColor("#C6FF00")
    private val violet = Color.parseColor("#7C4DFF")
    private val txt = Color.parseColor("#EDE7FF")
    private val muted = Color.parseColor("#9D8FC0")
    private var status = "Escolha um modelo: ele e copiado. Cole no Gemini e depois marque o resultado."
    private val content = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(8), dp(12), dp(12)) }

    val root: View = ScrollView(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, maxHeightPx)
        addView(content)
        background = GradientDrawable().apply { setColor(Color.parseColor("#F00B0716")); cornerRadius = dp(18).toFloat(); setStroke(dp(2), violet) }
    }

    init { render() }

    private fun dp(v: Int): Int = (v * ctx.resources.displayMetrics.density).toInt()

    private fun label(t: String, color: Int = txt, size: Float = 13f): TextView =
        TextView(ctx).apply { text = t; setTextColor(color); textSize = size; setPadding(0, dp(4), 0, dp(2)) }

    private fun btn(t: String, on: () -> Unit): Button = Button(ctx).apply {
        text = t; isAllCaps = false; setTextColor(txt); textSize = 12f; minHeight = dp(44); minimumHeight = dp(44)
        background = GradientDrawable().apply { setColor(Color.parseColor("#1A1230")); cornerRadius = dp(8).toFloat(); setStroke(dp(1), violet) }
        setOnClickListener { on() }
    }

    private fun row(vararg v: View): HorizontalScrollView = HorizontalScrollView(ctx).apply {
        val l = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        for (x in v) l.addView(x, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { rightMargin = dp(6) })
        addView(l)
    }

    private fun copy(t: Template) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("NEXUS", t.body))
        Store.saveStats(ctx, StatsLogic.recordUse(Store.stats(ctx), t.id))
        Store.setLastUsed(ctx, t.id)
        status = "Copiado: " + t.title + ". Abra o Gemini, cole, troque [COLE AQUI] pelo seu texto e, depois, marque o resultado."
        render()
    }

    private fun mark(ok: Boolean) {
        val id = Store.lastUsed(ctx)
        if (id.isEmpty() || Templates.byId(id) == null) { status = "Use um modelo antes de marcar o resultado."; render(); return }
        Store.saveStats(ctx, StatsLogic.mark(Store.stats(ctx), id, ok))
        status = "Resultado registrado para: " + Templates.byId(id)!!.title
        render()
    }

    private fun openGemini() {
        val i = ctx.packageManager.getLaunchIntentForPackage("com.google.android.apps.bard")
        if (i == null) { status = "App Gemini nao encontrado neste aparelho."; render(); return }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
    }

    fun render() {
        content.removeAllViews()
        val head = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        head.addView(label("NEXUS GEMINI X", lime, 16f), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        head.addView(btn("Fechar") { onClose() })
        content.addView(head)
        content.addView(row(btn("Abrir Gemini") { openGemini() }, btn("Funcionou") { mark(true) }, btn("Nao funcionou") { mark(false) }))
        content.addView(label(status, lime, 12f))
        content.addView(label("MODELOS (ordenados pelo seu proprio historico)", violet, 12f))
        val stats = Store.stats(ctx)
        val order = StatsLogic.rank(Templates.all.map { it.id }, stats)
        for (id in order) {
            val t = Templates.byId(id) ?: continue
            val r = stats.firstOrNull { it.id == id } ?: Rec(id, 0, 0, 0)
            content.addView(btn(t.title + "   (" + r.ok + " ok / " + r.fail + " falhas, nota " + String.format(Locale.US, "%.2f", StatsLogic.score(r)) + ")") { copy(t) })
        }
        content.addView(row(btn("PARAR NEXUS") { onStop() }))
        content.addView(label("Isto nao altera o Gemini nem o modelo de IA. Organiza seus pedidos e mede o que funciona.", muted, 10f))
    }
}
