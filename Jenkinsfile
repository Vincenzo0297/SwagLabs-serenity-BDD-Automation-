pipeline {
    agent any

    tools {
        maven 'MyMavenInstallation'
    }

    stages {
        stage('Run Automation Test') {
            steps {
                bat 'mvn verify "-Dcucumber.features=src/test/resources/features/Swag Labs/SwagLabs_SU_TC_1.feature"'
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