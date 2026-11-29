pipeline {
    agent any

    tools {
        maven 'MyMavenInstallation'
    }

    stages {
        stage('Run Automation Test') {
            steps {
                bat 'mvn clean verify'
            }
        }
    }

    post {
        success {
            echo 'Automation Test Passed'
        }

        failure {
            echo 'Automation Test Failed'
        }
    }
}