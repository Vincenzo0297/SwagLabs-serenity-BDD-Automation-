pipeline {
    agent any

    tools {
        maven 'MyMavenInstallation'
    }

    environment {
        BASE_URL = 'https://www.saucedemo.com/'
    }

    stages {

        stage('System Health Check') {
            steps {
                echo 'Starting System Health Check'

                bat 'java -version'

                bat 'mvn -version'

                bat 'curl.exe --fail --silent --show-error --max-time 30 --output NUL "%BASE_URL%"'

                echo 'System Health Check Passed'
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                bat 'mvn verify "-Dcucumber.features=src/test/resources/features/Swag Labs/SwagLabs_SU/SwagLabs_SU_TC1.feature"'
            }
        }
    }

    post {

        always {
            archiveArtifacts artifacts: 'target/site/serenity/**',
                    allowEmptyArchive: true
        }

        success {
            echo 'Automation Test Passed'
        }

        failure {
            echo 'Pipeline Failed - Check Console Output'
        }
    }
}