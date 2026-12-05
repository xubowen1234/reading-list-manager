# Reading-list manager

A small Kotlin command-line tool for keeping track of books, papers and other reading items. It is the individual Assignment 1 submission for Software Development Tools (NUIST–SETU Joint Programme).

## Submission details

- Repository: https://github.com/xubowen1234/reading-list-manager
- Final tag: `v1.0.0`
- Student: Xu Bowen, ID 202583930025, secondary ID 20119434

## Requirements

- JDK 17 or later
- The Gradle Wrapper is committed, so no global Gradle installation is required.

## Build and test

From a clean clone:

```bash
./gradlew build
./gradlew test
./gradlew jacocoTestReport
./gradlew detekt
```

On Windows:

```powershell
.\gradlew.bat build
.\gradlew.bat test
.\gradlew.bat jacocoTestReport
.\gradlew.bat detekt
```

The JaCoCo coverage report is generated under `build/reports/jacoco/test/html/index.html`.
The detekt report is generated under `build/reports/detekt/detekt.html`.

## Run examples

```bash
./gradlew run --args="add --title \"Deep Work\" --author \"Cal Newport\" --category productivity"
./gradlew run --args="list"
./gradlew run --args="mark --id 1 --status reading"
./gradlew run --args="search --keyword deep"
./gradlew run --args="remove --id 1"
```

## Architecture

The CLI layer parses arguments and prints output. The service layer holds the reading-list rules. The repository layer loads and saves entries to a local JSON file. Two purposeful collection types do real work:

- An identity hash map (`mutableMapOf<Int, ReadingItem>`) gives quick lookup, insertion and removal by identifier.
- A category index (`mutableMapOf<String, MutableSet<Int>>`) groups item ids under their lower-cased category, so a category-filtered listing only considers ids in that group before the status filter is applied.

`all()` returns a sorted list snapshot for display; it is derived from the map rather than kept as a third source of truth, which keeps the two indexes consistent on add, replace and remove.

## Testing and analysis

Unit tests cover validation, status changes, search, duplicates, category filtering, persistence recovery and index consistency after removal. Command-parsing tests check missing arguments, unknown commands and non-numeric identifiers. In total the build runs 13 JUnit 5 cases (nine service-level, four CLI-level) with no failures and no errors on the tagged build. JaCoCo reports about 79% line coverage on the main source, with the uncovered branches concentrated on malformed-input and parser edge paths.

Static analysis runs through detekt, wired into the `check` task so a clean clone runs it together with the tests. The default rule set is kept; only a few thresholds are relaxed for the size of this CLI:

- `ReturnCount` is raised to 4: each command handler returns a validation message early, which is the clearest way to surface the missing option to the user.
- `TooManyFunctions` threshold is raised to 18: the repository groups persistence, parsing, serialisation and index helpers into one class.
- `MaxLineLength` and `MagicNumber` are disabled: long command strings and short id literals are clearer here than split lines or named constants.

No finding is left unresolved at the tagged release. The empty detekt baseline in `config/detekt/baseline.xml` records that no rule was suppressed as a permanent exception.

## References

- Kotlin language documentation: https://kotlinlang.org/docs/home.html
- Gradle User Manual: https://docs.gradle.org/8.10.2/userguide/userguide.html
- detekt: https://detekt.dev/
- JaCoCo: https://www.jacoco.org/jacoco/

## Reflection

The toolchain changed the working rhythm: a change is not finished until its command path, validation rule, test and documentation note are together. That avoids leaving edge cases until the end, and it makes the project reproducible on another machine.
