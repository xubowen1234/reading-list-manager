# Branching model

`main` always represents the submitted state. Development work is pushed on short-lived feature branches and merged back through pull requests.

Planned branches:

1. `feature/domain-model`: item model, status enum and repository.
2. `feature/cli-parser`: sub-commands, arguments and validation messages.
3. `feature/service-rules`: add, update, search and remove behaviour.
4. `feature/tests-analysis`: unit tests, coverage task and static analysis configuration.
5. `feature/category-index`: category index for filtered listing, added after the first four branches were merged.

Each branch focuses on one concern so that its commit history and review discussion remain readable. The four branches planned in Week 2 were opened as pull requests and merged into `main`; the category-index branch was a later refinement merged in the same no-fast-forward style so its commit stays visible in the history.
