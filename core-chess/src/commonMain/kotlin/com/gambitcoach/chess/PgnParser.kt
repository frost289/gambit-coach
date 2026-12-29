package com.gambitcoach.chess

data class Move(val from: String, val to: String, val san: String)

class PgnParser {
    fun parse(pgn: String): List<Move> {
        // Very simple regex-based parser for demonstration
        // In a real implementation, use a more robust library or grammar
        val moveRegex = Regex("""(\d+\.)\s*([a-h][1-8][a-h][1-8]|[O-O]+(-[O-O]+)*[+#]?|[a-zA-Z]+[a-zA-Z0-9+#]*)""")
        return moveRegex.findAll(pgn).map { match ->
            Move("", "", match.groupValues[2])
        }.toList()
    }
}
