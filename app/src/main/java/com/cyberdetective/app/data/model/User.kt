package com.cyberdetective.app.data.model

import com.google.firebase.firestore.PropertyName

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val xp: Int = 0,
    val level: Int = 1,
    val coins: Int = 0,
    val rank: String = "Rookie Detective",
    val completedCases: List<String> = emptyList(),
    val badges: List<String> = emptyList(),
    val totalCorrect: Int = 0,
    val totalQuestions: Int = 0,
    val weakTopics: List<String> = emptyList(),
    // @PropertyName forces Firestore to use exactly "isTeacher" as the field name.
    // All three annotation sites (field, getter, setter) are required so Firestore's
    // Java reflection picks up the name correctly for both serialization and deserialization.
    @get:PropertyName("isTeacher")
    @set:PropertyName("isTeacher")
    @field:PropertyName("isTeacher")
    var isTeacher: Boolean = false,
    val selectedTeacherId: String = "",
    val avatarIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun getRankForLevel(level: Int): String {
            return when {
                level < 3 -> "Rookie Detective"
                level < 5 -> "Junior Investigator"
                level < 8 -> "Senior Agent"
                level < 12 -> "Cyber Specialist"
                level < 16 -> "Elite Analyst"
                level < 20 -> "Master Detective"
                else -> "Legendary Cyber Hero"
            }
        }

        fun getXpForLevel(level: Int): Int {
            // XP required to reach this level (cumulative from 0)
            // Level 1 → 0 (starting level, no XP needed)
            // Level 2 → 100, Level 3 → 250, Level 4 → 450 …
            return if (level <= 1) 0 else (level - 1) * 100 + ((level - 2) * (level - 1)) / 2 * 10
        }
    }
}
