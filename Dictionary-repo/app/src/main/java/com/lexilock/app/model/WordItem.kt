package com.lexilock.app.model

data class WordItem(
    val id: Int,
    val level: String,
    val word: String,
    val tr: String,
    val exampleEn: String,
    val exampleTr: String,
    val ipa: String = "",
    val readTr: String = "",
    val readEn: String = "",
    val stress: Int = 1,
    val seenCount: Int = 0
)
