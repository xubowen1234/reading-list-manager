package com.example.readinglist

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class ReadingServiceTest {
    @TempDir
    lateinit var tempDir: Path

    private fun service() = ReadingService(JsonReadingRepository(tempDir.resolve("list.json")))

    @Test
    fun `add stores item with to-read status`() {
        val service = service()
        val item = service.add("Deep Work", "Cal Newport", "productivity", "focused notes")
        assertEquals(1, item.id)
        assertEquals(ReadingStatus.TO_READ, item.status)
    }

    @Test
    fun `duplicate title and author are rejected`() {
        val service = service()
        service.add("Build Skill", "Author One", "tech", "")
        assertThrows(IllegalArgumentException::class.java) {
            service.add("build skill", "author one", "other", "")
        }
    }

    @Test
    fun `mark changes valid status`() {
        val service = service()
        val item = service.add("Book A", "Author A", "work", "")
        val updated = service.mark(item.id, "reading")
        assertEquals(ReadingStatus.READING, updated.status)
    }

    @Test
    fun `invalid status is rejected`() {
        val service = service()
        val item = service.add("Book B", "Author B", "work", "")
        assertThrows(IllegalArgumentException::class.java) {
            service.mark(item.id, "finished")
        }
    }

    @Test
    fun `search matches title author category and notes`() {
        val service = service()
        service.add("Book C", "Author C", "history", "ancient Rome")
        assertEquals(1, service.search("rome").size)
        assertEquals(1, service.search("history").size)
    }


    @Test
    fun `list filters by category through the index`() {
        val service = service()
        service.add("Book D", "Author D", "history", "")
        service.add("Book E", "Author E", "tech", "")
        val history = service.list(null, "history")
        assertEquals(1, history.size)
        assertEquals("Book D", history.first().title)
    }

    @Test
    fun `removed item leaves its category index`() {
        val service = service()
        val item = service.add("Book F", "Author F", "tech", "")
        service.remove(item.id)
        assertTrue(service.list(null, "tech").isEmpty())
    }

    @Test
    fun `remove returns false for missing id`() {
        assertFalse(service().remove(99))
    }

    @Test
    fun `repository restores saved items`() {
        val file = tempDir.resolve("list.json")
        val first = ReadingService(JsonReadingRepository(file))
        first.add("Saved Book", "Saved Author", "memoir", "")
        val restored = ReadingService(JsonReadingRepository(file))
        assertTrue(restored.list(null, null).any { it.title == "Saved Book" })
    }

    @Test
    fun `blank title and author are rejected`() {
        val service = service()
        assertThrows(IllegalArgumentException::class.java) {
            service.add("  ", "Author", "", "")
        }
        assertThrows(IllegalArgumentException::class.java) {
            service.add("Title", "\t", "", "")
        }
    }

    @Test
    fun `blank search keyword is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            service().search("  ")
        }
    }

    @Test
    fun `invalid list status is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            service().list("finished", null)
        }
    }

    @Test
    fun `special characters survive save and restore`() {
        val file = tempDir.resolve("list.json")
        val first = ReadingService(JsonReadingRepository(file))
        val original = first.add(
            "A,B: {C}",
            "D \"E\" \\ F",
            "history,science",
            "first line\nsecond, line",
        )

        val restored = ReadingService(JsonReadingRepository(file)).list(null, null).single()

        assertEquals(original, restored)
    }

    @Test
    fun `malformed saved json raises repository error`() {
        val file = tempDir.resolve("list.json")
        Files.writeString(file, "not valid json")
        assertThrows(RepositoryException::class.java) {
            JsonReadingRepository(file)
        }
    }

    @Test
    fun `next id remains unique after restore`() {
        val file = tempDir.resolve("list.json")
        val first = ReadingService(JsonReadingRepository(file))
        first.add("First", "Author", "", "")
        val restored = ReadingService(JsonReadingRepository(file))

        val added = restored.add("Second", "Author", "", "")

        assertEquals(2, added.id)
    }
}
