package com.gambitcoach.chess

data class Move(val san: String)

data class PgnGame(
    val headers: Map<String, String>,
    val moves: List<Move>,
    val result: String
)

class PgnParser {
    fun parse(pgn: String): PgnGame {
        val headers = mutableMapOf<String, String>()
        val headerRegex = Regex("\\[([^\\s\\]]+)\\s+\"([^\"]*)\"\\]")
        headerRegex.findAll(pgn).forEach { match ->
            headers[match.groupValues[1]] = match.groupValues[2]
        }

        val headerStart = pgn.indexOf("\n\n")
        val moveText = if (headerStart >= 0) pgn.substring(headerStart + 2) else pgn
            .replace(Regex("\\{[^}]*\\}"), " ")
            .replace(Regex("\\([^)]*\\)"), " ")

        val pieces = moveText.split(Regex("\\s+"))
        val hasMovetext = pieces.any { it matches Regex("^\\d+\\.$") } || pieces.any { it matches Regex("^[KQRBN]?[a-h]?[1-8]?x?[a-h][1-8](=[QRBN])?[+#]?$|^O-O(-O)?[+#]?$") }
        val moves = if (!hasMovetext) emptyList() else pieces
            .filter { it.isNotBlank() }
            .filterNot { it matches Regex("^\\d+\\.$") }
            .filterNot { it matches Regex("^\\d+\\.{2,3}$") }
            .filterNot { it in setOf("1-0", "0-1", "1/2-1/2", "*") }
            .map { token ->
                Move(token.trimEnd(',', ';').replace(Regex("\\$[0-9]+$"), ""))
            }

        val result = headers["Result"]
            ?: pieces.lastOrNull { it in setOf("1-0", "0-1", "1/2-1/2", "*") }
            ?: "*"

        return PgnGame(headers, moves, result)
    }
}
