# 06 Credentials

**Shows:** `credentials()` in `environment` for secret text and for a user name and password,
`withCredentials` with `usernamePassword`, and Jenkins masking secrets in the log.

**Where the secrets come from:** `jenkins/casc.yaml` creates `demo-api-token` and
`demo-user` from the `DEMO_API_TOKEN` and `DEMO_PASSWORD` environment variables, which
`docker-compose.yml` passes in (set your own in `.env`). Nothing secret is in the repository.

**Run it:** job `lessons/06-credentials`. CI sets a random token and fails if it ever
appears in the console log.

**Look for:** `****` where the token would be printed.

**Common mistakes:**
- Double quotes around a secret: `sh "curl -H 'Authorization: ${API_TOKEN}'"` lets Groovy
  put the secret into the command line, where other processes on the agent can see it.
  Jenkins warns: *A secret was passed to "sh" using Groovy String interpolation*. Use single
  quotes and let the shell expand it.
- Masking is a safety net, not protection: `echo $TOKEN | base64` prints it unmasked.
- Credentials in `environment` at pipeline level are visible to every stage. Prefer
  `withCredentials` around the one step that needs them.
