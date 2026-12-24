# 07 Parallel stages and matrix

**Shows:** `parallel` with `failFast`, and `matrix` with two `axes` and an `exclude`.

**Run it:** job `lessons/07-parallel-and-matrix`.

**Look for:** the three parallel stages finish in about 5 seconds together, not 15. The
matrix creates five cells; the log names each one, like `Matrix - PLATFORM = 'linux',
BROWSER = 'chrome'`.

**Enterprise note:** parallel branches on one agent share one workspace. Two branches that
both run `./mvnw` there will overwrite each other's `target/`. Give each branch its own
agent (`agent { label 'linux' }`) or its own folder with `dir`.

**Common mistakes:** nesting `parallel` inside `parallel` (not allowed in declarative), and
a matrix so large that it takes every executor and blocks other teams.
