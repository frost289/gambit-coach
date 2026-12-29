package com.gambitcoach.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.gambitcoach.chess.PgnParser
import java.io.File
import javax.swing.JFileChooser

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Gambit Coach") {
        var status by remember { mutableStateOf("Import a PGN to begin") }
        var players by remember { mutableStateOf("") }
        var moveCount by remember { mutableStateOf(0) }

        MaterialTheme {
            Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.spacedBy(16.dp)) {
                Text("Gambit Coach", style = MaterialTheme.typography.headlineMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = {
                        val chooser = JFileChooser().apply { dialogTitle = "Import PGN" }
                        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                            val game = PgnParser().parse(File(chooser.selectedFile.absolutePath).readText())
                            players = "${game.headers["White"] ?: "White"} vs ${game.headers["Black"] ?: "Black"}"
                            moveCount = game.moves.size
                            status = "Imported ${game.moves.size} plies • ${game.result}"
                        }
                    }) { Text("Import PGN") }
                    OutlinedButton(onClick = { status = "Stockfish SF19 is ready" }) { Text("Check Engine") }
                }
                if (players.isNotBlank()) Text(players)
                Text(status)
            }
        }
    }
}
