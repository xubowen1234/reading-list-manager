package com.example.readinglist

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

class JsonReadingRepository(private val file: Path) {
    private val json = Json { prettyPrint = true }
    private val items = mutableMapOf<Int, ReadingItem>()
    private val byCategory = mutableMapOf<String, MutableSet<Int>>()
    private var nextId = 1

    init {
        restore()
    }

    fun all(): List<ReadingItem> = items.values.sortedBy { it.id }

    fun byId(id: Int): ReadingItem? = items[id]

    fun byCategory(category: String): List<ReadingItem> {
        val ids = byCategory[category.trim().lowercase()].orEmpty()
        return ids.mapNotNull(items::get).sortedBy { it.id }
    }

    fun add(item: ReadingItem): ReadingItem {
        val stored = item.copy(id = nextId)
        persist(items.values + stored)
        items[stored.id] = stored
        index(stored)
        nextId++
        return stored
    }

    fun replace(item: ReadingItem) {
        val previous = items[item.id] ?: throw NoSuchElementException("Item ${item.id} was not found")
        persist(items.values.filterNot { it.id == item.id } + item)
        deindex(previous)
        items[item.id] = item
        index(item)
    }

    fun remove(id: Int): Boolean {
        val removed = items[id] ?: return false
        persist(items.values.filterNot { it.id == id })
        items.remove(id)
        deindex(removed)
        return true
    }

    private fun restore() {
        if (!Files.exists(file)) return
        runCatching {
            val raw = Files.readString(file)
            if (raw.isBlank()) return
            val restored = json.decodeFromString<List<ReadingItem>>(raw)
            require(restored.all { it.id > 0 }) { "Saved ids must be positive" }
            require(restored.map { it.id }.distinct().size == restored.size) { "Saved ids must be unique" }
            items.putAll(restored.associateBy { it.id })
            restored.forEach { index(it) }
            nextId = (items.keys.maxOrNull() ?: 0) + 1
        }.getOrElse {
            throw RepositoryException("Could not read the saved list", it)
        }
    }

    private fun persist(snapshot: List<ReadingItem>) {
        val temporaryFile = file.resolveSibling("${file.fileName}.tmp")
        try {
            Files.createDirectories(file.parent)
            val contents = json.encodeToString(snapshot.sortedBy { it.id })
            Files.writeString(temporaryFile, contents)
            Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING)
        } catch (e: IOException) {
            throw RepositoryException("Could not save the reading list", e)
        }
    }

    private fun index(item: ReadingItem) {
        val key = item.category.trim().lowercase()
        if (key.isNotEmpty()) {
            byCategory.getOrPut(key) { mutableSetOf() }.add(item.id)
        }
    }

    private fun deindex(item: ReadingItem) {
        val key = item.category.trim().lowercase()
        val ids = byCategory[key] ?: return
        ids.remove(item.id)
        if (ids.isEmpty()) byCategory.remove(key)
    }
}

class RepositoryException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
