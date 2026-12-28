# 13 Docker agents

**Shows:** `agent { docker { ... } }` per stage, `agent none` at the top, the workspace as a
dependency cache, `reuseNode` to share a workspace between stages, and why the Jenkins machine
then needs Docker and nothing else.

**Why teams do this:** the build image *is* the toolchain. A Jenkinsfile that says
`maven:3.10.3-eclipse-temurin-21` builds the same way on every agent and for every developer,
and upgrading Java is a one-line, reviewable change. No more "which JDK is installed on agent 7?".

**Run it:** this lesson needs Jenkins to reach a Docker engine, which the default
`docker-compose.yml` does not allow. Start Jenkins with the extra file:

```bash
# Linux: the group that owns the Docker socket, so the jenkins user may use it
export DOCKER_GID="$(stat -c %g /var/run/docker.sock)"
docker compose -f docker-compose.yml -f docker-compose.docker-agents.yml up -d --build --wait
```

Then run the job `lessons/13-docker-agents`. `jenkins/run-all-lessons.sh` runs it when
`DOCKER_AGENTS=true` is set; CI does both.

**How it works:** the Jenkins image contains only the Docker CLI. The extra compose file mounts
the host's Docker socket, so the containers a stage starts are siblings of the Jenkins container
("Docker outside of Docker"). The Docker Pipeline plugin sees that Jenkins itself runs in a
container and starts each stage container with `--volumes-from` it, so the stage sees the same
workspace files.

**Enterprise notes:**
- Access to the Docker socket is root access to that machine. Never mount it into a shared
  controller. Teams run Docker builds on dedicated agents, or use Kubernetes pod agents
  (one pod per build, no socket) or rootless engines.
- Pin images by tag (or digest) and let Dependabot or Renovate propose updates.
- Cache dependencies in a volume or a repository manager (Nexus, Artifactory), or every build
  downloads the internet.
- Pull from a registry you control: public registries rate-limit anonymous pulls.

**Try:** change the Maven image to Java 25 (`maven:3.10.3-eclipse-temurin-25`) and see the
build use it without touching Jenkins. Then add a stage that runs `python3 --version` in
`python:3.13-slim`.

Idea from the bookmarked Jenkins course by vdespa (Docker agents in a declarative pipeline);
written fresh for this repository.
