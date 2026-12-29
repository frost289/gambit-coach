package com.gambitcoach.engine

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter

data class UciInfo(
    val depth: Int = 0,
    val scoreCentipawns: Int = 0,
    val mateInMoves: Int? = null,
    val pv: List<String> = emptyList()
)

class UciEngine(private val process: Process) {
    private val input = BufferedWriter(OutputStreamWriter(process.outputStream))
    private val output = BufferedReader(InputStreamReader(process.inputStream))

    fun send(command: String) {
        input.write("$command\n")
        input.flush()
    }

    fun initialise(): UciInfo? {
        send("uci")
        send("isready")
        while (true) {
            val line = output.readLine() ?: return null
            if (line == "readyok") return UciInfo()
        }
    }

    fun analyse(fen: String, moves: List<String> = emptyList(), depth: Int = 18): UciInfo {
        send("position fen $fen${if (moves.isEmpty()) "" else " moves ${moves.joinToString(" ")}"}")
        send("go depth $depth")
        var latest = UciInfo()
        while (true) {
            val line = output.readLine() ?: break
            if (line.startsWith("bestmove")) break
            if (line.startsWith("info")) latest = parseInfo(line) ?: latest
        }
        return latest
    }

    fun stop() = send("stop")

    fun close() {
        send("quit")
        process.destroy()
    }

    companion object {
        fun parseInfoStatic(line: String): UciInfo? {
            val parts = line.split(Regex("\\s+"))
            val depth = parts.indexOf("depth").takeIf { it >= 0 }?.let { parts.getOrNull(it + 1)?.toIntOrNull() } ?: 0
            val scoreIndex = parts.indexOf("cp")
            val mateIndex = parts.indexOf("mate")
            val score = if (scoreIndex >= 0) parts.getOrNull(scoreIndex + 1)?.toIntOrNull() ?: 0 else 0
            val mate = if (mateIndex >= 0) parts.getOrNull(mateIndex + 1)?.toIntOrNull() else null
            val pvIndex = parts.indexOf("pv")
            val pv = if (pvIndex >= 0) parts.drop(pvIndex + 1) else emptyList()
            return UciInfo(depth, score, mate, pv)
        }
    }

    private fun parseInfo(line: String): UciInfo? {
        val parts = line.split(Regex("\\s+"))
        val depth = parts.indexOf("depth").takeIf { it >= 0 }?.let { parts.getOrNull(it + 1)?.toIntOrNull() } ?: 0
        val scoreIndex = parts.indexOf("cp")
        val mateIndex = parts.indexOf("mate")
        val score = if (scoreIndex >= 0) parts.getOrNull(scoreIndex + 1)?.toIntOrNull() ?: 0 else 0
        val mate = if (mateIndex >= 0) parts.getOrNull(mateIndex + 1)?.toIntOrNull() else null
        val pvIndex = parts.indexOf("pv")
        val pv = if (pvIndex >= 0) parts.drop(pvIndex + 1) else emptyList()
        return UciInfo(depth, score, mate, pv)
    }
}
