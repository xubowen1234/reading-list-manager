# Project record

## Week 2

Domain chosen: reading-list manager. Repository created with the branching model described in `docs/branching-model.md`.

## Week 3

Gradle wrapper added and dependency versions pinned in `build.gradle.kts`. The build baseline runs from a clean clone with no global Gradle install.

## Week 4

Domain model, CLI commands and JSON persistence implemented. The repository keeps entries in a hash map and serialises them to a local JSON file.

## Week 5

JUnit 5 tests, JaCoCo coverage report task and detekt static analysis added. A category index keeps filtered listings cheap, and tests cover category filtering plus index consistency after removal. Findings are triaged against the default rule set; relaxed thresholds are recorded in the README rather than hidden behind broad suppression.

## Week 6

README, report and final tag prepared for submission. The tagged build compiles, passes all tests, generates coverage and reports zero unresolved detekt findings.
