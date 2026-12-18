
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    environment {
        QT_DESKTOP = '/opt/Qt/6.12.1/gcc_64'
        PROJECT_DIR = '2026_Qt/2026_07_Jul_Qt/yantraSthiti'
        BUILD_DIR = 'build/jenkins-desktop'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out YantraSthiti source code'
                checkout scm
            }
        }

        stage('Verify Toolchain') {
            steps {
                sh '''
                    echo "===== JENKINS TOOLCHAIN ====="
                    java -version
                    cmake --version
                    ninja --version
                    "$QT_DESKTOP/bin/qmake" -query QT_VERSION
                '''
            }
        }

        stage('Configure Desktop') {
            steps {
                dir("${PROJECT_DIR}") {
                    sh '''
                        "$QT_DESKTOP/bin/qt-cmake" \
                            -S . \
                            -B "$WORKSPACE/$PROJECT_DIR/$BUILD_DIR" \
                            -G Ninja \
                            -DCMAKE_BUILD_TYPE=Debug \
                            -DCMAKE_PREFIX_PATH="$QT_DESKTOP"
                    '''
                }
            }
        }

        stage('Build Desktop') {
            steps {
                dir("${PROJECT_DIR}") {
                    sh '''
                        cmake --build "$WORKSPACE/$PROJECT_DIR/$BUILD_DIR" \
                            --parallel 2
                    '''
                }
            }
        }

        stage('Archive Desktop') {
            steps {
                archiveArtifacts(
                    artifacts: "${PROJECT_DIR}/${BUILD_DIR}/YantraSthiti",
                    fingerprint: true
                )
            }
        }
    }

    post {
        success {
            echo 'YantraSthiti Desktop build completed successfully!'
        }

        failure {
            echo 'YantraSthiti pipeline failed. Check Console Output.'
        }

        always {
            echo 'Jenkins pipeline execution finished.'
        }
    }
}
