package com.gambitcoach.desktop

import com.gambitcoach.chess.CoachSpeech

object DesktopSpeech : CoachSpeech {
    override fun speak(message: String) {
        val command = when (System.getProperty("os.name").lowercase()) {
            in listOf("linux") -> listOf("spd-say", message)
            else -> null
        }
        command?.let {
            runCatching { ProcessBuilder(it).redirectError(ProcessBuilder.Redirect.DISCARD).start() }
        }
    }
}
