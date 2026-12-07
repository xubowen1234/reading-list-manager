package com.example.readinglist

class ReadingService(private val repository: JsonReadingRepository) {
    fun add(title: String, author: String, category: String, notes: String): ReadingItem {
        val cleanTitle = title.trim()
        val cleanAuthor = author.trim()
        require(cleanTitle.isNotBlank()) { "Title must not be empty" }
        require(cleanAuthor.isNotBlank()) { "Author must not be empty" }
        repository.all().firstOrNull {
            it.title.equals(cleanTitle, ignoreCase = true) && it.author.equals(cleanAuthor, ignoreCase = true)
        }?.let {
            throw IllegalArgumentException("This title and author are already in the list")
        }
        return repository.add(
            ReadingItem(0, cleanTitle, cleanAuthor, ReadingStatus.TO_READ, category.trim(), notes.trim())
        )
    }

    fun list(statusLabel: String?, category: String?): List<ReadingItem> {
        require(statusLabel == null || ReadingStatus.fromLabel(statusLabel) != null) {
            "Status must be to-read, reading or read"
        }
        val base = if (category == null) repository.all() else repository.byCategory(category)
        return base.filter { item ->
            statusLabel == null || item.status.label.equals(statusLabel, ignoreCase = true)
        }
    }

    fun mark(id: Int, statusLabel: String): ReadingItem {
        val status = ReadingStatus.fromLabel(statusLabel)
            ?: throw IllegalArgumentException("Status must be to-read, reading or read")
        val item = repository.byId(id) ?: throw NoSuchElementException("Item $id was not found")
        val updated = item.copy(status = status)
        repository.replace(updated)
        return updated
    }

    fun search(keyword: String): List<ReadingItem> {
        val needle = keyword.trim().lowercase()
        require(needle.isNotBlank()) { "Search keyword must not be empty" }
        return repository.all().filter { item ->
            item.title.lowercase().contains(needle) ||
                item.author.lowercase().contains(needle) ||
                item.category.lowercase().contains(needle) ||
                item.notes.lowercase().contains(needle)
        }
    }

    fun remove(id: Int): Boolean = repository.remove(id)
}
