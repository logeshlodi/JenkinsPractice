# 12 Shared library

**Shows:** a global shared library with a custom step (`vars/greet.groovy`), a build step
that wraps Maven (`vars/mavenBuild.groovy`), a Groovy class (`src/io/github/logeshlodi/jenkins/BuildInfo.groovy`)
and a resource file (`resources/io/github/logeshlodi/jenkins/banner.txt`).

**Where it comes from:** `jenkins/casc.yaml` registers `shared-library/` in this repository
as the library `practice-library`, with `libraryPath`. A real team keeps the library in its
own repository and tags releases, then loads a fixed one: `@Library('practice-library@v1.4.0')`.

**Run it:** job `lessons/12-shared-library`.

**Layout of a library:**

```
shared-library/
├── vars/        one file per custom step; call() is the step
├── src/         Groovy classes, imported like Java
└── resources/   files for libraryResource
```

**Enterprise notes:**
- A global library configured by an administrator is *trusted*: it runs outside the Groovy
  sandbox. Only people allowed to administer Jenkins should be able to change it, so protect
  its repository with reviews.
- Version the library and pin the version in each Jenkinsfile, so a library change does not
  break every pipeline at once.
- Keep steps small and test the classes in `src/` with unit tests (for example
  JenkinsPipelineUnit).
