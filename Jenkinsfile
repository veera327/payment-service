
pipeline {

    agent any

    stages {

        stage('Checkout') {
            steps {
                echo 'Payment Service source code checked out'
            }
        }

        stage('Build and Test') {
            steps {
                dir('.') {
                    withCredentials([usernamePassword(
                        credentialsId: 'payment-db-credentials',
                        usernameVariable: 'DB_USERNAME',
                        passwordVariable: 'DB_PASSWORD'
                    )]) {
                        withEnv([
                            'DB_URL=jdbc:mysql://host.docker.internal:3306/payment_db'
                        ]) {
                            sh 'chmod +x mvnw'
                            sh './mvnw clean package'
                        }
                    }
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t payment-service:latest .'
            }
        }

        stage('Deploy') {
            when {
                branch 'main'
            }
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'payment-db-credentials',
                    usernameVariable: 'DB_USERNAME',
                    passwordVariable: 'DB_PASSWORD'
                )]) {
                    sh '''
                        docker rm -f payment-container || true

                        docker run -d \
                          --name payment-container \
                          --restart unless-stopped \
                          -p 8081:8081 \
                          -e DB_URL=jdbc:mysql://host.docker.internal:3306/payment_db \
                          -e DB_USERNAME="$DB_USERNAME" \
                          -e DB_PASSWORD="$DB_PASSWORD" \
                          payment-service:latest
                    '''
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/*.xml'
        }
    }
}
