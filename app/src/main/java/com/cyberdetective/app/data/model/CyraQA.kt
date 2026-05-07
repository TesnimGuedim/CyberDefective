package com.cyberdetective.app.data.model

data class CyraQA(
    val id: String = "",
    val question: String = "",
    val answer: String = "",
    val keywords: List<String> = emptyList(),
    val category: String = "General",
    val addedBy: String = "system"
)
