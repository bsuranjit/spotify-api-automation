pipeline {
    agent any

    // JDK and Maven installations configured in Jenkins (Manage Jenkins → Tools).
    // These names must match the names given there.
    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    // A local Jenkins can't receive GitHub webhooks, so it checks GitHub for new commits every 5 minutes.
    triggers {
        pollSCM('H/5 * * * *')
    }

    options {
        timeout(time: 15, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    // Secrets come from the Jenkins credentials store and are masked in the build log.
    environment {
        CLIENT_ID     = credentials('spotify-client-id')
        CLIENT_SECRET = credentials('spotify-client-secret')
        REFRESH_TOKEN = credentials('spotify-refresh-token')
        USER_ID       = credentials('spotify-user-id')
    }

    stages {
        stage('Compile') {
            steps {
                script {
                    runMaven('mvn -B clean test-compile')
                }
            }
        }
        stage('Test') {
            steps {
                script {
                    runMaven('mvn -B test')
                }
            }
        }
    }

    post {
        always {
            // Test results appear in Jenkins' "Test Result" page and trend chart.
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
            // Raw Allure results are kept with each build for download.
            archiveArtifacts artifacts: 'target/allure-results/**', allowEmptyArchive: true
        }
    }
}

// Runs a command with "sh" on Linux/Mac agents and "bat" on Windows agents.
def runMaven(String command) {
    if (isUnix()) {
        sh command
    } else {
        bat command
    }
}