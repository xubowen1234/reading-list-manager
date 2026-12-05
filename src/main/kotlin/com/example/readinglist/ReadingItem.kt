package com.example.readinglist

data class ReadingItem(
    val id: Int,
    val title: String,
    val author: String,
    var status: ReadingStatus,
    val category: String,
    var notes: String,
)
