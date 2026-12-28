package io.github.logeshlodi.jenkins.library;

import groovy.lang.Binding;
import groovy.lang.Closure;
import groovy.lang.GroovyShell;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Runs a file from shared-library/vars without Jenkins.
 *
 * <p>Outside Jenkins, steps such as {@code sh} and {@code junit} do not exist. Here each one is a small fake that only
 * writes down its call, so a test can check which steps ran, in which order. The tool JenkinsPipelineUnit works in
 * the same way.
 */
final class FakeJenkins {

    /** Every step that ran, in order, for example {@code sh ./mvnw verify}. */
    final List<String> calls = new ArrayList<>();

    private final Binding steps = new Binding();
    private String brokenCommand;

    FakeJenkins() {
        step("echo", arguments -> null);
        step("junit", arguments -> null);
        step("sh", arguments -> {
            if (arguments[0].toString().equals(brokenCommand)) {
                throw new IllegalStateException("script returned exit code 1");
            }
            return null;
        });
        // withEnv(['A=b']) { ... } gets a block of steps as its last argument, and has to run it.
        step("withEnv", arguments -> ((Closure<?>) arguments[1]).call());
    }

    /** Makes one shell command fail, as a broken build does. */
    void breakCommand(String command) {
        brokenCommand = command;
    }

    /** Calls a step of the library, as {@code greet name: 'Asha'} does in a Jenkinsfile. */
    void run(String step, Map<String, ?> arguments) throws IOException {
        new GroovyShell(steps).parse(Path.of("shared-library/vars", step + ".groovy").toFile())
                .invokeMethod("call", new Object[] {arguments});
    }

    @FunctionalInterface
    private interface Step {
        Object run(Object... arguments);
    }

    private void step(String name, Step fake) {
        steps.setVariable(name, new RecordedStep(this, name, fake));
    }

    /** Groovy calls {@code doCall} when a script uses the step. */
    @SuppressWarnings("serial") // a Closure is Serializable, but this one never leaves the test
    static final class RecordedStep extends Closure<Object> {

        private final FakeJenkins jenkins;
        private final String name;
        private final Step fake;

        RecordedStep(FakeJenkins jenkins, String name, Step fake) {
            super(jenkins);
            this.jenkins = jenkins;
            this.name = name;
            this.fake = fake;
        }

        public Object doCall(Object... arguments) {
            jenkins.calls.add(name + " " + arguments[0]);
            return fake.run(arguments);
        }
    }
}
