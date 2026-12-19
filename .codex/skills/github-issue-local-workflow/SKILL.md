---
name: github-issue-local-workflow
description: Prepare an issue-linked draft pull request, implement locally, and leave changes for user review before committing.
---

# GitHub issue workflow

Apply when the user provides a GitHub issue for this repository, including a message containing only an issue URL.

1. Read the issue and inspect the working tree before changing code. Preserve any existing local work; never discard changes or switch branches in a way that mixes unfinished work from another issue. If necessary, use an isolated worktree or ask how to preserve conflicting work.
2. For every implementation, before creating the issue branch, switch to `develop` and run `git pull --ff-only origin develop`, even if the local branch appears current. A previously fetched `origin/develop` is not a substitute for this pull. If the pull fails or branches have diverged, resolve the blocker without resetting or overwriting local work. Do not start from a stale or unrelated branch.
3. Create a new issue branch from the updated `develop`, named `<type>/<issue-number>-<short-description>` using the type mapping below. If resuming the same issue, continue its existing branch and pull request rather than creating another. Link the development branch to the corresponding GitHub issue using the GitHub issue development association; including the issue number in the branch name alone does not establish that link.
4. Before implementation, push the issue branch and create a draft pull request targeting `develop`, linked to the issue. GitHub requires a difference from the base branch to open a pull request: if necessary, create and push a single empty setup commit solely for this purpose. Do not commit implementation changes at this stage. Use the repository pull request template, include `Closes #<issue-number>` under Related issue, and make the draft status and pending work clear. If remote setup is blocked, report the reason and continue the independent local implementation; do not claim the branch or pull request was created remotely.
5. Implement the issue locally and run the relevant checks. Leave all implementation changes uncommitted and unstaged for the user to review in the working-tree diff, including new files. Report the branch, draft pull request, issue association, changes, validation results and any blockers. A draft pull request shows only pushed commits, so explain that the implementation is available locally until committed and pushed.
6. Wait for the user to explicitly instruct you to commit. Once instructed, commit the reviewed changes and push them to the issue branch; update the pull request description and validation checklist accurately. Do not commit or push implementation changes merely because implementation or validation is complete. Do not mark the pull request ready, merge it or close the issue unless explicitly requested.

## Issue types and branch prefixes

Choose the prefix by the main purpose of the issue, following `CONTRIBUTING.md`:

| Issue type | Main purpose | Branch prefix |
| --- | --- | --- |
| Feature | New or improved product functionality | `feature/` |
| Bug | Fix incorrect or unexpected behavior | `bugfix/` |
| Docs | Documentation only | `docs/` |
| Test | Tests, coverage or architecture checks | `test/` |
| Refactor | Internal restructuring preserving observable behavior | `refactor/` |
| Task | Maintenance, CI, dependencies, tooling or other project work | `task/` |

Use the explicit type in the issue title and labels as context, and read its actual scope. Legacy `[Task]` issues can describe tests or refactors: use `test/` or `refactor/` when that is their main purpose. The legacy `type: chore` label maps to Task; do not introduce a separate Chore issue type or `chore/` prefix. Do not use `codex/` for issue branches.

Tests and documentation accompanying a feature or bug fix stay on its `feature/` or `bugfix/` branch. Use lowercase, hyphen-separated descriptions and always include the issue number. For example, issue #33 adding ArchUnit checks uses `test/33-archunit-architecture-tests`.

Do not change remote issue titles, labels or types just to select a local branch name unless the user asks for those remote changes.
