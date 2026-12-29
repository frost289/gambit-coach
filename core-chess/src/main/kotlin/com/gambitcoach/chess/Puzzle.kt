package com.gambitcoach.chess

data class TacticalPuzzle(
    val fen: String,
    val sideToMove: String,
    val solutionUci: String,
    val solutionSan: String,
    val ratingHint: Int,
    val sourcePly: Int
)

object PuzzleGenerator {
    fun generate(reviews: List<ReviewMove>): List<TacticalPuzzle> = reviews
        .filter { it.classification == MoveClassification.MISTAKE || it.classification == MoveClassification.BLUNDER }
        .map { review ->
            val activeSide = if (review.ply % 2 == 1) "White" else "Black"
            TacticalPuzzle(
                fen = review.fenBefore,
                sideToMove = activeSide,
                solutionUci = review.bestMove,
                solutionSan = "${review.bestMove}",
                ratingHint = if (review.classification == MoveClassification.BLUNDER) 1400 else 1100,
                sourcePly = review.ply
            )
        }
}
