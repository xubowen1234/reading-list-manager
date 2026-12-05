package com.example.readinglist

enum class ReadingStatus(val label: String) {
    TO_READ("to-read"),
    READING("reading"),
    READ("read");

    companion object {
        fun fromLabel(value: String): ReadingStatus? =
            entries.firstOrNull { it.label.equals(value.trim(), ignoreCase = true) }
    }
}
