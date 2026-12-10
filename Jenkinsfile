pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
    }

    stages {
        stage('Run tests') {
            steps {
                bat 'mvn -B -Dheadless=true -Dbrowser=chrome clean test'
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/**/*.xml',
                  allowEmptyResults: true

            script {
                if (fileExists('target/allure-results')) {
                    allure includeProperties: false,
                           jdk: '',
                           results: [[path: 'target/allure-results']]
                } else {
                    echo 'No Allure results were generated.'
                }
            }

            archiveArtifacts artifacts: 'target/cucumber-reports/**,target/allure-results/**',
                             allowEmptyArchive: true
        }
    }
}
