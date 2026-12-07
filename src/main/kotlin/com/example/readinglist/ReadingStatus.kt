package com.example.readinglist

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ReadingStatus(val label: String) {
    @SerialName("to-read")
    TO_READ("to-read"),

    @SerialName("reading")
    READING("reading"),

    @SerialName("read")
    READ("read");

    companion object {
        fun fromLabel(value: String): ReadingStatus? =
            entries.firstOrNull { it.label.equals(value.trim(), ignoreCase = true) }
    }
}
