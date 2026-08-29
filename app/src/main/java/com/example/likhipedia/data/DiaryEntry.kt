package com.example.likhipedia.data

data class DiaryEntry(
    val id: Long = System.currentTimeMillis(),
    val date: String,
    val title: String,
    val content: String,
    val isFavorite: Boolean = false,
    val isNight: Boolean = false
)