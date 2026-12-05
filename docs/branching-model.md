# Branching model

`main` always represents the submitted state. Development work is pushed on short-lived feature branches and merged through pull requests.

Planned branches:

1. `feature/domain-model`: item model, status enum and repository.
2. `feature/cli-parser`: sub-commands, arguments and validation messages.
3. `feature/service-rules`: add, update, search and remove behaviour.
4. `feature/tests-analysis`: unit tests, coverage task and static analysis configuration.

Each branch focuses on one concern so that its commit history and PR discussion remain readable.
