package com.gambitcoach.chess

data class ReviewMove(
    val ply: Int,
    val san: String,
    val fenBefore: String,
    val fenAfter: String,
    val playedScoreCp: Int,
    val bestScoreCp: Int,
    val bestMove: String,
    val classification: MoveClassification,
    val coachComment: String
)

enum class MoveClassification(val label: String) {
    BOOK("Book"),
    BRILLIANT("Brilliant"),
    GREAT("Great"),
    BEST("Best"),
    GOOD("Good"),
    INACCURACY("Inaccuracy"),
    MISTAKE("Mistake"),
    BLUNDER("Blunder"),
    MISS("Miss")
}

fun classifyMove(lossCp: Int, wasForced: Boolean = false): MoveClassification = when {
    lossCp <= 10 -> MoveClassification.BEST
    lossCp <= 25 -> MoveClassification.GOOD
    lossCp <= 70 -> MoveClassification.INACCURACY
    lossCp <= 200 -> MoveClassification.MISTAKE
    else -> MoveClassification.BLUNDER
}
