package br.nexus.gemini

/** Estatistica por modelo de pedido: usos, resultados marcados pelo usuario (funcionou / nao funcionou). */
data class Rec(val id: String, val uses: Int, val ok: Int, val fail: Int)

object StatsLogic {
    /** Suavizacao de Laplace: sem dados = 0.5; evita que 1 voto defina o ranking. */
    fun score(r: Rec): Double = (r.ok + 1.0) / (r.ok + r.fail + 2.0)

    fun recordUse(list: List<Rec>, id: String): List<Rec> = update(list, id) { Rec(it.id, it.uses + 1, it.ok, it.fail) }

    fun mark(list: List<Rec>, id: String, ok: Boolean): List<Rec> =
        update(list, id) { if (ok) Rec(it.id, it.uses, it.ok + 1, it.fail) else Rec(it.id, it.uses, it.ok, it.fail + 1) }

    private fun update(list: List<Rec>, id: String, f: (Rec) -> Rec): List<Rec> {
        val has = list.any { it.id == id }
        val base = if (has) list else list + Rec(id, 0, 0, 0)
        return base.map { if (it.id == id) f(it) else it }
    }

    fun rank(ids: List<String>, list: List<Rec>): List<String> =
        ids.sortedWith(compareByDescending<String> { id -> score(list.firstOrNull { it.id == id } ?: Rec(id, 0, 0, 0)) }.thenBy { ids.indexOf(it) })

    fun encode(list: List<Rec>): String = list.joinToString("\n") { "NG1|" + it.id + "|" + it.uses + "|" + it.ok + "|" + it.fail }

    fun decode(text: String): List<Rec> {
        val out = ArrayList<Rec>()
        for (line in text.lines()) {
            val p = line.split("|")
            if (p.size != 5 || p[0] != "NG1" || p[1].isEmpty()) continue
            val u = p[2].toIntOrNull() ?: continue
            val o = p[3].toIntOrNull() ?: continue
            val f = p[4].toIntOrNull() ?: continue
            if (u < 0 || o < 0 || f < 0) continue
            out.add(Rec(p[1], u, o, f))
        }
        return out
    }
}
