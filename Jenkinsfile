// The pipeline Jenkins runs for this repository ("Pipeline script from SCM").
//
// Declarative syntax: a fixed structure (pipeline > agent > stages > stage > steps) that
// Jenkins checks before the build starts, so a typo fails in seconds, not halfway through.
// The numbered lessons in pipelines/ explain each block one at a time.
//
// It needs these plugins (all in jenkins/plugins.txt): workflow-aggregator (Pipeline),
// git, junit, timestamper and ws-cleanup.

pipeline {
    // Run on any machine (agent) that has a free executor. The local Jenkins in Docker
    // builds on its own built-in node; a real team would use dedicated agents.
    agent any

    options {
        buildDiscarder(logRotator(numToKeepStr: '20'))   // keep the disk from filling up
        timeout(time: 15, unit: 'MINUTES')               // a stuck build fails instead of hanging
        disableConcurrentBuilds()                        // one build at a time per branch
        timestamps()                                     // a time on every console line
    }

    triggers {
        // Ask the repository for new commits about every 15 minutes (H spreads the load).
        // With a GitHub repository, a webhook is better: GitHub tells Jenkins about a push
        // at once, and Jenkins does not have to ask.
        pollSCM('H/15 * * * *')
    }

    environment {
        // Maven 3.9+ reads MAVEN_ARGS, so every ./mvnw call below gets these flags:
        // batch mode (no colours or prompts) and no download progress in the log.
        MAVEN_ARGS = '-B -ntp'
    }

    stages {
        stage('Build') {
            steps {
                // The Maven wrapper downloads the Maven version the project pins, so the
                // agent needs only a JDK.
                sh './mvnw compile'
            }
        }

        stage('Test') {
            steps {
                // verify runs the tests, measures coverage and packages the jar.
                sh './mvnw verify'
            }
            post {
                always {
                    // Turn the JUnit XML into the build's Test Result page and trend chart.
                    // It runs even when tests fail, which is when the report matters most.
                    junit 'target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Archive') {
            steps {
                // Keep the jar with the build. The fingerprint lets Jenkins trace which
                // build made a given jar file.
                archiveArtifacts artifacts: 'target/learn-jenkins-pipelines.jar', fingerprint: true
            }
        }

        stage('Run') {
            steps {
                sh 'java -jar target/learn-jenkins-pipelines.jar'
            }
        }
    }

    post {
        success {
            echo 'Build, tests and run passed.'
        }
        failure {
            echo 'The build failed. Open the stage that is red, then its log.'
        }
        cleanup {
            // Delete the workspace after the build, so the next one starts clean.
            cleanWs()
        }
    }
}
