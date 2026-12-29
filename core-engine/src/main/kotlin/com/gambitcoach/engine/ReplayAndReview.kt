package com.gambitcoach.engine

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter

data class ReplayPosition(
    val ply: Int,
    val san: String,
    val uciMove: String,
    val fenBefore: String,
    val fenAfter: String,
    val beforeScore: UciInfo,
    val afterScore: UciInfo
)

class StockfishReplay(private val process: Process) {
    private val input = BufferedWriter(OutputStreamWriter(process.outputStream))
    private val output = BufferedReader(InputStreamReader(process.inputStream))

    fun init() {
        input.write("uci\nsetoption name Threads value 2\nsetoption name Hash value 128\nsetoption name MultiPV value 1\nisready\n")
        input.flush()
        while (output.readLine() != "readyok") {}
    }

    fun replay(sanMoves: List<String>, depth: Int = 12): List<ReplayPosition> {
        val positions = mutableListOf<ReplayPosition>()
        var uciMoves = mutableListOf<String>()
        sanMoves.forEachIndexed { ply, san ->
            val before = fenFor(uciMoves)
            val beforeInfo = analyseFen(before, depth)
            val bestMove = beforeInfo.pv.firstOrNull().orEmpty()
            val uciMove = resolveSanToUci(before, san, uciMoves, depth)
            uciMoves.add(uciMove)
            val after = fenFor(uciMoves)
            val afterInfo = analyseFen(after, depth)
            positions += ReplayPosition(ply + 1, san, uciMove, before, after, beforeInfo, afterInfo)
        }
        return positions
    }

    fun fenFor(uciMoves: List<String>): String {
        send("position startpos${if (uciMoves.isEmpty()) "" else " moves ${uciMoves.joinToString(" ")}"}")
        send("d")
        while (true) {
            val line = output.readLine() ?: return "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
            if (line.startsWith("Fen:")) return line.removePrefix("Fen:").trim()
        }
    }

    private fun resolveSanToUci(fen: String, san: String, uciMoves: List<String>, depth: Int): String {
        val info = analyseFen(fen, depth)
        val candidate = info.pv.firstOrNull()
        if (!candidate.isNullOrBlank()) return candidate
        throw IllegalArgumentException("Stockfish could not resolve move $san at $fen")
    }

    private fun analyseFen(fen: String, depth: Int): UciInfo {
        send("position fen $fen")
        send("go depth $depth")
        var latest = UciInfo()
        while (true) {
            val line = output.readLine() ?: return latest
            if (line.startsWith("bestmove")) return latest
            if (line.startsWith("info")) latest = UciEngine.parseInfoStatic(line) ?: latest
        }
    }

    private fun send(command: String) {
        input.write("$command\n")
        input.flush()
    }

    fun close() {
        send("quit")
        process.destroy()
    }
}
