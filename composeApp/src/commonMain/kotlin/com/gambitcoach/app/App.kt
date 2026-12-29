package com.gambitcoach.app

import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.Button
import androidx.compose.material.Column
import androidx.compose.runtime.*
import com.gambitcoach.chess.PgnParser

@Composable
fun App() {
    MaterialTheme {
        var status by remember { mutableStateOf("Ready to coach") }
        Column {
            Text(status)
            Button(onClick = { 
                status = "Parsing PGN... (Levy voice: 'What were you thinking with that move?!')" 
            }) {
                Text("Analyze PGN")
            }
        }
    }
}
