package com.example.readinglist

import kotlinx.serialization.Serializable

@Serializable
data class ReadingItem(
    val id: Int,
    val title: String,
    val author: String,
    val status: ReadingStatus,
    val category: String,
    val notes: String,
)
