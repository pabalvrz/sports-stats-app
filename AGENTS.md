# Repository instructions

When the user provides a GitHub issue for this repository, read and follow
[the local issue workflow](.codex/skills/github-issue-local-workflow/SKILL.md)
before implementation. Start from updated `develop` on a dedicated issue branch
using `feature/`, `bugfix/`, `docs/`, `test/`, `refactor/` or `task/` according to
the issue's main purpose (never `codex/`),
and create a pull request linked to the issue using the project template;
do not merge without an explicit request.

For code changes, also follow
[the architecture guide](.codex/skills/sports-stats-architecture/SKILL.md).

## Development commands

Use `make help` and `make services` to discover commands and services. Prefer
Makefile targets over constructing build or Docker commands manually. Use
`make verify` for full monorepo validation and `make verify SERVICE=<service-name>`
for targeted validation. When working directly inside a service, use its Makefile.
Create a service-specific Makefile for every new microservice and follow the
standard command contract in the architecture skill. Never bypass failing tests,
architecture rules or coverage checks.
