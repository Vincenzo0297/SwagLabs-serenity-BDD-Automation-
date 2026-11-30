pipeline {
    agent any

    tools {
        maven 'MyMavenInstallation'
    }

    stages {
        stage('Build') {
            steps {
                bat 'mvn compile'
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
            echo 'Automation Test Failed'
        }
    }
}