// =====================================================================
//  Atelier 4 — Docker & Livraison Continue
//  Pipeline : code -> tests -> .jar -> images Docker -> docker compose up
// =====================================================================
pipeline {
    agent any

    options {
        skipDefaultCheckout()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    tools {
        jdk   'JAVA_HOME'
        maven 'M2_HOME'
    }

    parameters {
        booleanParam(name: 'PUSH_DOCKERHUB', defaultValue: false,
                     description: 'Pousser les images sur Docker Hub (il faut le credential Jenkins "dockerhub-credentials")')
    }

    environment {
        BACKEND_IMAGE  = 'gestion-projets-backend'
        FRONTEND_IMAGE = 'gestion-projets-frontend'
        IMAGE_TAG      = "1.0.${BUILD_NUMBER}"
    }

    stages {

        stage('Récupération du code') {
            steps {
                checkout scm
                sh 'git log -1 --oneline'
                script {
                    // "docker compose" (v2) si dispo, sinon l'ancien "docker-compose"
                    env.COMPOSE = sh(returnStdout: true,
                        script: 'if docker compose version >/dev/null 2>&1; then echo "docker compose"; else echo "docker-compose"; fi').trim()
                }
                sh 'docker version --format "Docker {{.Server.Version}}" && $COMPOSE version'
            }
        }

        stage('Tests unitaires') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Création du livrable (.jar)') {
            steps {
                dir('backend') {
                    sh 'mvn -B package -DskipTests'
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
                }
            }
        }

        stage('Build des images Docker') {
            steps {
                sh '$COMPOSE build'
                sh 'docker tag $BACKEND_IMAGE:latest  $BACKEND_IMAGE:$IMAGE_TAG'
                sh 'docker tag $FRONTEND_IMAGE:latest $FRONTEND_IMAGE:$IMAGE_TAG'
                sh 'docker images | grep gestion-projets'
            }
        }

        stage('Déploiement (docker compose up)') {
            steps {
                sh '$COMPOSE up -d --remove-orphans'
                sh '$COMPOSE ps'
            }
        }

        stage('Vérification') {
            steps {
                sh '''
                    echo "Attente du backend (Spring Boot + MySQL)..."
                    for i in $(seq 1 36); do
                        if curl -fs http://localhost:8089/entreprise/all >/dev/null; then
                            echo "Backend OK  -> http://localhost:8089/entreprise/all"; break
                        fi
                        echo "  pas encore prêt ($i/36)"; sleep 5
                    done
                    curl -fs http://localhost:8089/entreprise/all
                    echo
                    curl -fs http://localhost:4200/ | grep -q "app-root" && echo "Frontend OK -> http://localhost:4200"
                    curl -fs http://localhost:4200/entreprise/all >/dev/null && echo "Frontend -> Nginx -> Backend OK"
                    docker ps --format "table {{.Names}}\\t{{.Status}}\\t{{.Ports}}"
                '''
            }
        }

        stage('Push Docker Hub') {
            when { expression { return params.PUSH_DOCKERHUB } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        for img in $BACKEND_IMAGE $FRONTEND_IMAGE; do
                            docker tag $img:latest $DH_USER/$img:$IMAGE_TAG
                            docker tag $img:latest $DH_USER/$img:latest
                            docker push $DH_USER/$img:$IMAGE_TAG
                            docker push $DH_USER/$img:latest
                        done
                        docker logout
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Application en ligne : frontend http://localhost:4200  |  API http://localhost:8089'
        }
        failure {
            sh '$COMPOSE logs --tail=50 || true'
        }
    }
}
