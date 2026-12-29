package com.gambitcoach.chess

import kotlin.test.Test
import kotlin.test.assertEquals

class PuzzleGeneratorTest {
    @Test
    fun generatesPuzzleFromBlunderOnly() {
        val blunder = ReviewMove(12, "Nxh6", "start-fen", "after-fen", -300, 120, "Nxe5", MoveClassification.BLUNDER, "")
        val puzzles = PuzzleGenerator.generate(listOf(blunder))

        assertEquals(1, puzzles.size)
        assertEquals("Nxe5", puzzles[0].solutionUci)
        assertEquals("start-fen", puzzles[0].fen)
        assertEquals(1400, puzzles[0].ratingHint)
    }
}
