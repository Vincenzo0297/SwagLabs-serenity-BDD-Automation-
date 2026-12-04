pipeline {
    agent any

    tools {
        maven 'MyMavenInstallation'
    }

    environment {
        BASE_URL = 'https://www.saucedemo.com/'
        DOCKER_IMAGE = 'swaglabs-automation:1.0'
        CONTAINER_NAME = 'swaglabs-automation-container'

        PATH = "C:\\Users\\vince\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin;${env.PATH}"
    }

    stages {

        stage('System Health Check') {
            steps {
                echo 'Starting System Health Check'

                bat 'java -version'

                bat 'mvn -version'

                bat 'where docker'

                bat 'docker --version'

                bat 'docker info'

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
                bat 'whoami'

                bat 'echo %USERPROFILE%'

                bat 'mvn verify -Dheadless.mode=true "-Dwebdriver.chrome.binary=C:/Program Files/BraveSoftware/Brave-Browser/Application/brave.exe"'
            }
        }

        stage('Build Docker Image') {
            steps {
                echo 'Building Docker Image'

                bat 'docker build -t %DOCKER_IMAGE% .'

                bat 'docker images'
            }
        }

        stage('Deploy to Docker') {
            steps {
                echo 'Deploying to Docker'

                bat 'docker run --rm --name %CONTAINER_NAME% %DOCKER_IMAGE% mvn -version'

                echo 'Docker Container Verification Passed'
            }
        }
    }

    post {

        always {
            archiveArtifacts artifacts: 'target/site/serenity/**',
                    allowEmptyArchive: true
        }

        success {
            echo 'Pipeline Completed Successfully'
        }

        failure {
            echo 'Pipeline Failed - Check Console Output'
        }
    }
}