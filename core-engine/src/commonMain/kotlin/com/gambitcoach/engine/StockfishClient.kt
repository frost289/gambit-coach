package com.gambitcoach.engine

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class StockfishClient(private val binaryPath: String) {
    fun analyze(fen: String): Flow<String> = flow {
        // Here we would interact with the Stockfish process
        // For Android, this involves JNI or a native helper
        // For Desktop, it involves ProcessBuilder
        emit("Evaluation: +0.5")
    }
}
