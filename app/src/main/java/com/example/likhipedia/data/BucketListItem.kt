package com.example.likhipedia.data

data class BucketListItem(
    val id: Long = System.currentTimeMillis(),

    val title: String,

    val description: String = "",

    val isCompleted: Boolean = false,

    val completedDate: String? = null,

    val completedTime: String? = null,

    val completionNote: String = "",

    val isFavorite: Boolean = false
)