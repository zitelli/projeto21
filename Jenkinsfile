pipeline {
    agent any

    environment {
        IMAGE_NAME = 'stress-app'
        CONTAINER_NAME = 'stress-app-prod'
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build Maven') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }

        stage('Build Docker Image') {
            steps {
                sh "docker build -t ${IMAGE_NAME}:${env.BUILD_ID} ."
            }
        }

        stage('Deploy') {
            steps {
                sh "docker stop ${CONTAINER_NAME} || true"
                sh "docker rm ${CONTAINER_NAME} || true"
                sh "docker run -d --name ${CONTAINER_NAME} -p 8081:8080 ${IMAGE_NAME}:${env.BUILD_ID}"
            }
        }

    }

    post {
        always {
            sh 'docker image prune -f'
        }
    }
}