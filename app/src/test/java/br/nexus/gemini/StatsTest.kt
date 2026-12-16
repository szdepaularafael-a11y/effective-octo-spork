package br.nexus.gemini

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsTest {
    @Test fun scoreIsSmoothed() {
        assertEquals(0.5, StatsLogic.score(Rec("a", 0, 0, 0)), 1e-9)
        assertTrue(StatsLogic.score(Rec("a", 1, 1, 0)) < StatsLogic.score(Rec("a", 10, 10, 0)))
    }

    @Test fun useAndMarkAccumulate() {
        var l = emptyList<Rec>()
        l = StatsLogic.recordUse(l, "plan")
        l = StatsLogic.mark(l, "plan", true)
        l = StatsLogic.mark(l, "plan", false)
        assertEquals(Rec("plan", 1, 1, 1), l.first())
    }

    @Test fun rankPutsBestFirstAndIsStableForTies() {
        val l = listOf(Rec("b", 5, 5, 0), Rec("a", 5, 0, 5))
        assertEquals(listOf("b", "x", "a"), StatsLogic.rank(listOf("a", "x", "b"), l))
        assertEquals(listOf("p", "q"), StatsLogic.rank(listOf("p", "q"), emptyList()))
    }

    @Test fun codecRoundTripAndRejectsGarbage() {
        val l = listOf(Rec("a", 3, 2, 1), Rec("b", 0, 0, 0))
        assertEquals(l, StatsLogic.decode(StatsLogic.encode(l)))
        assertEquals(0, StatsLogic.decode("lixo\nNG1||1|1|1\nNG1|a|-1|0|0\nNG1|a|x|0|0").size)
    }

    @Test fun templatesHaveUniqueIds() {
        assertEquals(Templates.all.size, Templates.all.map { it.id }.toSet().size)
    }
}
