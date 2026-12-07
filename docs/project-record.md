# Project record

This record is kept alongside the commit history. The week headings below organise the original decisions by intended milestone, but Git history shows that the record was committed during final preparation on 5 December 2026 rather than updated contemporaneously each week. It should therefore not be presented as satisfying the brief's weekly-record requirement. Assignment 1 is an individual piece of work, so there are no team meetings or task allocation between members to record.

## Week 2

- Decision: adopt the reading-list manager domain from the three options.
- Reason: it has a clear set of entry attributes (title, author, status, category, notes) and enough rules — duplicates, status changes, search — to exercise validation and a persistence layer without becoming a large product.
- State: repository initialised; branching model written in `docs/branching-model.md`.

## Week 3

- Decision: use the Gradle wrapper and pin dependency versions in `build.gradle.kts`.
- Reason: a clean clone on a laboratory machine should build without a global Gradle install, and pinned versions keep the build reproducible.
- State: wrapper committed; Kotlin JVM, JUnit 5, JaCoCo and shadow plugin versions recorded in the build script.

## Week 4

- Decision: split the code into model, repository, service and command-handler layers.
- Reason: parsing rules and storage rules tend to change separately; keeping them apart means a CLI change does not touch validation, and a storage change does not spread through every command.
- Decision: persist entries to a local JSON file rather than a database.
- Reason: the domain is small and the brief asks for a persistence layer, not a server; a plain file keeps the toolchain light and easy to inspect.
- State: item model, status enum, JSON load/save, sub-commands and argument validation implemented.

## Week 5

- Decision: add JUnit 5 tests, a JaCoCo coverage report task and detekt static analysis, wired into the `check` task.
- Reason: the build should run tests and analysis together on a clean clone, and coverage should be produced as a build task rather than a manual step.
- Decision: keep the default detekt rule set and relax only a few size thresholds, recording each reason in the README.
- Reason: broad suppression would hide real issues; targeted threshold changes are easier to justify and review.
- Decision: add a category index (`map` of category to id set) in the repository.
- Reason: a category-filtered listing only needs the ids in that group before the status filter is applied; the index is kept consistent on add, replace and remove, and is covered by tests.
- State: 13 test cases pass with no failures or errors; detekt reports no unresolved findings.

## Week 6

- Decision: prepare the README, report and final tag for submission.
- Reason: the tagged build is the point where a clean-clone build, tests, coverage report and static-analysis report have all been checked together.
- State: tag `v1.0.0` points at the submitted main branch; build outputs, generated jars and local credentials are ignored through `.gitignore` and are not committed.

## Post-tag review — 7 December 2026

- Evidence: the original 13 tests and detekt passed on JDK 21, but a new special-character round-trip test failed on `v1.0.0` and showed corrupted values after restore.
- Decision: replace the hand-written JSON parser with kotlinx.serialization and save a revised snapshot before mutating the in-memory indexes.
- Decision: move repository construction inside the application's `try` block, reject invalid option syntax, validate list status, and resolve category entries directly through the index.
- Decision: configure the `application` plugin and main class after the README's `./gradlew run` command was found to fail on the tagged version with `Task 'run' not found`.
- Evidence: the improved source passes 22 tests and detekt; JaCoCo reports 77.1% line, 75.2% instruction, 63.4% branch and 82.0% method coverage. `help`, an `add` with a comma and a colon in the title, and `list` were run in sequence and the punctuation survived the round trip.
- Process finding: GitHub records pull requests #1–#4 as closed against `base`, not merged into `main`. This is documented as a limitation rather than rewritten as a successful workflow.
- State: merged through pull request #5 with `main` as the base and released as `v1.0.1`. `v1.0.0` remains unchanged.
