def call(Map config = [:]) {
    pipeline {
        agent any

        environment {
            APP_NAME = "${config.appName ?: 'my-app'}"
            IMAGE_TAG = "${config.imageTag ?: env.BUILD_NUMBER}"
            DOCKER_REPO = "${config.dockerRepo ?: 'username/repo'}"
        }

        stages {
            stage('Start Notification') {
                steps {
                    echo "Memulai proses build & deploy untuk ${APP_NAME}..."
                    // Contoh notifikasi webhook (opsional)
                    // sh """curl -H "Content-Type: application/json" -d '{"content": "Build ${APP_NAME} #${BUILD_NUMBER} dimulai"}' ${config.webhookUrl}"""
                }
            }

            stage('Build & Push Docker') {
                steps {
                    script {
                        echo "Building image ${DOCKER_REPO}:${IMAGE_TAG}"
                        sh "docker build -t ${DOCKER_REPO}:${IMAGE_TAG} ."
                        // sh "docker push ${DOCKER_REPO}:${IMAGE_TAG}"
                    }
                }
            }

            stage('Deploy') {
                when {
                    expression { return config.enableDeploy == true }
                }
                steps {
                    echo "Melakukan deploy ${APP_NAME} ke environment ${config.targetEnv ?: 'staging'}..."
                    // Tambahkan perintah deploy (ssh, kubectl, dll.) di sini
                }
            }
        }

        post {
            success {
                echo "SUCCESS: ${APP_NAME} berhasil di-build dan di-deploy!"
            }
            failure {
                echo "FAILURE: Proses untuk ${APP_NAME} gagal pada tahap tertentu."
            }
            always {
                cleanWs()
            }
        }
    }
}
