# 05 Post conditions and error handling

**Shows:** `post` at stage and pipeline level with every condition, `catchError`, and
`try`/`catch`/`finally` in a `script` block.

**Run it:** job `lessons/05-post-and-error-handling`. The build ends SUCCESS although one
stage is red: that is `catchError` at work.

**Look for:** the red stage in the Stage View with a green build; which `post` lines print
on the first build (`success`, `always`, `cleanup`) and which never do.

**Try this:** change `buildResult: 'SUCCESS'` to `'UNSTABLE'` and the build turns yellow.
`warnError('message') { ... }` is a shorter way to get the same result.

**Common mistakes:**
- `catch (err)` that only logs hides real failures. Catch only what you can handle, and
  rethrow the rest with `throw err`.
- `cleanup` is the place for tidying up (`cleanWs()`), because it runs after notifications
  in `failure` or `success`.
