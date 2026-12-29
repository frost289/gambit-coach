package com.gambitcoach.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.gambitcoach.chess.PgnParser
import com.gambitcoach.db.CoachMemory
import com.gambitcoach.chess.*
import java.io.File
import javax.swing.JFileChooser

private val Ink = Color(0xFF17202A)
private val BoardLight = Color(0xFFF0D9B5)
private val BoardDark = Color(0xFFB58863)
private val Green = Color(0xFF86A789)

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Gambit Coach", resizable = true) {
        var status by remember { mutableStateOf("Ready for a new review") }
        var players by remember { mutableStateOf("") }
        var moves by remember { mutableStateOf(listOf<String>()) }
        var selectedPly by remember { mutableStateOf(0) }
        var puzzleStatus by remember { mutableStateOf("No puzzle selected") }
        val memory = remember { CoachMemory(File(System.getProperty("user.home"), ".gambit-coach/memory.txt")).apply { load() } }

        MaterialTheme(colorScheme = darkColorScheme(primary = Green, background = Ink)) {
            Row(Modifier.fillMaxSize().background(Ink).padding(16.dp), Arrangement.spacedBy(16.dp)) {
                Column(Modifier.width(560.dp), Arrangement.spacedBy(12.dp)) {
                    Text("Gambit Coach", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Row(Modifier.height(500.dp), Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.width(16.dp).fillMaxHeight().background(Color.White).border(1.dp, Color.Gray))
                        ChessBoard(selectedPly)
                        Column(Modifier.width(150.dp).fillMaxHeight().verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                            Text("Move list", color = Color.White, fontWeight = FontWeight.Bold)
                            moves.forEachIndexed { index, san ->
                                FilterChip(
                                    selected = selectedPly == index,
                                    onClick = { selectedPly = index },
                                    label = { Text("${index / 2 + 1}${if (index % 2 == 0) "." else "..."} $san") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    EvaluationGraph(selectedPly, moves.size)
                }
                Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val chooser = JFileChooser().apply { dialogTitle = "Import PGN" }
                            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                                val game = PgnParser().parse(File(chooser.selectedFile.absolutePath).readText())
                                players = "${game.headers["White"] ?: "White"} vs ${game.headers["Black"] ?: "Black"}"
                                moves = game.moves.map { it.san }
                                selectedPly = moves.lastIndex.coerceAtLeast(0)
                                status = "${game.result} • ${moves.size} plies ready to review"
                            }
                        }) { Text("Import PGN") }
                        OutlinedButton(onClick = {
                            val chooser = JFileChooser().apply { dialogTitle = "Export coach backup" }
                            if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                                File(chooser.selectedFile.absolutePath).writeText(memory.exportJson())
                                status = "Coach memory exported"
                            }
                        }) { Text("Export") }
                    }
                    Text(players.ifBlank { "No game loaded" }, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                            Text("Coach", style = MaterialTheme.typography.titleLarge)
                            Text(if (moves.isEmpty()) "Import a game. I’ll find the moments that need attention." else "At ply ${selectedPly + 1}: ${moves.getOrNull(selectedPly) ?: "—"}. Use the Stockfish best line before retrying this position.")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val dummy = ReviewMove(selectedPly + 1, moves.getOrNull(selectedPly).orEmpty(), "", "", -300, 120, "Nxe5", MoveClassification.BLUNDER, "")
                            puzzleStatus = PuzzleGenerator.generate(listOf(dummy)).firstOrNull()?.let { "Puzzle: find ${it.solutionUci} • hint ${it.ratingHint}" } ?: "No puzzle selected"
                        }) { Text("Create puzzle") }
                        OutlinedButton(onClick = {
                            DesktopSpeech.speak("At ply ${selectedPly + 1}, the move was ${moves.getOrNull(selectedPly).orEmpty()}.")
                        }) { Text("Read aloud") }
                    }
                    Text(puzzleStatus, color = Color(0xFFB8C2CC))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), Arrangement.spacedBy(6.dp)) {
                            Text("Recurring themes", fontWeight = FontWeight.Bold)
                            val themes = memory.recurringThemes()
                            if (themes.isEmpty()) Text("No mistakes recorded yet") else themes.forEach { (theme, count) -> Text("$theme — $count") }
                        }
                    }
                    Text(status, color = Color(0xFFB8C2CC))
                }
            }
        }
    }
}

@Composable
private fun ChessBoard(selectedPly: Int) {
    Column(Modifier.size(500.dp).border(2.dp, Color(0xFF1C1C1C))) {
        for (rank in 7 downTo 0) {
            Row(Modifier.weight(1f)) {
                for (file in 0..7) {
                    val light = (rank + file) % 2 == 0
                    Box(Modifier.weight(1f).fillMaxHeight().background(if (light) BoardLight else BoardDark), contentAlignment = Alignment.Center) {
                        if (rank == 7 && file == 0) Text("♜", style = MaterialTheme.typography.headlineLarge)
                        if (rank == 0 && file == 0) Text("♖", style = MaterialTheme.typography.headlineLarge)
                        if (selectedPly >= 0 && rank == 3 && file == 3) Text("•", color = Green)
                    }
                }
            }
        }
    }
}

@Composable
private fun EvaluationGraph(selectedPly: Int, moveCount: Int) {
    Row(Modifier.fillMaxWidth().height(54.dp).background(Color(0xFF202A35)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Evaluation", color = Color.White, modifier = Modifier.width(90.dp))
        Box(Modifier.weight(1f).height(8.dp).background(Color(0xFF576573))) {
            if (moveCount > 0) Box(Modifier.width((240 * (selectedPly + 1).toFloat() / moveCount.coerceAtLeast(1)).dp).height(8.dp).background(Green))
        }
    }
}
