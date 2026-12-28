# The local learning Jenkins: the official LTS image plus plugins and configuration as code.
# Built by docker compose (see docker-compose.yml at the repository root).

# Pin the exact LTS release, so every learner and CI run gets the same Jenkins.
# Dependabot opens a pull request when a newer image is out.
FROM jenkins/jenkins:2.580.3-lts-jdk21

# The repository is mounted at /repo and owned by another user than "jenkins".
# Git refuses to read a repository owned by someone else unless it is marked safe.
USER root
RUN git config --system --add safe.directory /repo \
 && git config --system --add safe.directory /repo/.git
# Lesson 13 (Docker agents): only the Docker command-line client, copied from Docker's official
# image. The engine stays on the host; docker-compose.docker-agents.yml connects the two.
COPY --from=docker:29.10.2-cli /usr/local/bin/docker /usr/local/bin/docker
USER jenkins

# - runSetupWizard=false: no unlock screen; casc.yaml creates the admin user instead.
# - ALLOW_LOCAL_CHECKOUT=true: lets jobs clone the mounted repository with a file:// URL.
#   The Git plugin blocks this by default for security. It is fine on a Jenkins only you
#   can reach (port bound to 127.0.0.1); never set it on a shared Jenkins.
ENV JAVA_OPTS="-Djenkins.install.runSetupWizard=false -Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true" \
    CASC_JENKINS_CONFIG=/usr/share/jenkins/ref/casc.yaml

COPY --chown=jenkins:jenkins plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt

COPY --chown=jenkins:jenkins casc.yaml /usr/share/jenkins/ref/casc.yaml

HEALTHCHECK --interval=5s --timeout=5s --start-period=30s --retries=60 \
  CMD curl -sf http://localhost:8080/login > /dev/null || exit 1
