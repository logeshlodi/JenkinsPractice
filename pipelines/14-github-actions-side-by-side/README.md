# 14 Jenkins and GitHub Actions side by side

**Shows:** one test-automation pipeline written twice: as a declarative `Jenkinsfile` here, and as a
GitHub Actions workflow in [`.github/workflows/lesson-14-side-by-side.yml`](../../.github/workflows/lesson-14-side-by-side.yml).
Every block in each file names its twin in the other.

**Why:** many teams run both, or move from one to the other. Knowing how each idea maps makes either one
easy to read, and it is a common interview question.

**Run it:** the job `lessons/14-github-actions-side-by-side` in the local Jenkins. The workflow runs on
GitHub for pull requests that change this lesson, or by hand from the Actions tab with a `suite` choice.

| Idea | Jenkins (declarative) | GitHub Actions |
|---|---|---|
| Where it runs | `agent any`, `agent { docker { ... } }`, `agent { label 'linux' }` | `runs-on: ubuntu-latest`, `container:`, self-hosted runner labels |
| Inputs | `parameters { choice(...) }` | `on.workflow_dispatch.inputs` |
| Variables | `environment { }` | `env:` at workflow, job or step level |
| Secrets | `credentials('id')`, `withCredentials` | `${{ secrets.NAME }}`, environments with reviewers |
| Order of work | `stages` run one after another | jobs run in parallel unless `needs:` orders them |
| Parallel and matrix | `parallel { }`, `matrix { axes { } }` | separate jobs, `strategy.matrix` |
| Conditions | `when { branch 'main' }` | `if: github.ref == 'refs/heads/main'` |
| Always / on failure | `post { always { } failure { } }` | `if: always()`, `if: failure()` |
| Timeouts | `options { timeout(...) }`, `timeout { }` | `timeout-minutes:` on a job or step |
| Retries | `retry(2) { }` | no built-in step; rerun failed jobs, or an action |
| One build at a time | `options { disableConcurrentBuilds() }` | `concurrency:` |
| Test results | `junit 'target/surefire-reports/*.xml'` (trend on the job page) | upload the XML; a reporting action draws it |
| Keep files | `archiveArtifacts`, `stash` | `actions/upload-artifact`, `actions/cache` |
| Reuse | shared libraries (lesson 12) | reusable workflows, composite actions |
| Triggers | webhooks, `triggers { cron(...) }`, upstream jobs | `on: push`, `pull_request`, `schedule`, `workflow_run` |

**Trade-offs:**
- Jenkins runs anywhere you install it and has plugins for almost everything, but you run and patch the
  server and its plugins yourself.
- GitHub Actions needs no server and lives next to the code, but it is tied to GitHub, and its hosted
  runners cost minutes; self-hosted runners bring back the maintenance.

Idea from the bookmarked amuthansakthivel/SeleniumAppiumTestsInGithubRunners and
DockerImageForTestAutomation; both files here are new.
