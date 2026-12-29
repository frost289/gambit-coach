package com.gambitcoach.chess

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReviewLogicTest {
    @Test
    fun lossThresholdsClassifyMoves() {
        assertEquals(MoveClassification.BEST, classifyMove(8))
        assertEquals(MoveClassification.GOOD, classifyMove(20))
        assertEquals(MoveClassification.INACCURACY, classifyMove(60))
        assertEquals(MoveClassification.MISTAKE, classifyMove(150))
        assertEquals(MoveClassification.BLUNDER, classifyMove(350))
    }

    @Test
    fun roastModeNamesTheBestMoveForABlunder() {
        val move = ReviewMove(12, "Nxh6", "start", "after", -300, 120, "Nxe5", MoveClassification.BLUNDER, "")
        val text = CoachCommentary.reviewMove(move, CoachTone.ROAST)
        assertTrue(text.contains("Nxe5"))
        assertTrue(text.contains("Nxh6"))
    }
}
