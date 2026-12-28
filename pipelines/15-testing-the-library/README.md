# 15 Testing the shared library

**Shows:** unit tests for the shared library of [lesson 12](../12-shared-library), and a pipeline that runs them
before it uses the library.

**Why:** many pipelines load one library. A small mistake in it breaks all of them, and without tests you find out by
pushing, waiting for a build and reading its log. These tests take seconds.

**Run it:**

- on your computer: `./mvnw test -Dtest=SharedLibraryTest`
- in Jenkins: job `lessons/15-testing-the-library`

**How it works:** a file in `vars/` is a Groovy script. Its steps (`sh`, `junit`, `withEnv`) exist only in Jenkins, so
[`FakeJenkins`](../../src/test/java/io/github/logeshlodi/jenkins/library/FakeJenkins.java) puts a fake in place of each
one. A fake only writes down its call. The test then reads that list:

```
withEnv [MAVEN_ARGS=-B -ntp]
sh ./mvnw test
junit {testResults=target/surefire-reports/TEST-*.xml, allowEmptyResults=true}
```

**What to test:** the default values, the order of the steps, and above all what happens when a step fails. Here a
failed Maven build must still publish its test report, and the build must stay failed.

**What these tests cannot see:** the Groovy sandbox, missing plugins, and values that Jenkins cannot save between steps.
Keep one short run in a real Jenkins for those, as the second stage does.

**In a real team:** use [JenkinsPipelineUnit](https://github.com/jenkinsci/JenkinsPipelineUnit). It has many steps
ready and can load whole Jenkinsfiles. Take it from Jenkins' own Maven repository
(`https://repo.jenkins-ci.org/releases/`): Maven Central only has an old version from 2017. This lesson uses a small
class of its own, so that you can see how such a tool works.

**Exercise:** change `finally` in `vars/mavenBuild.groovy` so that the report is published only after a good build, and
see which test fails. Then write `vars/notify.groovy` from the lesson 12 exercise, with its test first.
