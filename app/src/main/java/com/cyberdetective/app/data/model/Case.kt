package com.cyberdetective.app.data.model

data class Case(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val story: String = "",
    val difficulty: String = "Easy",
    val category: String = "Phishing",
    val xpReward: Int = 50,
    val coinReward: Int = 10,
    val clues: List<Clue> = emptyList(),
    val questions: List<Question> = emptyList(),
    val badge: String = "",
    val orderIndex: Int = 0,
    val createdBy: String = "system",
    val isActive: Boolean = true
)

data class Clue(
    val id: String = "",
    val type: String = "text",  // text, email, chat, screenshot
    val title: String = "",
    val content: String = "",
    val sender: String = "",
    val timestamp: String = "",
    val isSuspicious: Boolean = false,
    val hint: String = ""
)

data class Question(
    val id: String = "",
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: Int = 0,
    val explanation: String = "",
    val topic: String = "",
    val xpValue: Int = 10
)

data class CaseResult(
    val caseId: String = "",
    val userId: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val xpEarned: Int = 0,
    val coinsEarned: Int = 0,
    val passed: Boolean = false,
    val answers: List<Int> = emptyList(),
    val completedAt: Long = System.currentTimeMillis()
)
