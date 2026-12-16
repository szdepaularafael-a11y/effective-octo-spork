package br.nexus.gemini

import android.content.Context

object Store {
    private fun p(c: Context) = c.getSharedPreferences("nexus_gemini", Context.MODE_PRIVATE)
    fun orbX(c: Context): Int = p(c).getInt("ox", 0)
    fun orbY(c: Context): Int = p(c).getInt("oy", 400)
    fun saveOrb(c: Context, x: Int, y: Int) { p(c).edit().putInt("ox", x).putInt("oy", y).apply() }
    fun stats(c: Context): List<Rec> = StatsLogic.decode(p(c).getString("stats", "") ?: "")
    fun saveStats(c: Context, l: List<Rec>) { p(c).edit().putString("stats", StatsLogic.encode(l)).apply() }
    fun lastUsed(c: Context): String = p(c).getString("last", "") ?: ""
    fun setLastUsed(c: Context, id: String) { p(c).edit().putString("last", id).apply() }
}
