package com.gambitcoach.chess

import org.alcibiade.chess.model.ChessBoardModel
import org.alcibiade.chess.persistence.FenMarshallerImpl
import org.alcibiade.chess.persistence.PgnMarshallerImpl
import org.alcibiade.chess.rules.ChessRulesImpl

 data class ReplayedPosition(
    val ply: Int,
    val san: String,
    val fenBefore: String,
    val fenAfter: String,
    val uciMove: String
)

class ReplayEngine {
    private val rules = ChessRulesImpl()
    private val fen = FenMarshallerImpl()
    private val pgn = PgnMarshallerImpl(rules)

    fun replay(moves: List<Move>): List<ReplayedPosition> {
        val board = ChessBoardModel().apply { setInitialPosition() }
        val result = mutableListOf<ReplayedPosition>()

        moves.forEachIndexed { index, move ->
            val before = fen.convertPositionToString(board)
            val path = pgn.convertPgnToMove(board, move.san)
            val updates = rules.getUpdatesForMove(board, path)
            updates.forEach { it.apply(board) }
            board.nextPlayerTurn()
            val after = fen.convertPositionToString(board)
            val uci = path.toString()
                .substringAfter("<")
                .substringBefore(">")
                .replace(":", "")
                .substringBefore("=")
                .lowercase()
            result += ReplayedPosition(index + 1, move.san, before, after, uci)
        }
        return result
    }
}
