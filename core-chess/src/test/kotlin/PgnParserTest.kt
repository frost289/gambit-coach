package com.gambitcoach.chess

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PgnParserTest {
    private val pgn = """
[Event "Live Chess"]
[White "A"]
[Black "B"]

1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 1-0
""".trimIndent()

    @Test
    fun parsesHeadersAndMoves() {
        val game = PgnParser().parse(pgn)
        assertEquals("A", game.headers["White"])
        assertEquals("B", game.headers["Black"])
        assertEquals("e4", game.moves[0].san)
        assertEquals("Nc6", game.moves[3].san)
        assertEquals("1-0", game.result)
    }

    @Test
    fun rejectsTextWithoutMoves() {
        val game = PgnParser().parse("[Event \"Test\"]")
        assertTrue(game.moves.isEmpty())
    }
}
