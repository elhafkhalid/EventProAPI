pipeline {
    agent any


    stages {
        stage('Checkout') {
            steps {
                checkout scm
                //test
            }
        }



        stage('Build & Test') {
            steps {
                sh 'chmod +x mvnw'
                sh './mvnw clean test'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh './mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:sonar'
                }
            }
        }
    }

    post {
        always {
            junit '**/target/surefire-reports/*.xml'
            recordCoverage(tools: [[parser: 'JACOCO', pattern: '**/target/site/jacoco/jacoco.xml']])
            echo 'Pipeline terminé. Allez voir SonarQube pour le Quality Gate !'
        }
    }
}