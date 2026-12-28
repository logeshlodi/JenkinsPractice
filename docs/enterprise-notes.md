# Enterprise notes

What each part of this repository looks like on a Jenkins shared by many teams. The local
Jenkins keeps things simple on purpose; this page says where a real setup differs.

## Declarative pipelines in the repository (`Jenkinsfile`, lessons 01 to 10)

- **Why enterprises use it:** the build is code, reviewed in pull requests and versioned with
  the application. Jenkins checks the structure before it runs.
- **When not to use it:** logic that does not fit the structure (dynamic stage lists,
  complex loops). Put that in a shared library instead of a large `script` block.
- **Advantages:** readable, checked early, restart from a stage, `post` and `when` built in.
- **Disadvantages:** less freedom than scripted; Groovy sandbox limits in `script` blocks.
- **Scalability:** fine for thousands of jobs; the controller's load comes from how many
  builds run at once and how much they log, not from the syntax.
- **Maintainability:** keep each Jenkinsfile short; shared stages belong in a library.
- **Performance:** every step is a round trip to the controller. Prefer one `sh` with five
  commands over five `sh` steps in a loop.
- **Security:** pipeline code from a repository runs in the Groovy sandbox; anyone who can
  push can change the build, so protect the branches Jenkins builds from.

## Agents instead of the built-in node

The local Jenkins builds on its own built-in node (`numExecutors: 2` in `casc.yaml`).

- **On a shared Jenkins:** set the built-in node's executors to 0 and run builds on agents:
  permanent agents with labels (`agent { label 'linux && java21' }`), Docker agents
  (`agent { docker { image 'eclipse-temurin:21' } }`) or Kubernetes pods (Kubernetes plugin).
- **Why:** a build on the controller can read `JENKINS_HOME`, including every credential,
  and a heavy build slows the UI for everyone.
- **Docker agents (lesson 13):** they need the Docker socket inside the Jenkins container,
  which gives that container root access to the host. That is a poor default, so the lesson
  runs only with the extra `docker-compose.docker-agents.yml`, on a Jenkins only you can reach.
  On a shared Jenkins, run Docker builds on dedicated agents or use Kubernetes pod agents.

## Configuration as Code (`jenkins/casc.yaml`) and Job DSL

- **Why:** the whole Jenkins is rebuilt from files in minutes; every change is reviewed;
  test and production Jenkins differ only in variables.
- **When not:** a one-person Jenkins that never changes gains little.
- **Disadvantages:** settings made in the UI are overwritten on the next reload, which
  surprises people; not every plugin supports JCasC fully.
- **Security:** keep secrets out of the YAML (`${VARIABLE}`), and load them from the
  environment, files mounted by Kubernetes, or a vault plugin.
- **Job DSL vs multibranch:** this repository writes each job out. Teams usually use
  *organization folders* or *multibranch* jobs instead, which find repositories and
  branches by themselves and build pull requests; Job DSL then creates only those folders.

## Plugins (`jenkins/plugins.txt`)

- This repository lets `jenkins-plugin-cli` pick the newest compatible version of each
  plugin and records the result in CI (`jenkins-plugins.txt` in the `jenkins-logs` artifact).
- **On a shared Jenkins:** pin every plugin (`git:5.11.1`), update them on purpose in a pull
  request, and test the new image before it reaches production. Fewer plugins mean fewer
  upgrades and fewer security advisories.

## Credentials (lesson 06)

- **Scope them:** folder-level credentials for one team, not global credentials for all.
- **External secrets:** HashiCorp Vault, AWS Secrets Manager or Azure Key Vault plugins keep
  secrets out of Jenkins entirely and allow rotation.
- **Short-lived over long-lived:** cloud access through OIDC or instance roles where the
  platform supports it, instead of stored keys.

## Shared libraries (lesson 12)

- **Why:** one fix reaches every pipeline; teams build the same way.
- **When not:** a single repository with one pipeline; the indirection costs more than it saves.
- **Version them:** tags and `@Library('lib@v2.3.0')`; break changes only in a new major version.
- **Test them:** unit tests with JenkinsPipelineUnit for `vars/` and `src/`.
- **Security:** global libraries run outside the sandbox. Restrict who can push to them.

## Running Jenkins itself

- **Backups:** `JENKINS_HOME` holds jobs, build history and credentials; back it up, or treat
  Jenkins as disposable and rebuild it from JCasC and Job DSL, keeping only what history you need.
- **Disk:** `buildDiscarder` on every job; artifacts in an artifact repository.
- **Upgrades:** LTS line, a staging Jenkins built from the same image, then production.
- **Access:** single sign-on (LDAP, SAML, OIDC) and role- or folder-based permissions instead
  of local users; the local admin user in `casc.yaml` is for this learning setup only.
- **Network:** Jenkins behind HTTPS; agents connect inbound over WebSocket or SSH.

## Jenkins compared with GitHub Actions

This repository uses both: GitHub Actions runs the Maven build and starts a Jenkins to test
the pipelines.

| | Jenkins | GitHub Actions |
|---|---|---|
| Hosting | Self-hosted | Hosted runners, or self-hosted |
| Pipeline code | Groovy (`Jenkinsfile`) | YAML (`.github/workflows/*.yml`) |
| Reuse | Shared libraries, plugins | Reusable workflows, actions |
| Strength | Any SCM, deep customisation, long-lived on-premises setups | Tight GitHub integration, no server to run |
| Cost of running it | You maintain controller, agents, plugins | Mostly minutes and runner cost |
