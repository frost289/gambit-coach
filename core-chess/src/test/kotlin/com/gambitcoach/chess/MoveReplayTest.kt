package com.gambitcoach.chess

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MoveReplayTest {
    @Test
    fun convertStandardMoveNumbersAndSanTokens() {
        val pgn = "1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 1-0"
        val game = PgnParser().parse(pgn)
        assertEquals(listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6"), game.moves.map { it.san })
    }

    @Test
    fun rejectsHeaderOnlyAsNoGame() {
        val game = PgnParser().parse("[Event \"Test\"]")
        assertTrue(game.moves.isEmpty())
    }
}
