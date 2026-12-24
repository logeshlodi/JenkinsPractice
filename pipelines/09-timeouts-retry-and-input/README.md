# 09 Timeouts, retry and input

**Shows:** `timeout` for the build and for one step, `retry`, `waitUntil`,
and `input` with a timeout and the approver's name.

**Run it:** job `lessons/09-timeouts-retry-and-input`. To approve, open the running build
within 20 seconds and press **Deploy** (or hover the paused stage in the Stage View).

**Look for:** the retry stage logs a failure and then a pass; *Approval* waits, then skips
the deploy if nobody answers.

**Enterprise notes:**
- `retry` hides flaky steps. Use it for things outside your control (a network download),
  never to make flaky tests pass.
- An `input` step inside a stage with an agent holds that executor while it waits. In
  declarative, use the stage-level `input` directive, or ask outside any `agent` block.
- Restrict who may approve with `input(submitter: 'release-managers', ...)`.
