pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        skipDefaultCheckout()
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10', artifactNumToKeepStr: '3'))
        timeout(time: 50, unit: 'MINUTES')
    }

    parameters {
        booleanParam(name: 'RUN_SONAR', defaultValue: false, description: 'Run SonarQube analysis and enforce the Quality Gate.')
        booleanParam(name: 'PUSH_IMAGES', defaultValue: false, description: 'Push the images to Docker Hub.')
        string(name: 'DOCKERHUB_NAMESPACE', defaultValue: '', description: 'Docker Hub namespace for backend and frontend images.', trim: true)
        booleanParam(name: 'DEPLOY_COMPOSE', defaultValue: true, description: 'Run and smoke-test the three services with Docker Compose.')
        booleanParam(name: 'DEPLOY_KUBERNETES', defaultValue: false, description: 'Deploy to the Minikube cluster for the Jenkins account.')
    }

    environment {
        DEVOPS_ENV_FILE = '/var/lib/jenkins/devops/runtime.env'
    }

    stages {
        stage('Checkout') {
            steps {
                script {
                    def source = checkout scm
                    if (params.PUSH_IMAGES && !(params.DOCKERHUB_NAMESPACE ==~ /[a-z0-9]+(?:[-_][a-z0-9]+)*/)) {
                        error('Enter your Docker Hub namespace before publishing.')
                    }
                    def prefix = params.PUSH_IMAGES ? "${params.DOCKERHUB_NAMESPACE}/" : 'devops-'
                    def tag = "${env.BUILD_NUMBER}-${source.GIT_COMMIT.take(8)}"
                    env.BACKEND_IMAGE = "${prefix}backend:${tag}"
                    env.FRONTEND_IMAGE = "${prefix}frontend:${tag}"
                    env.PUBLISHED = params.PUSH_IMAGES.toString()
                }
            }
        }

        stage('Compile') {
            steps {
                dir('backend') {
                    sh 'mvn -B -ntp clean compile'
                }
            }
        }

        stage('Test') {
            steps {
                dir('backend') {
                    sh 'mvn -B -ntp test'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('SonarQube') {
            when { expression { params.RUN_SONAR } }
            steps {
                dir('backend') {
                    withSonarQubeEnv(installationName: 'SonarQube', credentialsId: 'devops-sonar-token') {
                        sh 'mvn -B -ntp org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar -Dsonar.projectKey=devops-backend'
                    }
                }
            }
        }

        stage('Quality Gate') {
            when { expression { params.RUN_SONAR } }
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                dir('backend') {
                    sh 'mvn -B -ntp package -DskipTests'
                }
                archiveArtifacts artifacts: 'backend/target/backend-*.jar,backend/target/site/jacoco/jacoco.xml', fingerprint: true
            }
        }

        stage('Build Images') {
            steps {
                sh '''
                    docker build -t "$BACKEND_IMAGE" backend
                    docker build -t "$FRONTEND_IMAGE" frontend
                    mkdir -p artifacts/frontend
                    container=$(docker create "$FRONTEND_IMAGE")
                    trap 'docker rm "$container" >/dev/null' EXIT
                    docker cp "$container:/usr/share/nginx/html/." artifacts/frontend/
                '''
                archiveArtifacts artifacts: 'artifacts/frontend/**', fingerprint: true
            }
        }

        stage('Push Docker Hub') {
            when { expression { params.PUSH_IMAGES } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DOCKERHUB_USER', passwordVariable: 'DOCKERHUB_TOKEN')]) {
                    sh '''
                        set +x
                        DOCKER_CONFIG=$(mktemp -d)
                        export DOCKER_CONFIG
                        trap 'rm -rf "$DOCKER_CONFIG"' EXIT
                        printf '%s' "$DOCKERHUB_TOKEN" | docker login --username "$DOCKERHUB_USER" --password-stdin
                        docker push "$BACKEND_IMAGE"
                        docker push "$FRONTEND_IMAGE"
                    '''
                }
            }
        }

        stage('Deploy Compose') {
            when { expression { params.DEPLOY_COMPOSE } }
            steps {
                sh '''
                    docker compose --env-file "$DEVOPS_ENV_FILE" up -d --wait --wait-timeout 240
                    docker compose --env-file "$DEVOPS_ENV_FILE" ps
                    curl -fsS --retry 5 --retry-all-errors http://127.0.0.1:8082/api/entreprise/all
                '''
            }
        }

        stage('Deploy Minikube') {
            when { expression { params.DEPLOY_KUBERNETES } }
            steps {
                sh 'PATH="$HOME/.local/bin:$PATH" bash ci/deploy-kubernetes.sh'
            }
        }
    }
}
