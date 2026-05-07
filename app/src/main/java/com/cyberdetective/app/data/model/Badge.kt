package com.cyberdetective.app.data.model

data class Badge(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconRes: String = "",
    val requirement: String = "",
    val isUnlocked: Boolean = false
) {
    companion object {
        val ALL_BADGES = listOf(
            Badge("first_case", "First Case", "Complete your first case", "🔍", "Complete 1 case"),
            Badge("phishing_pro", "Phishing Pro", "Master phishing detection", "🎣", "Complete all phishing cases"),
            Badge("quick_thinker", "Quick Thinker", "Answer 10 questions correctly in a row", "⚡", "10 correct streak"),
            Badge("level_5", "Rising Star", "Reach level 5", "⭐", "Reach level 5"),
            Badge("level_10", "Cyber Expert", "Reach level 10", "🌟", "Reach level 10"),
            Badge("perfect_score", "Perfect Score", "Get 100% on a case", "💯", "100% on any case"),
            Badge("social_eng", "Social Shield", "Complete social engineering cases", "🛡️", "Complete social engineering cases"),
            Badge("data_guard", "Data Guardian", "Complete data privacy cases", "🔐", "Complete privacy cases"),
            Badge("five_cases", "Veteran", "Complete 5 cases", "🏅", "Complete 5 cases"),
            Badge("ten_cases", "Legend", "Complete 10 cases", "🏆", "Complete 10 cases")
        )
    }
}
