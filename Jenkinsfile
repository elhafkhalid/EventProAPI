pipeline {
    agent any

   
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test') {
            steps {
                // Utilisation de 'bat' pour Windows et 'mvnw.cmd'
                bat 'mvnw.cmd clean test'
            }
        }
    }

    post {
        always {
            echo 'Pipeline terminé.'
        }
    }
}