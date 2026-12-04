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
                bat 'mvnw.cmd clean test'
            }
        }
    }

    post {
        always {
            // C'est ici qu'on demande à Jenkins de récupérer les rapports JaCoCo
            junit '**/target/surefire-reports/*.xml'
            jacoco execPattern: '**/target/jacoco.exec', classPattern: '**/target/classes', sourcePattern: '**/src/main/java'

            echo 'Pipeline terminé.'
        }
    }
}