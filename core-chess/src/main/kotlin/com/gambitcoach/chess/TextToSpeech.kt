package com.gambitcoach.chess

fun interface CoachSpeech {
    fun speak(message: String)
}

object SpeechService {
    fun commentary(move: ReviewMove, tone: CoachTone, speech: CoachSpeech) {
        speech.speak(CoachCommentary.reviewMove(move, tone))
    }
}
