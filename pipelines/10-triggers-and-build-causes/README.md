# 10 Triggers and build causes

**Shows:** `pollSCM` and `cron` triggers with the `H` hash, `quietPeriod`,
`currentBuild.getBuildCauses()` and `currentBuild.changeSets`.

**Run it:** job `lessons/10-triggers-and-build-causes`. The triggers take effect after the
first build, because Jenkins only learns about them by running the Jenkinsfile. Then commit
anything in this folder and wait for the poll, or press **Build Now** to see a user cause.

**Look for:** `Cause: Started by user admin`, and the commits since the last build.

**Polling or webhooks?** Polling is simple and works behind a firewall, but every job asks
Git again and again, and builds start minutes late. A webhook lets GitHub or GitLab tell
Jenkins about a push at once. Teams use webhooks with multibranch jobs, and keep polling
only where Jenkins cannot be reached from the Git server.

**Common mistakes:** `cron('*/5 * * * *')` without `H` (every job fires at the same second),
and expecting triggers to work before the job has run once.
