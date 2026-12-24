// A team-wide Maven build step: mavenBuild goals: 'verify'
// Every repository that calls it gets the same flags and the same test report handling.
def call(Map config = [:]) {
    String goals = config.goals ?: 'verify'
    boolean publishTests = config.containsKey('publishTests') ? config.publishTests : true

    withEnv(['MAVEN_ARGS=-B -ntp']) {
        try {
            sh "./mvnw ${goals}"
        } finally {
            if (publishTests) {
                junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            }
        }
    }
}
