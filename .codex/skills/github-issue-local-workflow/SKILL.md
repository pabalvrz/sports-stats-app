---
name: github-issue-local-workflow
description: Implement GitHub issues in sports-stats-app on an issue-linked branch and create a pull request using the project template.
---

# GitHub issue workflow

Apply when the user provides a GitHub issue for this repository, including a message containing only an issue URL.

1. Read the issue and inspect the working tree before changing code. Preserve any existing local work; never discard changes or switch branches in a way that mixes unfinished work from another issue. If necessary, use an isolated worktree or ask how to preserve conflicting work.
2. Before implementation, switch to `develop` and run `git pull --ff-only origin develop`. If the pull fails or branches have diverged, resolve the blocker without resetting or overwriting local work. Do not start from a stale or unrelated branch.
3. Create a new issue branch from the updated `develop`, named `<type>/<issue-number>-<short-description>` using the type mapping below. If resuming the same issue, continue its existing branch rather than creating another. Link the development branch to the corresponding GitHub issue using the GitHub issue development association; including the issue number in the branch name alone does not establish that link.
4. Implement the issue and run the relevant checks. Record any failures or checks that could not be completed.
5. Commit and push the issue branch, then create a pull request targeting `develop` and associate it with the corresponding GitHub issue. Use the repository pull request template and fill every section accurately, including `Closes #<issue-number>` under Related issue and truthful checklist and validation details. Use a draft pull request if the work or required checks are incomplete.
6. Report the branch, pull request, issue association, changes and validation results. Do not merge the pull request or close the issue manually unless explicitly requested.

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
