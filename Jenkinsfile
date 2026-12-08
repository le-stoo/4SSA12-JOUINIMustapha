// =====================================================================
//  Pipeline complet — Ateliers 4 + 5 réunis
//  Code -> Build -> Tests -> SonarQube -> Quality Gate -> .jar
//       -> images Docker -> docker compose up -> vérification
//  Job Jenkins : Pipeline-Complet (ce script est collé dans "Pipeline script")
// =====================================================================
pipeline {
    agent any

    options {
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
        GIT_URL        = 'https://github.com/le-stoo/4SSA12-JOUINIMustapha.git'
        GIT_BRANCH     = 'main'
        BACKEND_IMAGE  = 'gestion-projets-backend'
        FRONTEND_IMAGE = 'gestion-projets-frontend'
        IMAGE_TAG      = "1.0.${BUILD_NUMBER}"
    }

    stages {

        // ---------- 1. Récupérer le code ----------
        stage('GIT') {
            steps {
                git branch: "${GIT_BRANCH}", url: "${GIT_URL}"
                sh 'git log -1 --oneline'
                script {
                    // "docker compose" (v2) si dispo, sinon l'ancien "docker-compose"
                    env.COMPOSE = sh(returnStdout: true,
                        script: 'if docker compose version >/dev/null 2>&1; then echo "docker compose"; else echo "docker-compose"; fi').trim()
                }
            }
        }

        // ---------- 2. S'assurer que SonarQube tourne ----------
        stage('Démarrer SonarQube') {
            steps {
                sh '''
                    docker start sonarqube >/dev/null
                    echo "Attente de SonarQube..."
                    for i in $(seq 1 40); do
                        if curl -s http://localhost:9000/api/system/status | grep -q '"status":"UP"'; then
                            echo "SonarQube est prêt (http://localhost:9000)"; exit 0
                        fi
                        sleep 5
                    done
                    echo "SonarQube ne répond pas"; exit 1
                '''
            }
        }

        // ---------- 3. Compiler ----------
        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean compile'
                }
            }
        }

        // ---------- 4. Tests unitaires (+ couverture JaCoCo) ----------
        stage('Tests') {
            steps {
                dir('backend') {
                    sh 'mvn -B test'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        // ---------- 5. Analyse SonarQube ----------
        stage('SonarQube') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    dir('backend') {
                        sh 'mvn -B sonar:sonar -Dsonar.host.url=$SONAR_HOST_URL -Dsonar.token=$SONAR_AUTH_TOKEN'
                    }
                }
            }
        }

        // ---------- 6. Quality Gate : on s'arrête si "Failed" ----------
        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        // ---------- 7. Créer le livrable (.jar) ----------
        stage('Package') {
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

        // ---------- 8. Construire les images Docker ----------
        stage('Build images Docker') {
            steps {
                sh '$COMPOSE build'
                sh 'docker tag $BACKEND_IMAGE:latest  $BACKEND_IMAGE:$IMAGE_TAG'
                sh 'docker tag $FRONTEND_IMAGE:latest $FRONTEND_IMAGE:$IMAGE_TAG'
                sh 'docker images | grep gestion-projets'
            }
        }

        // ---------- 9. Lancer l'application (MySQL -> backend -> frontend) ----------
        stage('Déploiement') {
            steps {
                sh '$COMPOSE up -d --remove-orphans'
                sh '$COMPOSE ps'
            }
        }

        // ---------- 10. Vérifier que tout répond ----------
        stage('Vérification') {
            steps {
                sh '''
                    for i in $(seq 1 36); do
                        if curl -fs http://localhost:8089/entreprise/all >/dev/null; then
                            echo "Backend OK  -> http://localhost:8089/entreprise/all"; break
                        fi
                        echo "  backend pas encore prêt ($i/36)"; sleep 5
                    done
                    curl -fs http://localhost:8089/entreprise/all >/dev/null
                    curl -fs http://localhost:4200/ | grep -q "app-root" && echo "Frontend OK -> http://localhost:4200"
                    curl -fs http://localhost:4200/entreprise/all >/dev/null && echo "Frontend -> Nginx -> Backend OK"
                    docker ps --format "table {{.Names}}\\t{{.Status}}\\t{{.Ports}}"
                '''
            }
        }

        // ---------- 11. (optionnel) Docker Hub ----------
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
                            docker push $DH_USER/$img:$IMAGE_TAG
                        done
                        docker logout
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Tout est OK : application -> http://localhost:4200 | SonarQube -> http://localhost:9000'
        }
        failure {
            sh '$COMPOSE logs --tail=50 || true'
        }
    }
}
