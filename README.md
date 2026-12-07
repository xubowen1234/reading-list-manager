# Reading-list manager

A small Kotlin command-line tool for keeping track of books, papers and other reading items. It is the individual Assignment 1 submission for Software Development Tools (NUIST–SETU Joint Programme).

## Submission details

- Repository: https://github.com/xubowen1234/reading-list-manager
- Assessed tag: `v1.0.1` — https://github.com/xubowen1234/reading-list-manager/releases/tag/v1.0.1
- Earlier tag: `v1.0.0`, kept unchanged as the first submission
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

Unknown options, duplicate options and options without values are rejected. Errors while loading the JSON file are caught inside the same application error-handling path as command errors.

## Architecture

The CLI layer parses arguments and prints output. The service layer holds the reading-list rules. The repository layer loads and saves entries to a local JSON file using kotlinx.serialization. Two purposeful collection types do real work:

- An identity hash map (`mutableMapOf<Int, ReadingItem>`) gives direct lookup, insertion and removal by identifier.
- A category index (`mutableMapOf<String, MutableSet<Int>>`) groups item ids under their lower-cased category. `byCategory()` resolves only those ids instead of filtering the full list.

`all()` returns a sorted list snapshot for display. The primary map remains the single source of truth, and the category index is updated only after a revised snapshot has been saved successfully. Writes use a temporary file followed by replacement of the main JSON file.

## Testing and analysis

The source has 22 JUnit 5 cases: 15 service/repository tests and seven command-handler tests. In addition to the original behaviour, they cover blank input, invalid list status, punctuation and escaped characters in saved data, malformed JSON, identifier allocation after a reload, unknown options, missing option values and duplicate options.

Verification on 7 December 2026 used JDK 21 (Microsoft build 21.0.9) with the committed wrapper, Gradle 8.10.2. The first `gradlew.bat` run timed out while downloading the distribution, so the 8.10.2 archive was fetched from a mirror into the local wrapper cache; after that the wrapper resolved it without a global Gradle installation. `./gradlew.bat clean build` then completed with 22 tests, no failures, no errors and no detekt findings.

The `application` plugin and main class are configured explicitly, so the run examples above now work. Three commands were executed in sequence against the same data directory: `help`, `add --title "My, Test: Book" --author "Your Name" --category test --notes first,line`, and `list`. The listing returned `#1 [to-read] My, Test: Book by Your Name / test`, and the saved JSON kept the comma, the colon and the notes field intact across separate Gradle processes.

The regenerated JaCoCo results for this source are:

| Counter | Coverage |
| --- | ---: |
| Lines | 77.1% |
| Instructions | 75.2% |
| Branches | 63.4% |
| Methods | 82.0% |

The original `v1.0.0` suite had 13 cases and 51.9% branch coverage. The new persistence regression failed on that tag before the JSON implementation was replaced, which gives the test a specific purpose beyond increasing the count.

Static analysis runs through detekt, wired into the `check` task so a clean build runs it together with the tests. The default rule set is kept; only a few thresholds are relaxed for the size of this CLI:

- `ReturnCount` is raised to 4 because command handlers return validation messages early.
- `TooManyFunctions` is raised to 18 for the repository class.
- `MaxLineLength` and `MagicNumber` are disabled; these are candidates for removal in a later cleanup rather than permanent preferences.

No finding is left unresolved at `v1.0.1`. The empty detekt baseline in `config/detekt/baseline.xml` records that no finding was hidden through the baseline.

## Repository process note

The branching document now distinguishes the intended workflow from what is visible in the original repository history. Pull requests #1–#4 were opened against `base` and closed without a GitHub merge; the local merge commits on `main` are not evidence of four merged pull requests. The project record was also committed during final preparation rather than weekly. These limitations are recorded instead of being rewritten as successes.

The post-tag fix itself follows the intended workflow: `review/post-v1-improvements` was opened against `main` and merged on GitHub as pull request #5, and `v1.0.1` tags that merge commit. `v1.0.0` is untouched.

## References

- Kotlin language documentation: https://kotlinlang.org/docs/home.html
- kotlinx.serialization documentation: https://kotlinlang.org/docs/serialization.html
- Gradle User Manual: https://docs.gradle.org/8.10.2/userguide/userguide.html
- JUnit 5 User Guide: https://junit.org/junit5/docs/current/user-guide/
- detekt: https://detekt.dev/
- JaCoCo: https://www.jacoco.org/jacoco/

## Reflection

The review showed that a passing suite can still miss ordinary user data. The original JSON examples contained no commas, quotation marks or line breaks, so string splitting appeared adequate until a round-trip test used them. Replacing the parser and testing the failing case taught a more useful lesson than increasing coverage for its own sake: a test should protect a behaviour that can be explained and reproduced.

## AI Assistance Disclosure

The student contributed directly to the Kotlin implementation and wrote part of the code. Doubao was used as a development aid for additional implementation work and early documentation drafts. After `v1.0.0` was tagged, WorkBuddy assisted with reviewing the submission, reproducing defects, preparing and testing local fixes, and revising the documentation. The student's role therefore includes direct coding as well as responsibility for reviewing the design, checking the proposed changes, verifying the build and test results, and deciding which improvements to adopt. The later review did not alter the remote commit history, pull-request states or the `v1.0.0` tag.
