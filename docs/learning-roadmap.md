# Learning roadmap

Work through the stages in order. Each one ends with something you can show: a green build,
a report, a passing lesson. Every lesson runs in the local Jenkins (`docker compose up -d
--build --wait`) and in CI.

## Stage 1: Get Jenkins running (half a day)

1. Install Docker and a JDK 21. Build the app without Jenkins: `./mvnw verify`.
2. Start the local Jenkins (README, *Run the pipeline in a local Jenkins*). Sign in.
3. Read `jenkins/Dockerfile`, `jenkins/plugins.txt` and `jenkins/casc.yaml`. Find where the
   admin user, the jobs and the plugins come from. Nothing was clicked.
4. Press **Build Now** on `jenkinspractice`. Open the console output, the Test Result page
   and the archived jar.

**You can now explain:** controller, plugin, job, build, workspace, console log, artifact.

## Stage 2: Declarative basics (one day)

| Lesson | Goal |
|--------|------|
| 01 Hello world | Name the required blocks of a declarative pipeline |
| 02 Stages and steps | Run shell commands, capture output, work with files |
| 03 Environment and parameters | Use built-in variables, your own variables and parameters |
| 04 When conditions | Skip a stage on purpose and explain why it was skipped |
| 05 Post and error handling | Decide what a failure means for the build result |

**Exercise:** add a `parameters` block to the root `Jenkinsfile` that chooses whether the
`Run` stage runs. Validate it with `jenkins/validate-jenkinsfile.sh Jenkinsfile`.

## Stage 3: Pipelines a team can rely on (one day)

| Lesson | Goal |
|--------|------|
| 06 Credentials | Use a secret without it reaching the code, the command line or the log |
| 07 Parallel and matrix | Cut build time and test many combinations |
| 08 Artifacts and reports | Publish tests and coverage; build once and keep the file |
| 09 Timeouts, retry and input | Keep builds from hanging; ask for an approval safely |
| 10 Triggers and build causes | Start builds from commits and schedules; react to the cause |

**Exercise:** raise the coverage quality gate in lesson 08 to 90 % and see the build turn
UNSTABLE. Then write the test for `SwapStringExample.main` that brings it back.

## Stage 4: Scale it out (one to two days)

| Lesson | Goal |
|--------|------|
| 11 Scripted pipeline | Read older pipelines and convert them to declarative |
| 12 Shared library | Move repeated pipeline code into a versioned library |
| 13 Docker agents | Let each stage bring its own tools in a pinned container image |
| 14 Jenkins and GitHub Actions | Read the same pipeline in both tools and translate between them |
| 15 Testing the library | Prove a library change in seconds, before any pipeline uses it |

Then read `docs/enterprise-notes.md` for what changes on a shared Jenkins: agents instead of
the built-in node, multibranch jobs and webhooks, folders and permissions, backups.

**Exercise:** add a `vars/notify.groovy` step to the library that prints the build result,
call it from `post { always { } }` in lesson 12, and run `jenkins/run-all-lessons.sh`.

## Stage 5: Interview ready

Go through `docs/interview-prep.md`. For each scenario, say your answer out loud, then
check it against the lesson it points to.

## After this repository

- Run builds on agents: a Docker or Kubernetes agent (Kubernetes plugin) instead of the
  built-in node.
- Multibranch pipelines and GitHub or GitLab webhooks, with pull request builds.
- JenkinsPipelineUnit, the full tool behind the idea of lesson 15.
- Compare with GitHub Actions and GitLab CI: `.github/workflows/ci.yml` in this repository
  does a similar job, so it is a good place to start.
