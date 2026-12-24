# Security policy

This is a learning repository: a tiny Java application and Jenkins pipelines that run in a
local Jenkins on your own computer. It is not a deployed service.

## Reporting a problem

If you find a security problem, such as a committed secret or a plugin with a known
vulnerability, open a GitHub issue **without** the secret itself, or use GitHub's private
vulnerability reporting for this repository if it is turned on.

## What the repository does to stay safe

- No passwords or tokens are in the repository. The admin password and the lesson 06
  practice secrets come from environment variables (`.env`, which git ignores).
- `docker compose` refuses to start without an admin password and publishes Jenkins on
  127.0.0.1 only.
- The repository is mounted read-only into the container.
- CI generates random passwords and secrets for every run and checks that the lesson 06
  secret never appears in the log.
- Dependabot proposes Maven, GitHub Actions and Jenkins image updates every week.
- CI workflows only have read access to the repository.

## Settings that are only for the local learning Jenkins

Do not copy these to a shared Jenkins:

- `hudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true` (lets jobs clone `file:///repo`)
- builds on the built-in node (`numExecutors: 2`)
- a local admin user with full rights (`loggedInUsersCanDoAnything`)

`docs/ENTERPRISE-NOTES.md` explains what to use instead.
