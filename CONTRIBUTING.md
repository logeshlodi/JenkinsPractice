# Contributing

Thank you for helping improve this learning repository. Every lesson is a Jenkinsfile that
runs in the local Jenkins and in CI, and teaches one idea.

## Ground rules

- **One idea per lesson.** A new lesson is a new numbered folder in `pipelines/` with a
  commented `Jenkinsfile` and a short `README.md` (shows, run it, look for, common mistakes).
- **Lessons must pass.** Add the lesson to the list in `jenkins/casc.yaml`; CI runs every
  folder in `pipelines/`. If a lesson needs a special check, add it to
  `jenkins/run-all-lessons.sh`.
- **No secrets.** Use credentials created in `casc.yaml` from environment variables, and
  single quotes around anything secret in `sh`.
- **New plugins** go in `jenkins/plugins.txt` with a comment saying which lesson needs them.
- **Keep the app small.** `SwapStringExample` exists to be built; change it only when a lesson needs it.

## Before you open a pull request

1. `./mvnw verify` passes.
2. `jenkins/run-all-lessons.sh` passes against the local Jenkins (or let CI run it).
3. README, `docs/learning-roadmap.md` and `docs/interview-prep.md` mention new lessons.
4. `CHANGELOG.md` mentions anything a learner would notice.

## Commit messages

Say what changed and why, in the present tense: "Run lesson 07 checks in their own folders".
