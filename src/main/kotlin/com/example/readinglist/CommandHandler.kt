package com.example.readinglist

class CommandHandler(private val service: ReadingService) {
    fun run(args: List<String>): String {
        if (args.isEmpty()) return help()
        return when (args.first()) {
            "add" -> add(args.drop(1))
            "list" -> list(args.drop(1))
            "mark" -> mark(args.drop(1))
            "search" -> search(args.drop(1))
            "remove" -> remove(args.drop(1))
            "help" -> help()
            else -> "Unknown command: ${args.first()}. Use `help` to see available commands."
        }
    }

    private fun add(args: List<String>): String {
        val values = parseOptions(args, listOf("--title", "--author", "--category", "--notes"))
        val title = values["--title"] ?: return "Missing --title"
        val author = values["--author"] ?: return "Missing --author"
        val category = values["--category"].orEmpty()
        val notes = values["--notes"].orEmpty()
        val item = service.add(title, author, category, notes)
        return "Added #${item.id}: ${item.title} by ${item.author}"
    }

    private fun list(args: List<String>): String {
        val values = parseOptions(args, listOf("--status", "--category"))
        val items = service.list(values["--status"], values["--category"])
        return formatItems(items)
    }

    private fun mark(args: List<String>): String {
        val values = parseOptions(args, listOf("--id", "--status"))
        val idText = values["--id"] ?: return "Missing --id"
        val status = values["--status"] ?: return "Missing --status"
        val id = idText.toIntOrNull() ?: return "--id must be a number"
        val item = service.mark(id, status)
        return "Updated #${item.id} to ${item.status.label}"
    }

    private fun search(args: List<String>): String {
        val values = parseOptions(args, listOf("--keyword"))
        val keyword = values["--keyword"] ?: return "Missing --keyword"
        return formatItems(service.search(keyword))
    }

    private fun remove(args: List<String>): String {
        val values = parseOptions(args, listOf("--id"))
        val idText = values["--id"] ?: return "Missing --id"
        val id = idText.toIntOrNull() ?: return "--id must be a number"
        return if (service.remove(id)) "Removed #$id" else "Item $id was not found"
    }

    private fun parseOptions(args: List<String>, expected: List<String>): Map<String, String> {
        val result = mutableMapOf<String, String>()
        var index = 0
        while (index < args.size) {
            val option = args[index]
            require(option in expected) { "Unknown option: $option" }
            require(option !in result) { "Duplicate option: $option" }
            val value = args.getOrNull(index + 1)
            require(value != null && !value.startsWith("--")) { "Missing value for $option" }
            result[option] = value
            index += 2
        }
        return result
    }

    private fun formatItems(items: List<ReadingItem>): String {
        if (items.isEmpty()) return "No matching items"
        return items.joinToString(System.lineSeparator()) { item ->
            "#${item.id} [${item.status.label}] ${item.title} by ${item.author} / ${item.category}"
        }
    }

    private fun help() = """
        Available commands:
        add --title "..." --author "..." [--category "..."] [--notes "..."]
        list [--status to-read|reading|read] [--category "..."]
        mark --id <number> --status to-read|reading|read
        search --keyword "..."
        remove --id <number>
    """.trimIndent()
}
