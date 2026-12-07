# Branching model

## Intended workflow

`main` represents the submitted state. Each feature is developed on a short-lived branch created from an up-to-date `main`. The branch is pushed, a pull request is opened **with `main` as its base**, and the pull request is merged on GitHub only after the build and relevant review are complete. The project record is updated at the time of the decision.

The feature branches used for the original work were:

1. `feature/domain-model`: item model, status enum and repository.
2. `feature/cli-parser`: sub-commands, arguments and validation messages.
3. `feature/service-rules`: add, update, search and remove behaviour.
4. `feature/tests-analysis`: unit tests, coverage task and static analysis configuration.
5. `feature/category-index`: category index for filtered listing.

## Evidence from `v1.0.0`

The actual tagged history does not fully implement the intended workflow. Pull requests #1–#4 used `base` rather than `main` as their target and are recorded by GitHub as closed with `merged_at: null`. They were not merged pull requests. The merge commits visible on `main` were created locally, including a later no-fast-forward merge for `feature/category-index`.

This distinction is retained in the documentation because a local merge commit with a pull-request-like message is not equivalent to GitHub merge evidence. No commit dates, pull-request states or tag history have been rewritten during the post-tag review.

## Post-tag branch

`review/post-v1-improvements` carries the JSON, validation and regression-test corrections. It was pushed, opened as pull request #5 with `main` as the base, and merged on GitHub, so the merge commit on `main` is GitHub-generated rather than local. The release tag `v1.0.1` points at that merge commit.

This is the only change set in the repository with GitHub merge evidence. `v1.0.0` and the pull-request records for #1–#4 were left as they were; the fix was published as a new version rather than as a reinterpretation of the old tag.
