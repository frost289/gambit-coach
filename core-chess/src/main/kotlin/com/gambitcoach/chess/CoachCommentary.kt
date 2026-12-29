package com.gambitcoach.chess

enum class CoachTone { FRIENDLY, BALANCED, ROAST }

object CoachCommentary {
    fun reviewMove(move: ReviewMove, tone: CoachTone): String = when (move.classification) {
        MoveClassification.BLUNDER -> when (tone) {
            CoachTone.FRIENDLY -> "That was a heavy swing. The engine found ${move.bestMove}; pause and check every forcing move here."
            CoachTone.BALANCED -> "Blunder. ${move.bestMove} keeps the position under control; this one gave away ${kotlin.math.abs(move.playedScoreCp - move.bestScoreCp)} centipawns."
            CoachTone.ROAST -> "Wow. ${move.san} donated the position like it owed us money. The rescue was ${move.bestMove}."
        }
        MoveClassification.MISTAKE -> "Mistake. ${move.bestMove} was cleaner, and it avoids handing over the initiative."
        MoveClassification.INACCURACY -> "Inaccuracy: ${move.bestMove} keeps more of the advantage with less risk."
        MoveClassification.BEST, MoveClassification.GREAT, MoveClassification.BRILLIANT -> "Strong move. ${move.san} matches the practical direction of the position."
        MoveClassification.GOOD -> "Good move; ${move.bestMove} was the engine's best line."
        MoveClassification.BOOK -> "Opening book move."
        MoveClassification.MISS -> "Missed chance: ${move.bestMove} creates a much better result."
    }
}
