package com.example.readinglist

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

class JsonReadingRepository(private val file: Path) {
    private val items = mutableMapOf<Int, ReadingItem>()
    private val byCategory = mutableMapOf<String, MutableSet<Int>>()
    private var nextId = 1

    init {
        restore()
    }

    fun all(): List<ReadingItem> = items.values.sortedBy { it.id }

    fun byId(id: Int): ReadingItem? = items[id]

    fun categoryIds(category: String): Set<Int> =
        byCategory[category.trim().lowercase()] ?: emptySet()

    fun add(item: ReadingItem): ReadingItem {
        val stored = item.copy(id = nextId++)
        items[stored.id] = stored
        index(stored)
        persist()
        return stored
    }

    fun replace(item: ReadingItem) {
        items[item.id]?.let { deindex(it) }
        items[item.id] = item
        index(item)
        persist()
    }

    fun remove(id: Int): Boolean {
        val removed = items.remove(id)
        if (removed != null) {
            deindex(removed)
            persist()
            return true
        }
        return false
    }

    private fun restore() {
        if (!Files.exists(file)) return
        runCatching {
            val raw = Files.readString(file).trim()
            if (raw.isEmpty()) return
            val parsed = parse(raw)
            items.putAll(parsed)
            parsed.values.forEach { index(it) }
            nextId = (items.keys.maxOrNull() ?: 0) + 1
        }.getOrElse {
            throw RepositoryException("Could not read the saved list", it)
        }
    }

    private fun persist() {
        try {
            Files.createDirectories(file.parent)
            Files.writeString(file, serialize(items.values.toList()))
        } catch (e: IOException) {
            throw RepositoryException("Could not save the reading list", e)
        }
    }

    private fun index(item: ReadingItem) {
        val key = item.category.trim().lowercase()
        byCategory.getOrPut(key) { mutableSetOf() }.add(item.id)
    }

    private fun deindex(item: ReadingItem) {
        val key = item.category.trim().lowercase()
        byCategory[key]?.remove(item.id)
    }

    private fun serialize(list: List<ReadingItem>): String {
        val lines = list.map { item ->
            """{"id":${item.id},"title":${json(item.title)},"author":${json(item.author)},"status":"${item.status.label}","category":${json(item.category)},"notes":${json(item.notes)}}"""
        }
        return "[${lines.joinToString(",")}]"
    }

    private fun parse(raw: String): Map<Int, ReadingItem> {
        val cleaned = raw.removePrefix("[").removeSuffix("]")
        if (cleaned.isBlank()) return emptyMap()
        val objects = splitObjects(cleaned)
        return objects.map { part ->
            val map = readFields(part)
            val status = ReadingStatus.fromLabel(map.getValue("status"))
                ?: error("Unknown status ${map["status"]}")
            ReadingItem(
                id = map.getValue("id").toInt(),
                title = map.getValue("title"),
                author = map.getValue("author"),
                status = status,
                category = map.getValue("category"),
                notes = map.getValue("notes"),
            )
        }.associateBy { it.id }
    }

    private fun splitObjects(cleaned: String): List<String> {
        val result = mutableListOf<String>()
        var depth = 0
        var start = 0
        cleaned.forEachIndexed { index, ch ->
            when (ch) {
                '{' -> {
                    if (depth == 0) start = index
                    depth++
                }
                '}' -> {
                    depth--
                    if (depth == 0) result.add(cleaned.substring(start, index + 1))
                }
            }
        }
        return result
    }

    private fun readFields(text: String): Map<String, String> {
        val fields = mutableMapOf<String, String>()
        val pairs = text.trim().removeSurrounding("{", "}").split(",")
        for (pair in pairs) {
            val keyValue = pair.split(":", limit = 2)
            if (keyValue.size != 2) continue
            val key = keyValue[0].trim().removeSurrounding("\"")
            val value = keyValue[1].trim().removeSurrounding("\"")
            fields[key] = value
        }
        return fields
    }

    private fun json(value: String): String {
        val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
        return "\"$escaped\""
    }
}

class RepositoryException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
