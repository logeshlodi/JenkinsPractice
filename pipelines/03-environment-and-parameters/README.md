# 03 Environment and parameters

**Shows:** built-in variables (`JOB_NAME`, `BUILD_NUMBER`, `BUILD_URL`, `WORKSPACE`,
`GIT_COMMIT`), the `environment` block at pipeline and stage level, `withEnv`, and the three
common parameter types.

**Run it:** the first build registers the parameters and uses their defaults. After that the
job shows **Build with Parameters**. CI runs it twice: once with defaults, and once with
`GREETING=Hi TARGET=test VERBOSE=true`:

```bash
jenkins/run-job.sh lessons/03-environment-and-parameters SUCCESS GREETING=Hi TARGET=test VERBOSE=true
```

**Look for:** `Hello, dev!` on the first build and `Hi, test!` on the second; the *All
variables* stage is skipped unless `VERBOSE` is ticked.

**Common mistakes:**
- `'${params.GREETING}'` in single quotes is not interpolated by Groovy. Single quotes pass
  the text to the shell, which then needs a shell variable (`$GREETING`).
- Environment values are strings: `booleanParam` is the text `true` or `false` in the shell.
- Parameters declared in a Jenkinsfile appear only after the job has run once.
