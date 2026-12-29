# Interview preparation: Jenkins

Questions are grouped by topic, from beginner to advanced. Each topic points to the lesson
that shows the answer running. Answers are short on purpose: say them in your own words,
then add an example from this repository.

## How to explain this repo in an interview

**Two-minute answer**

"This is my Jenkins learning repo. In 2022 it was one Java file, `SwapString.java`, that I pushed
again and again to practise triggering a Jenkins job. In December 2026 I rebuilt it into a
learning path: fifteen lessons in `pipelines/`, each with a commented `Jenkinsfile` and a README,
from hello world to shared libraries, Docker agents and a GitHub Actions comparison. It is a
practice repo, not a company setup.

The application is still that swap example, now a Maven project on Java 21 with JUnit 6.1.3 and
AssertJ, built with the Maven wrapper. Jenkins itself is code too: `jenkins/Dockerfile` starts
from the `jenkins/jenkins:2.580.3-lts-jdk21` image, `plugins.txt` lists the plugins and
`casc.yaml` configures security, credentials and one job per lesson. `docker compose up` gives
me the same Jenkins on any laptop.

On GitHub Actions the Maven build runs on Ubuntu and Windows with Java 21 and 25. A second job
starts that Jenkins in Docker, validates every declarative Jenkinsfile and runs every lesson. It
shows that I treat a pipeline as code that is reviewed and tested, not as clicks in a UI."

**Design choices and why**

- **Jenkins as code** (`jenkins/casc.yaml`, `plugins.txt`, `Dockerfile`): the whole setup is
  reviewable and reproducible. The cost is that plugins are not pinned yet, so a new plugin release
  can change behaviour between two image builds.
- **One lesson per folder** (`pipelines/01-hello-world` to `15-testing-the-library`): each idea runs
  on its own as a job in the Lessons folder, so a learner can break one without breaking the others.
- **Proof that secrets are masked** (`jenkins/run-all-lessons.sh`, `run-job.sh`): lesson 06 runs with
  `FORBID_TEXT` set to the token, so the job fails if the secret ever appears in the log.
- **A shared library with unit tests** (`shared-library/`, `SharedLibraryTest`, `FakeJenkins`): the
  library steps are tested without a Jenkins by a small class that records the steps.
- **Builds on the built-in node**: fine for a local learning Jenkins; the enterprise notes explain
  why a shared Jenkins should use agents instead.

**One problem I solved**

- **Situation:** the 2022 repo had one Java file and seven commits, most named "push". No build file,
  no test, no Jenkinsfile, no README.
- **Task:** turn it into a Jenkins course where every lesson is proven to run, not just written.
- **Action:** I kept the swap code as the app, added a Maven build and tests, a Jenkins in Docker
  configured as code, and a CI job that validates each Jenkinsfile and runs each lesson.
- **Result:** the modernization report records 12 of 12 declarative Jenkinsfiles valid, every lesson
  job SUCCESS, and lesson 06's log showing `****` instead of the secret.

**Follow-up questions to expect**

- *How do you check a Jenkinsfile without running it?* `jenkins/validate-jenkinsfile.sh` asks a
  running Jenkins to validate it. Scripted pipelines (lesson 11) cannot be checked this way.
- *Why single quotes around a secret in `sh`?* With double quotes Groovy puts the secret into the
  command string; with single quotes the shell reads it from the environment (lesson 06 README).
- *Declarative or scripted?* Declarative for most pipelines: fixed structure, validation, `post`
  blocks. Scripted when you need full Groovy control (lesson 11 compares them).
- *How would you speed up a slow pipeline?* `parallel` and `matrix` stages, with `failFast` where it
  helps (lesson 07).
- *Jenkins or GitHub Actions?* Lesson 14 runs the same test pipeline in both and lists the
  trade-offs block by block.

**If they ask what you would improve**

- Pin the plugin versions.
- A Kubernetes-agent lesson.
- A multibranch lesson with an organization folder against a real GitHub repository.

## 1. Jenkins basics (README, Stage 1)

**Beginner**
- *What is Jenkins?* An open-source automation server, mostly used for CI/CD. It runs jobs
  (builds) on a controller and on agents, and its features come from plugins.
- *Controller and agent?* The controller schedules builds, stores configuration and shows
  the UI. Agents are machines that run the builds. Builds should run on agents, not on the
  controller.
- *What is an executor?* A slot for one build on a node. Two executors on an agent means two
  builds at once.
- *Freestyle job or pipeline?* Freestyle jobs are configured with forms in the UI. A pipeline
  is code in a `Jenkinsfile`, reviewed and versioned with the application.

**Intermediate**
- *What is a workspace?* The folder on the agent where a job checks out code and builds.
  It can be reused between builds, which is why `cleanWs()` exists.
- *What is Configuration as Code (JCasC)?* A YAML file (here `jenkins/casc.yaml`) that
  describes the whole Jenkins setup: security, credentials, tools, jobs. It makes Jenkins
  reproducible and reviewable.

**Advanced**
- *How do you upgrade Jenkins safely?* Pin the LTS image and every plugin version, test the
  upgrade on a copy (a container like this repository's), read the changelog and security
  advisories, back up `JENKINS_HOME`, then roll forward with a way back.

## 2. Declarative pipeline structure (lessons 01, 02)

**Beginner**
- *Required blocks?* `pipeline`, `agent`, `stages` with at least one `stage`, each with `steps`.
- *Where does the Jenkinsfile live?* In the repository root, next to the code it builds
  (here `Jenkinsfile`), so a change to the build is reviewed like a change to the code.

**Intermediate**
- *Declarative or scripted?* Declarative has a fixed structure that Jenkins checks before
  running, plus `when`, `post`, `options`, `matrix` and restart from a stage. Scripted is
  plain Groovy: more freedom, no checks. Prefer declarative (lesson 11 compares them).
- *What is a `script` block for?* A little Groovy logic inside declarative. Long script
  blocks belong in a shared library.
- *Why does `sh 'cd dir'` then `sh 'ls'` not list `dir`?* Each `sh` is a new shell. Use one
  multi-line `sh` or `dir('dir') { }`.

**Advanced**
- *What is CPS and why does `@NonCPS` exist?* Pipelines run in a Groovy interpreter that
  saves the program's state after each step, so a build survives a controller restart.
  Objects kept across steps must be serializable. `@NonCPS` methods run normally, without
  saving state, and may not call steps (lesson 10).

## 3. Variables and parameters (lesson 03)

- *Beginner: name some built-in variables.* `BUILD_NUMBER`, `JOB_NAME`, `BUILD_URL`,
  `WORKSPACE`, and from Git `GIT_COMMIT`, `GIT_BRANCH`.
- *Intermediate: single or double quotes?* Double quotes let Groovy fill in `${...}` before
  the shell sees the text; single quotes pass the text as it is, and the shell fills in
  `$NAME`. With secrets, always single quotes.
- *Intermediate: why are a new job's parameters missing?* Jenkins learns them from the
  Jenkinsfile, so they appear after the first build.
- *Advanced: how do you keep parameter values safe?* Never take a secret as a `string`
  parameter: it is stored in the build record. Use credentials, or a `password`/credentials
  parameter.

## 4. Conditions and results (lessons 04, 05)

- *Beginner: how do you run a stage only on main?* `when { branch 'main' }` in a
  multibranch job.
- *Intermediate: SUCCESS, UNSTABLE, FAILURE, ABORTED?* UNSTABLE usually means the build
  worked but tests or quality gates failed; FAILURE means a step failed; ABORTED means
  someone or a timeout stopped it.
- *Intermediate: `catchError` vs `try`/`catch`?* `catchError` marks a stage and the build
  with a chosen result and carries on; `try`/`catch` is Groovy and leaves the result to you.
- *Advanced: post condition order?* `always`, `changed`, `fixed`, `regression`, `aborted`,
  `failure`, `success`, `unstable`, `unsuccessful`, then `cleanup` last.

## 5. Credentials and security (lesson 06)

- *Beginner: where do secrets go?* In Jenkins credentials (or an external vault through a
  plugin), referenced by ID; never in the Jenkinsfile or the repository.
- *Intermediate: `credentials()` vs `withCredentials`?* `credentials()` in `environment`
  exposes the secret to a whole stage or pipeline; `withCredentials` limits it to the steps
  inside. Smaller scope is safer.
- *Intermediate: does masking make printing safe?* No. Masking hides the exact value; a
  changed form (`base64`, reversed) prints in clear.
- *Advanced: what is the risk of Groovy interpolation with secrets?* The secret becomes part
  of the command line, visible to other processes on the agent and in process listings.
- *Advanced: why not build on the controller?* A build there can read `JENKINS_HOME`,
  including every credential. Set the built-in node's executors to 0 on a shared Jenkins.

## 6. Speed: parallel and matrix (lesson 07)

- *Beginner: how do you run stages at the same time?* `parallel { stage { } stage { } }`.
- *Intermediate: what does `failFast` do?* Stops the other branches as soon as one fails.
- *Intermediate: what is a matrix?* The same stages for each combination of axes (browser ×
  platform), with `excludes` for combinations you do not support.
- *Advanced: what goes wrong with parallel on one agent?* Branches share the workspace and
  overwrite each other's output. Give each branch its own agent or folder.

## 7. Artifacts and reports (lesson 08)

- *Beginner: how do you show test results?* `junit 'target/surefire-reports/*.xml'`, in
  `post { always { } }` so it runs when tests fail.
- *Intermediate: `stash` or `archiveArtifacts`?* `stash` passes files between stages of one
  build and is deleted afterwards; `archiveArtifacts` keeps files with the build.
- *Intermediate: what is a fingerprint?* A checksum Jenkins records for a file, so it can
  tell which build produced it and which builds used it.
- *Advanced: where should release artifacts live?* In an artifact repository (Nexus,
  Artifactory, a container registry), not in Jenkins, which is not built to store large
  files for years.

## 8. Reliability (lesson 09)

- *Beginner: how do you stop a build from hanging?* `options { timeout(...) }`, and
  `timeout { }` around single risky steps.
- *Intermediate: when is `retry` right?* For things outside your control, like a download.
  Not for flaky tests: retrying hides the bug.
- *Advanced: what is wrong with `input` inside an agent block?* It holds the executor while
  it waits for a person. Ask outside the agent, with a timeout and `submitter`.

## 9. Triggers (lesson 10)

- *Beginner: name three ways to start a build.* A person, a schedule (`cron`), a new commit
  (`pollSCM` or a webhook), another job (`upstream`).
- *Intermediate: what does `H` mean in a schedule?* A hash of the job name picks a fixed
  minute, so jobs spread out instead of all starting at once.
- *Intermediate: polling or webhook?* Webhooks start builds at once and cost nothing between
  pushes; polling works when the Git server cannot reach Jenkins.

## 10. Shared libraries (lesson 12)

- *Beginner: why a shared library?* To write common pipeline code once, for example a
  standard Maven build, and use it from every repository.
- *Intermediate: what goes in `vars/`, `src/` and `resources/`?* Custom steps (one file per
  step, `call()` runs it), Groovy classes, and files read with `libraryResource`.
- *Advanced: why pin a library version?* `@Library('lib@v1.4.0')` stops one library change
  from breaking every pipeline at once. Global libraries are trusted (they run outside the
  sandbox), so their repository needs reviews and restricted write access.
- *Intermediate: how do you test a shared library?* Unit tests with fake steps for the logic (lesson 15, or
  JenkinsPipelineUnit in a real team), then one short run in a real Jenkins for the sandbox and the plugins.

## 11. Docker agents (lesson 13)

- *Beginner: what does `agent { docker { image 'maven:3.10.3-eclipse-temurin-21' } }` do?*
  It runs that stage inside a container from the image, with the workspace mounted, so the
  build tools come from the image instead of being installed on the agent.
- *Intermediate: why `agent none` at the top?* So each stage picks its own agent or image and
  no executor is held while nothing runs. `reuseNode true` keeps a stage on the same node and
  workspace as the one before it.
- *Advanced: what is the risk of mounting the Docker socket into Jenkins?* Anyone who can run a
  build can start a privileged container and own the host. Use dedicated build agents,
  Kubernetes pod agents, or rootless engines instead of a socket on the controller.
- *Scenario: builds started failing after nobody changed the Jenkinsfile.* A floating image tag
  (`maven:latest`) moved. Pin tags or digests and update them on purpose.

## 12. Jenkins and GitHub Actions (lesson 14)

- *How do stages map to GitHub Actions?* Jenkins stages run in order inside one build; GitHub Actions jobs run
  in parallel unless `needs:` orders them, and steps inside a job run in order.
- *What replaces `post { always { } }`?* A step with `if: always()`; `failure { }` becomes `if: failure()`.
- *Is there a `retry` step?* Not built in. Rerun failed jobs, or make the test runner retry (Surefire,
  Playwright and TestNG all can).
- *When would you keep Jenkins?* Builds that must stay inside the company network, many existing plugins
  and shared libraries, or tools that GitHub-hosted runners cannot reach. Self-hosted runners close part of
  that gap but bring back the upkeep.

## Real enterprise scenarios

1. **"Builds are slow."** Find the slow stage in Stage View. Cache dependencies on the agent
   (a persistent `~/.m2`), run independent checks in `parallel`, split long test suites
   across agents, and avoid `cleanWs()` before the build if a warm workspace is safe.
2. **"Someone printed a password in the log."** Rotate the secret first. Then delete the
   build logs that hold it, move the step into `withCredentials` with single quotes, and add
   a CI check like lesson 06's `FORBID_TEXT`.
3. **"After a plugin update, half the pipelines fail."** Roll back to the pinned plugin list
   from the last good image. Then test updates on a copy before production, as this
   repository's CI does with every pull request.
4. **"Fifty repositories copy the same Jenkinsfile."** Move the shared stages into a library
   step (`mavenBuild`), release it with a version, and update repositories one by one.
5. **"The controller ran out of disk."** Add `buildDiscarder` to every pipeline, move
   artifacts to an artifact repository, and stop building on the controller.

## Common mistakes

- Running builds on the controller of a shared Jenkins.
- Secrets in double-quoted strings, in parameters, or in the repository.
- `junit` in `steps` instead of `post { always { } }`.
- Unpinned plugins and `latest` images on a production Jenkins.
- `retry` around flaky tests.
- Long Groovy in Jenkinsfiles instead of a tested shared library.
- No `timeout`, so a stuck build holds an executor for days.

## Frequently asked

- *Is Jenkins still used?* Yes, widely, especially where teams need self-hosted builds,
  many plugins or complex pipelines. Many teams also use GitHub Actions or GitLab CI; the
  concepts (stages, agents, secrets, artifacts) carry over.
- *Do I need to know Groovy?* Enough for `script` blocks and shared libraries. Declarative
  pipelines need very little.

## Official documentation

- Pipeline syntax: https://www.jenkins.io/doc/book/pipeline/syntax/
- Pipeline steps reference: https://www.jenkins.io/doc/pipeline/steps/
- Using credentials: https://www.jenkins.io/doc/book/using/using-credentials/
- Shared libraries: https://www.jenkins.io/doc/book/pipeline/shared-libraries/
- Configuration as Code: https://www.jenkins.io/projects/jcasc/
- Docker image: https://github.com/jenkinsci/docker
- Security: https://www.jenkins.io/doc/book/security/
