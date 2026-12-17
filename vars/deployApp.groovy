def call(Map config = [:]) {
    pipeline {
        agent any

        environment {
            BRANCH_NAME    = "${config.branch ?: '*/main'}"
            GIT_CRED_ID    = "${config.gitCredentialsId ?: 'github-credentials'}"
            GIT_URL        = "${config.gitUrl}"
            DOCKER_IMAGE   = "${config.dockerImage}"
            IMAGE_TAG      = "${config.imageTag ?: 'latest'}"
            SERVER_USER    = "${config.serverUser ?: 'ubuntu'}"
            SERVER_IP      = "${config.serverIp}"
            CONTAINER_NAME = "${config.containerName}"
            PORT_MAPPING   = "${config.portMapping ?: '8080:8080'}"
        }

        stages {
            stage('Checkout') {
                steps {
                    checkout scmGit(
                        branches: [[name: "${BRANCH_NAME}"]],
                        extensions: [],
                        userRemoteConfigs: [[
                            credentialsId: "${GIT_CRED_ID}",
                            url: "${GIT_URL}"
                        ]]
                    )
                }
            }

            stage('Build and Push') {
                steps {
                    sh """
                        docker build -t ${DOCKER_IMAGE}:${IMAGE_TAG} .
                        docker push ${DOCKER_IMAGE}:${IMAGE_TAG}
                        docker rmi ${DOCKER_IMAGE}:${IMAGE_TAG}
                    """
                }
            }

            stage('Deploy') {
                steps {
                    sh """
                        ssh -o StrictHostKeyChecking=no ${SERVER_USER}@${SERVER_IP} '
                            docker pull ${DOCKER_IMAGE}:${IMAGE_TAG}
                            docker stop ${CONTAINER_NAME} || true
                            docker rm ${CONTAINER_NAME} || true
                            docker run -d --name ${CONTAINER_NAME} -p ${PORT_MAPPING} ${DOCKER_IMAGE}:${IMAGE_TAG}
                        '
                    """
                }
            }
        }
    }
}
