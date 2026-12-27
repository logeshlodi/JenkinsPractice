package io.github.logeshlodi.jenkins

/**
 * A plain class in the library's src/ folder. Pipelines save their state between steps,
 * so classes they keep in variables must be Serializable.
 */
class BuildInfo implements Serializable {

    private static final long serialVersionUID = 1L

    final String jobName
    final String buildNumber

    BuildInfo(String jobName, String buildNumber) {
        this.jobName = jobName
        this.buildNumber = buildNumber
    }

    /** "12-shared-library-build-7" from "lessons/12-shared-library" and build 7. */
    String releaseLabel() {
        String shortName = jobName.tokenize('/').last()
        return "${shortName}-build-${buildNumber}"
    }
}
