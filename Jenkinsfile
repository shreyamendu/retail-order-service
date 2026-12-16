pipeline {
 
    agent any
 
    environment {
 
        // =========================================
        // GITHUB CONFIGURATION
        // =========================================
 
        GIT_REPO = 'https://github.com/shreyamendu/retail-order-service'
 
        GIT_BRANCH = 'main'
 
        GIT_CREDENTIALS = 'github-credentials'
 
 
        // =========================================
        // APPLICATION CONFIGURATION
        // =========================================
 
        APP_NAME = 'retail-order-service'
 
        APP_VERSION = '1.0.0-SNAPSHOT'
 
 
        // =========================================
        // MAVEN CONFIGURATION
        // =========================================
 
        MAVEN_COMMAND = 'mvn'
 
        JUNIT_REPORT = '**/target/surefire-reports/TEST-*.xml'
 
        JAR_FILE = 'target/*.jar'
 
 
        // =========================================
        // SONARCLOUD CONFIGURATION
        // =========================================

        SONAR_SERVER = 'SonarCloud'
     
        SONAR_URL = 'https://sonarcloud.io/'
 
        SONAR_PROJECT_KEY = 'shreyamendu_retail-order-service'
 
        SONAR_ORGANIZATION_KEY = 'shreyamendu'
 
 
        // =========================================
        // JFROG CONFIGURATION
        // =========================================
 
        JFROG_URL = 'http://18.61.72.141:8082/ui/packages'
 
        JFROG_SNAPSHOT_REPO = 'libs-snapshot-local'
 
        JFROG_RELEASE_REPO = 'libs-release-local'
 
        MAVEN_SETTINGS = 'jfrog-maven-settings'
 
    }
 
   
 
    stages {
 
        // =========================================
        // STAGE 1: GITHUB CHECKOUT
        // =========================================
 
        stage('Git Checkout') {
 
            steps {
 
                echo "Checking out ${GIT_BRANCH} from GitHub"
 
                git branch: "${GIT_BRANCH}",
                    credentialsId: "${GIT_CREDENTIALS}",
                    url: "${GIT_REPO}"
 
            }
        }
 
 
       
 
        // =========================================
        // STAGE 3: MAVEN BUILD + JUNIT + JACOCO
        // =========================================
 
        stage('Maven Build and JUnit Tests') {
 
            steps {
 
                echo 'Building application and running JUnit tests'
 
                sh '''
                    $MAVEN_COMMAND -B -ntp clean verify
                '''
 
            }
 
            post {
 
                always {
 
                    junit testResults: "${JUNIT_REPORT}",
                          allowEmptyResults: false
 
                }
            }
        }
 
 
        // =========================================
        // STAGE 4: SONARCLOUD ANALYSIS
        // =========================================
 
        stage('SonarCloud Analysis') {
 
            steps {
 
                echo 'Running SonarCloud analysis'
 
                withSonarQubeEnv('SonarQubeServer') {
 
                    sh '''
                        $MAVEN_COMMAND -B -ntp \
                        sonar:sonar \
                        -Dsonar.projectKey="$SONAR_PROJECT_KEY" \
                        -Dsonar.organization="$SONAR_ORGANIZATION_KEY"
                    '''
 
                }
            }
        }
 
 
        // =========================================
        // STAGE 5: QUALITY GATE
        // =========================================
 
        stage('SonarCloud Quality Gate') {
 
            steps {
 
                timeout(time: 10, unit: 'MINUTES') {
 
                    waitForQualityGate abortPipeline: true
 
                }
            }
        }
 
 
        // =========================================
        // STAGE 6: VERIFY JAR
        // =========================================
 
        stage('Verify JAR Artifact') {
 
            steps {
 
                echo 'Verifying Maven generated JAR'
 
                sh '''
                    ls -lh target/*.jar
                '''
 
            }
        }
 
 
        // =========================================
        // STAGE 7: DEPLOY TO JFROG
        // =========================================
 
        stage('Deploy to JFrog Artifactory') {
 
            steps {
 
                echo 'Deploying Maven artifact to JFrog'
 
                configFileProvider([
                    configFile(
                        fileId: 'jfrog-maven-settings',
                        variable: 'MAVEN_SETTINGS_FILE'
                    )
                ]) {
 
                    sh '''
                        $MAVEN_COMMAND -B -ntp deploy \
                        -DskipTests \
                        -s "$MAVEN_SETTINGS_FILE"
                    '''
 
                }
            }
        }
 
    }
 
 
    // =========================================
    // POST BUILD ACTIONS
    // =========================================
 
    post {
 
        success {
 
            echo 'CI PIPELINE SUCCESSFUL'
 
            echo 'Application deployed to JFrog Artifactory'
 
        }
 
        failure {
 
            echo 'CI PIPELINE FAILED'
 
            echo 'Check console output for the failed stage'
 
        }
 
        unstable {
 
            echo 'JUnit tests or another stage marked the build unstable'
 
        }
 
        always {
 
            archiveArtifacts artifacts: "${JAR_FILE}",
                             allowEmptyArchive: true,
                             fingerprint: true
 
        }
 
    }
 
}
