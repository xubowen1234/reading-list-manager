package com.example.readinglist

import java.nio.file.Path

fun main(args: Array<String>) {
    val argumentList: List<String> = args.toList()
    val dataFile = Path.of("data", "reading-list.json")
    val repository = JsonReadingRepository(dataFile)
    val service = ReadingService(repository)
    val handler = CommandHandler(service)
    try {
        println(handler.run(argumentList))
    } catch (e: IllegalArgumentException) {
        println("Input error: ${e.message}")
    } catch (e: NoSuchElementException) {
        println(e.message)
    } catch (e: RepositoryException) {
        println("Storage error: ${e.message}")
    }
}
