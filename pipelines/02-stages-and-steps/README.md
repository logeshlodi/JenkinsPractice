# 02 Stages and steps

**Shows:** `sh` (one line and many), `sh` with `returnStdout` and `returnStatus`, `script`
blocks, `writeFile`, `readFile`, `dir` and `isUnix()` for Linux and Windows agents.

**Run it:** job `lessons/02-stages-and-steps`.

**Look for:** four stages; the Java version captured into a variable; `ls -l` listing the
file that `writeFile` made.

**Try this:** change `test -f pom.xml` to a file that does not exist. The build stays green,
because `returnStatus` hands you the exit code instead of failing.

**Common mistakes:**
- Several `sh` lines in a row do not share a shell: `sh 'cd work'` followed by `sh 'ls'`
  lists the workspace, not `work`. Use one multi-line `sh` or `dir`.
- `script` blocks are an escape hatch for real logic. Long Groovy in a Jenkinsfile is hard to
  test; move it to a shared library (lesson 12).
