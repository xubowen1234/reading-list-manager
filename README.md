# Reading-list manager

A small Kotlin command-line tool for keeping track of books, papers and other reading items. The project is the individual Assignment 1 submission for Software Development Tools.

## Submission details

- Repository: https://github.com/xubowen1234/reading-list-manager
- Final tag: `v1.0.0`
- Student: Xu Bowen, ID 202583930025, secondary ID 20119434

## Requirements

- JDK 17 or later
- Gradle Wrapper is included; no global Gradle installation is required.

## Build and test

From a clean clone:

```bash
./gradlew build
./gradlew test
./gradlew jacocoTestReport
```

On Windows:

```powershell
.\gradlew.bat build
.\gradlew.bat test
.\gradlew.bat jacocoTestReport
```

The coverage report is generated under `build/reports/jacoco/test/html/index.html`.

## Run examples

```bash
./gradlew run --args="add --title "Deep Work" --author "Cal Newport" --category productivity"
./gradlew run --args="list"
./gradlew run --args="mark --id 1 --status reading"
./gradlew run --args="search --keyword deep"
./gradlew run --args="remove --id 1"
```

## Architecture

The CLI layer parses arguments and prints output. The service layer holds the reading-list rules. The repository layer loads and saves entries to a local JSON file. Two purposeful collection types are used: a hash map gives quick lookup by identifier, and a category index keeps filtered listing efficient.

## Testing and analysis

Unit tests cover validation, status changes, search, duplicates and persistence recovery. Command parsing tests check missing arguments and invalid status values. Static analysis rules are configured in the Gradle build; no unresolved warnings remain at the tagged release.

## Reflection

The toolchain changed the working rhythm: a change is not finished until its command path, validation rule, test and documentation note are together. This avoids leaving edge cases until the end, and it makes the project reproducible on another machine.
