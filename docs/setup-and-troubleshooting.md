# Setup and troubleshooting

## Install

| Tool | Version | Check |
|------|---------|-------|
| JDK | 21 or newer (Temurin recommended) | `java -version` |
| Docker | Docker Engine or Docker Desktop with Compose v2 | `docker compose version` |
| curl, jq | any recent | `jq --version` |
| Git | any recent | `git --version` |

Maven is not needed: `./mvnw` (Linux, macOS, Git Bash) and `mvnw.cmd` (Windows) download
Maven 3.10.3 the first time.

## Step by step

```bash
git clone https://github.com/logeshlodi/learn-jenkins-pipelines.git
cd learn-jenkins-pipelines
./mvnw verify                                 # 21 tests, jar in target/
cp .env.example .env                          # set JENKINS_ADMIN_PASSWORD
docker compose up -d --build --wait           # first build downloads plugins: a few minutes
set -a; source .env; set +a
jenkins/run-all-lessons.sh                    # everything CI runs, on your computer
```

Open http://localhost:8080, sign in, and look at the builds `run-all-lessons.sh` made.

## Everyday commands

| Task | Command |
|------|---------|
| Build and test the app | `./mvnw verify` |
| Run the app | `java -jar target/learn-jenkins-pipelines.jar [first second]` |
| Coverage report | open `target/site/jacoco/index.html` after `./mvnw verify` |
| Start Jenkins | `docker compose up -d --build --wait` |
| Jenkins logs | `docker compose logs -f jenkins` |
| Run one job | `jenkins/run-job.sh lessons/07-parallel-and-matrix` |
| Run a job with parameters | `jenkins/run-job.sh lessons/03-environment-and-parameters SUCCESS GREETING=Hi` |
| Check a Jenkinsfile | `jenkins/validate-jenkinsfile.sh pipelines/04-when-conditions/Jenkinsfile` |
| Apply a `casc.yaml` change | `docker compose up -d --build` (rebuilds the image and restarts) |
| Start again from nothing | `docker compose down -v` |

## Editing a lesson

1. Change the lesson's `Jenkinsfile` and check it: `jenkins/validate-jenkinsfile.sh <file>`.
2. Commit. Jenkins builds committed changes of the branch in `PRACTICE_BRANCH`.
3. Run the job.

Working on a branch? Set `PRACTICE_BRANCH=*/my-branch` and `PRACTICE_LIBRARY_VERSION=my-branch`
in `.env`, then `docker compose up -d`.

## IDE setup

- **IntelliJ IDEA:** open `pom.xml` as a project. Mark `Jenkinsfile` files as Groovy (Settings >
  Editor > File Types > Groovy, add the pattern `Jenkinsfile*`) for highlighting. The
  *Jenkinsfile Pipeline Linter* plugins can call the validation endpoint the script uses.
- **VS Code:** open the folder and accept the recommended extensions
  (`.vscode/extensions.json`): Java support, Groovy highlighting for Jenkinsfiles, the Jenkins
  pipeline linter connector, Docker and EditorConfig. Point the linter at
  `http://localhost:8080/pipeline-model-converter/validate`.
- **Eclipse:** File > Import > Existing Maven Projects.

## CI

`.github/workflows/ci.yml` runs on every pull request and every push to `main`:

- `build`: `./mvnw verify` and `java -jar` on Ubuntu and Windows, Java 21 and 25.
- `jenkins`: builds the image, starts Jenkins with random passwords and secrets, runs
  `jenkins/run-all-lessons.sh`, and uploads every console log and the installed plugin
  versions as the `jenkins-logs` artifact.

## Troubleshooting

| Symptom | Cause and fix |
|---------|---------------|
| `Copy .env.example to .env and set JENKINS_ADMIN_PASSWORD` | `.env` is missing or the password is empty |
| Image build fails at `jenkins-plugin-cli` | The build cannot reach updates.jenkins.io. Check the network or set the proxy for Docker builds |
| `docker compose up --wait` times out | Jenkins is still starting or JCasC failed: `docker compose logs jenkins` and look for `ConfiguratorException` |
| Job missing after editing `casc.yaml` | The image was not rebuilt: `docker compose up -d --build` |
| `Jenkins or job ... did not come up` from `run-job.sh` | Wrong `JENKINS_URL` or port, or the password variables are not exported (`set -a; source .env; set +a`) |
| `Repository not found` or `dubious ownership` in the checkout | The folder is not mounted at `/repo`, or you started compose from another folder |
| `Couldn't find any revision to build` | `PRACTICE_BRANCH` names a branch that does not exist in this folder |
| `No such DSL method` | A plugin for that step is missing from `jenkins/plugins.txt` |
| `Scripts not permitted to use method ...` | The Groovy sandbox blocked a method in a Jenkinsfile. Use a pipeline step, or move the code to the shared library |
| Lesson 12: `No version specified for library` | `PRACTICE_LIBRARY_VERSION` is empty or names a missing branch |
| Port 8080 in use | `JENKINS_PORT=8081` in `.env`, and `JENKINS_URL=http://localhost:8081` for the scripts |
| `./mvnw: Permission denied` | `chmod +x mvnw`, or `git config core.fileMode true` and check out again |
