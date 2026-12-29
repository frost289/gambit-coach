package com.gambitcoach.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var status by remember { mutableStateOf("Ready for a new review") }
            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    status = "PGN imported from ${result.data?.data?.lastPathSegment ?: "file"}"
                }
            }
            MaterialTheme {
                Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.spacedBy(16.dp)) {
                    Text("Gambit Coach", style = MaterialTheme.typography.headlineMedium)
                    Text(status)
                    Button(onClick = {
                        launcher.launch(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("text/plain", "application/x-chess-pgn"))
                        })
                    }) { Text("Import PGN") }
                    OutlinedButton(onClick = { status = "Stockfish SF19 setup is required on Android" }) {
                        Text("Analyze with Stockfish")
                    }
                }
            }
        }
    }
}
