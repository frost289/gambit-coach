package com.gambitcoach.app

import android.content.Context
import java.io.File

object StockfishAssetLauncher {
    fun prepare(context: Context): File {
        val abi = android.os.Build.SUPPORTED_ABIS.firstOrNull().orEmpty()
        val assetName = if (abi.contains("arm64") || abi.contains("aarch64")) "engines/stockfish-arm64" else null
        val output = File(context.filesDir, "stockfish")
        if (assetName != null) {
            if (!output.exists() || output.length() == 0L) {
                context.assets.open(assetName).use { input ->
                    output.outputStream().use { input.copyTo(it) }
                }
            }
            output.setExecutable(true, false)
        }
        return output
    }
}
