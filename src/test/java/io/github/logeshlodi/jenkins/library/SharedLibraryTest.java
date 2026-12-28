package io.github.logeshlodi.jenkins.library;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import groovy.lang.GroovyClassLoader;
import groovy.lang.GroovyObject;
import java.io.File;
import java.io.Serializable;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Lesson 15: tests for shared-library/, which run in seconds and need no Jenkins. */
@DisplayName("Lesson 15: the shared library")
class SharedLibraryTest {

    private static final String REPORT = "junit {testResults=target/surefire-reports/TEST-*.xml, allowEmptyResults=true}";

    private final FakeJenkins jenkins = new FakeJenkins();

    @Test
    void greetUsesTheNameOrADefault() throws Exception {
        jenkins.run("greet", Map.of("name", "Asha"));
        jenkins.run("greet", Map.of());

        assertThat(jenkins.calls).satisfiesExactly(
                first -> assertThat(first).startsWith("echo Hello, Asha!"),
                second -> assertThat(second).startsWith("echo Hello, Jenkins learner!"));
    }

    @Test
    void mavenBuildRunsMavenAndThenPublishesTheTests() throws Exception {
        jenkins.run("mavenBuild", Map.of("goals", "test"));

        assertThat(jenkins.calls).containsExactly("withEnv [MAVEN_ARGS=-B -ntp]", "sh ./mvnw test", REPORT);
    }

    @Test
    @DisplayName("a failed build still publishes its tests, and stays failed")
    void aFailedBuildStillPublishesItsTests() {
        jenkins.breakCommand("./mvnw verify");

        assertThatIllegalStateException().isThrownBy(() -> jenkins.run("mavenBuild", Map.of()));
        assertThat(jenkins.calls).endsWith("sh ./mvnw verify", REPORT);
    }

    @Test
    void publishingCanBeSwitchedOff() throws Exception {
        jenkins.run("mavenBuild", Map.of("publishTests", false));

        assertThat(jenkins.calls).noneMatch(call -> call.startsWith("junit"));
    }

    @Test
    void buildInfoLeavesTheFolderOutOfTheLabel() throws Exception {
        try (GroovyClassLoader loader = new GroovyClassLoader()) {
            Class<?> type = loader.parseClass(new File("shared-library/src/io/github/logeshlodi/jenkins/BuildInfo.groovy"));
            GroovyObject info = (GroovyObject) type.getConstructor(String.class, String.class)
                    .newInstance("lessons/12-shared-library", "7");

            assertThat(info.invokeMethod("releaseLabel", null)).hasToString("12-shared-library-build-7");
            assertThat(info).isInstanceOf(Serializable.class); // Jenkins saves variables between steps
        }
    }
}
