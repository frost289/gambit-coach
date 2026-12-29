package com.gambitcoach.db

// SQLDelight or Room setup would go here
class CoachDatabase {
    fun saveMistake(move: String, comment: String) {
        println("Saved mistake: $move - $comment")
    }
}
