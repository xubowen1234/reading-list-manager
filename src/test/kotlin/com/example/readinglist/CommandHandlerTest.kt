package com.example.readinglist

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class CommandHandlerTest {
    @TempDir
    lateinit var tempDir: Path

    private fun handler() = CommandHandler(ReadingService(JsonReadingRepository(tempDir.resolve("list.json"))))

    @Test
    fun `help lists commands`() {
        assertTrue(handler().run(listOf("help")).contains("add"))
    }

    @Test
    fun `add reports missing title`() {
        assertTrue(handler().run(listOf("add", "--author", "Someone")).contains("Missing --title"))
    }

    @Test
    fun `unknown command returns guidance`() {
        assertTrue(handler().run(listOf("publish")).contains("Unknown command"))
    }

    @Test
    fun `invalid numeric id is rejected`() {
        assertTrue(handler().run(listOf("mark", "--id", "abc", "--status", "read")).contains("number"))
    }
}
