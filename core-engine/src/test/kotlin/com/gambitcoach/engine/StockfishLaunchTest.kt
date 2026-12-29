package com.gambitcoach.engine

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class StockfishLaunchTest {
    @Test
    fun launchesStockfishAndReturnsReadyOk() {
        val stockfish = File("../.engines/stockfish/stockfish-linux-x86-64-universal")
        if (!stockfish.exists()) return
        val process = ProcessBuilder(stockfish.absolutePath).start()
        val engine = UciEngine(process)
        val ready = engine.initialise()
        engine.close()
        assertTrue(ready != null)
    }
}
