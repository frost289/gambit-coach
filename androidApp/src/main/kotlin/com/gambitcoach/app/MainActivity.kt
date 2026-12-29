package com.gambitcoach.app

import android.app.Activity
import android.content.Intent
import android.speech.tts.TextToSpeech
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

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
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
                    OutlinedButton(onClick = {
                        val engine = StockfishAssetLauncher.prepare(this)
                        status = if (engine.exists()) "Stockfish SF19 ready at ${engine.absolutePath}" else "No Stockfish native binary for this CPU"
                        tts?.speak("Import a game and I will review it with Stockfish.", TextToSpeech.QUEUE_FLUSH, null, "coach")
                    }) {
                        Text("Analyze with Stockfish")
                    }
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts?.language = java.util.Locale.UK
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
