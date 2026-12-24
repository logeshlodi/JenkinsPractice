# 04 When conditions

**Shows:** `when` with `environment`, `expression`, `triggeredBy`, `changelog`, `allOf`,
`anyOf`, `not` and `beforeAgent`.

**Run it:** job `lessons/04-when-conditions`.

**Look for:** skipped stages are grey in the Stage View and the log says
`Stage "Only for production" skipped due to when conditional`.

**Try this:** change `DEPLOY_TARGET` to `production` and see which stages swap.

**Common mistakes:**
- `when { branch 'main' }` only works in multibranch jobs, where Jenkins sets `BRANCH_NAME`.
  In a plain pipeline job it is always false.
- A `when` without `beforeAgent true` on a stage with its own agent waits for that agent
  first, even if the stage is then skipped.
