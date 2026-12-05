pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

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
                bat 'docker network inspect swaglabs-network'
                bat 'curl.exe --fail --silent --show-error --max-time 30 --output NUL "%BASE_URL%"'
                echo 'System Health Check Passed'
            }
        }

        stage('Build') {
            steps {
                echo 'Building Automation Framework'
                bat 'mvn clean compile'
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
                echo 'Deploying Automation Framework to Docker'
                bat 'docker run --network swaglabs-network --name %CONTAINER_NAME%-%BUILD_NUMBER% %DOCKER_IMAGE% mvn clean verify -Denvironment=docker'
            }

            post {
                always {
                    script {
                        echo 'Extracting Serenity Reports'
                        bat 'if not exist target\\site\\serenity mkdir target\\site\\serenity'

                        def reportStatus = bat(
                                returnStatus: true,
                                script: 'docker cp %CONTAINER_NAME%-%BUILD_NUMBER%:/app/target/site/serenity/. target/site/serenity'
                        )
                        if (reportStatus != 0) {
                            error('Failed to extract Serenity reports. Container retained for investigation.')
                        }
                        if (!fileExists('target/site/serenity/index.html')) {
                            error('Serenity HTML report is missing. Container retained for investigation.')
                        }

                        echo 'Serenity Reports Extracted'

                        // Automatic container cleanup disabled
                        // echo 'Cleaning Up Automation Container'
                        // bat 'docker rm %CONTAINER_NAME%-%BUILD_NUMBER%'

                        echo 'Automation Container Retained'
                        bat 'docker ps -a --filter "name=%CONTAINER_NAME%-%BUILD_NUMBER%"'
                    }
                }
            }
        }
    }

    post {
        always {
            echo 'Archiving Serenity Reports'

            archiveArtifacts(
                    artifacts: 'target/site/serenity/**',
                    allowEmptyArchive: true
            )
        }

        success {
            echo 'Pipeline Completed Successfully'
        }

        failure {
            echo 'Pipeline Failed - Check Console Output'
        }
    }
}