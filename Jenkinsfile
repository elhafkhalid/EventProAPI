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
               junit '**/target/surefire-reports/*.xml'
               // C'est la nouvelle commande pour afficher le rapport de couverture
               recordCoverage(tools: [[parser: 'JACOCO', pattern: '**/target/site/jacoco/jacoco.xml']], sourceCodeRetention: 'EVERY_BUILD', sourceDirectories: [[path: '**/src/main/java']])
               echo 'Pipeline terminé.'
           }
       }
}