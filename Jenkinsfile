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

        // NOUVELLE ÉTAPE : Analyse SonarQube
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    // On utilise le wrapper Maven pour lancer l'analyse
                    bat 'mvnw.cmd org.sonarsource.scanner.maven:sonar-maven-plugin:sonar'
                }
            }
        }

        // NOUVELLE ÉTAPE : Quality Gate (Vérification du seuil de qualité)
                      stage('Quality Gate') {
                          steps {
                              timeout(time: 10, unit: 'MINUTES') {
                                  waitForQualityGate abortPipeline: true
                              }
                          }
                      }
    }

    post {
        always {
            junit '**/target/surefire-reports/*.xml'
            recordCoverage(tools: [[parser: 'JACOCO', pattern: '**/target/site/jacoco/jacoco.xml']])
            echo 'Pipeline terminé.'
        }
    }
}