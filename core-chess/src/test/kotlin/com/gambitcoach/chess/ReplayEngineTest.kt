package com.gambitcoach.chess

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReplayEngineTest {
    @Test
    fun replaysOpeningAndProducesFenAndUci() {
        val game = PgnParser().parse("1. e4 e5 2. Nf3 Nc6")
        val positions = ReplayEngine().replay(game.moves)

        assertEquals(4, positions.size)
        assertEquals("e4", positions[0].san)
        assertEquals("e2e4", positions[0].uciMove)
        assertTrue(positions[0].fenAfter.contains(" b "))
        assertEquals("g1f3", positions[2].uciMove)
    }
}
