# 01 Hello world

**Shows:** the three blocks every declarative pipeline needs: `pipeline`, `agent`, `stages`.

**Run it:** job `lessons/01-hello-world`, or `jenkins/run-job.sh lessons/01-hello-world`.

**Look for:** one green box called *Hello* in the Stage View, and `Hello, Jenkins!` in the
console output. Before the stage, the log shows Jenkins checking out the repository: a
declarative pipeline from SCM checks out the code by itself.

**Try this:** add a second stage. Misspell `steps` as `step` and build again: Jenkins
rejects the file before anything runs, with the line number. That early check is the main
reason to prefer declarative over scripted pipelines.

**Common mistakes:** putting `echo` directly in `stage` (it must be inside `steps`), and
forgetting `agent`.
