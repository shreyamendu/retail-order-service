pipeline {
    agent any

    environment {
        GIT_REPO = 'https://github.com/shreyamendu/retail-order-service'
        GIT_BRANCH = 'main'
        GIT_CREDENTIALS = 'github-credentials'
        MAVEN_COMMAND = 'mvn'
        JUNIT_REPORT = '**/target/surefire-reports/TEST-*.xml'
        JAR_FILE = 'target/*.jar'
        SONAR_PROJECT_KEY = 'shreyamendu_retail-order-service'
        SONAR_ORGANIZATION_KEY = 'shreyamendu'
    }

    stages {
        stage('Git Checkout') {
            steps {
                git branch: "${GIT_BRANCH}", credentialsId: "${GIT_CREDENTIALS}", url: "${GIT_REPO}"
            }
        }

        stage('Maven Build and JUnit Tests') {
            steps {
                sh '$MAVEN_COMMAND -B -ntp clean verify'
            }
            post {
                always {
                    junit testResults: "${JUNIT_REPORT}", allowEmptyResults: false
                }
            }
        }

        stage('SonarCloud Analysis') {
            steps {
                withSonarQubeEnv('SonarQubeServer') {
                    sh '''
                        $MAVEN_COMMAND -B -ntp sonar:sonar \
                            -Dsonar.projectKey="$SONAR_PROJECT_KEY" \
                            -Dsonar.organization="$SONAR_ORGANIZATION_KEY"
                    '''
                }
            }
        }

        stage('SonarCloud Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Verify JAR Artifact') {
            steps {
                sh 'ls -lh target/*.jar'
            }
        }

        stage('Deploy to JFrog Artifactory') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'Jfrogretail',
                    usernameVariable: 'JFROG_USER',
                    passwordVariable: 'JFROG_TOKEN'
                )]) {
                    sh '''
                        set +x
                        umask 077
                        SETTINGS_FILE=$(mktemp)
                        export SETTINGS_FILE
                        trap 'rm -f "$SETTINGS_FILE"' EXIT

                        python3 - <<'PY'
import os
import xml.etree.ElementTree as ET

settings = ET.Element('settings')
servers = ET.SubElement(settings, 'servers')
for server_id in ('jfrog-snapshot', 'jfrog-release'):
    server = ET.SubElement(servers, 'server')
    ET.SubElement(server, 'id').text = server_id
    ET.SubElement(server, 'username').text = os.environ['JFROG_USER']
    ET.SubElement(server, 'password').text = os.environ['JFROG_TOKEN']
ET.ElementTree(settings).write(os.environ['SETTINGS_FILE'], encoding='utf-8', xml_declaration=True)
PY
                        $MAVEN_COMMAND -B -ntp deploy -DskipTests -s "$SETTINGS_FILE"
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'CI PIPELINE SUCCESSFUL: Application deployed to JFrog Artifactory'
        }
        failure {
            echo 'CI PIPELINE FAILED: Check console output for the failed stage'
        }
        unstable {
            echo 'JUnit tests or another stage marked the build unstable'
        }
        always {
            archiveArtifacts artifacts: "${JAR_FILE}", allowEmptyArchive: true, fingerprint: true
        }
    }
}
