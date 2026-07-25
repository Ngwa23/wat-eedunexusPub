// Jenkinsfile — build, analyze, containerize and deploy WAT-EEduNexus.
//
// Required Jenkins configuration before this pipeline can run end to end:
//   - Tools: a JDK 21 install named "jdk21", a Maven install named "maven3" (Manage Jenkins > Tools)
//   - A SonarQube server configured under Manage Jenkins > System, named to match SONARQUBE_ENV below
//   - Credentials (Manage Jenkins > Credentials), referenced by id below:
//       NEXUS_CREDENTIALS_ID    - username/password with deploy rights to the Nexus repos in pom.xml
//       DOCKER_REGISTRY_CREDS   - username/password for DOCKER_REGISTRY (skip the whole registry
//                                 login/push stage by leaving DOCKER_REGISTRY empty for a local-only build)
//       KUBECONFIG_CREDS        - "Secret file" credential holding a kubeconfig with deploy rights
//                                 to KUBE_NAMESPACE (skip by leaving KUBE_NAMESPACE empty)
pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'maven3'
    }

    environment {
        SONARQUBE_ENV        = 'sonarqube'
        NEXUS_CREDENTIALS_ID = 'nexus-credentials'
        DOCKER_REGISTRY       = ''               // e.g. 'registry.example.com' — leave blank to build locally only
        DOCKER_REGISTRY_CREDS = 'docker-registry-credentials'
        KUBE_NAMESPACE        = ''               // e.g. 'wat-eedunexus' — leave blank to skip the deploy stage
        KUBECONFIG_CREDS      = 'kubeconfig-credentials'
        IMAGE_NAME            = 'wat-eedunexus'
        IMAGE_TAG             = "${env.BUILD_NUMBER}"
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B -DskipTests clean package'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv(SONARQUBE_ENV) {
                    sh 'mvn -B sonar:sonar'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Publish to Nexus') {
            // pom.xml's <distributionManagement> already points at the right Nexus URLs under
            // the nexus-releases/nexus-snapshots ids — deploy just needs matching <server> credentials.
            // settings-nexus.xml references ${env.NEXUS_USER}/${env.NEXUS_PASS} literally (single-quoted
            // Groovy string, no interpolation) so Maven resolves them from the process environment at
            // runtime — the actual secret values never pass through Groovy string interpolation.
            steps {
                withCredentials([usernamePassword(credentialsId: env.NEXUS_CREDENTIALS_ID,
                                                   usernameVariable: 'NEXUS_USER', passwordVariable: 'NEXUS_PASS')]) {
                    writeFile file: 'settings-nexus.xml', text: '''
                        <settings>
                          <servers>
                            <server><id>nexus-releases</id><username>${env.NEXUS_USER}</username><password>${env.NEXUS_PASS}</password></server>
                            <server><id>nexus-snapshots</id><username>${env.NEXUS_USER}</username><password>${env.NEXUS_PASS}</password></server>
                          </servers>
                        </settings>
                    '''
                    sh 'mvn -B -s settings-nexus.xml -DskipTests deploy'
                }
            }
            post {
                always { sh 'rm -f settings-nexus.xml' }
            }
        }

        stage('Docker Build') {
            steps {
                script {
                    def image = env.DOCKER_REGISTRY?.trim() ? "${env.DOCKER_REGISTRY}/${env.IMAGE_NAME}" : env.IMAGE_NAME
                    sh "docker build -t ${image}:${env.IMAGE_TAG} -t ${image}:latest ."
                }
            }
        }

        stage('Docker Push') {
            when { expression { return env.DOCKER_REGISTRY?.trim() } }
            steps {
                withCredentials([usernamePassword(credentialsId: env.DOCKER_REGISTRY_CREDS,
                                                   usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')]) {
                    sh '''
                        echo "$REG_PASS" | docker login "$DOCKER_REGISTRY" -u "$REG_USER" --password-stdin
                        docker push ${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}
                        docker push ${DOCKER_REGISTRY}/${IMAGE_NAME}:latest
                    '''
                }
            }
        }

        stage('Deploy to Kubernetes') {
            when { expression { return env.KUBE_NAMESPACE?.trim() } }
            steps {
                withCredentials([file(credentialsId: env.KUBECONFIG_CREDS, variable: 'KUBECONFIG')]) {
                    script {
                        def image = env.DOCKER_REGISTRY?.trim() ? "${env.DOCKER_REGISTRY}/${env.IMAGE_NAME}" : env.IMAGE_NAME
                        sh """
                            kubectl -n ${env.KUBE_NAMESPACE} set image deployment/wat-eedunexus wat-eedunexus=${image}:${env.IMAGE_TAG} --record || \
                            kubectl -n ${env.KUBE_NAMESPACE} apply -f k8s/deployment-service.yml -f k8s/ingress.yml
                            kubectl -n ${env.KUBE_NAMESPACE} rollout status deployment/wat-eedunexus --timeout=180s
                        """
                    }
                }
            }
        }
    }

    post {
        always {
            cleanWs()
        }
    }
}
