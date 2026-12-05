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
                bat 'mvn verify -Denvironment=jenkins'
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

                        echo 'Serenity Reports Extracted'
                        echo 'Cleaning Up Automation Container'
                        bat 'docker rm %CONTAINER_NAME%-%BUILD_NUMBER%'
                    }
                }
            }
        }
    }
}