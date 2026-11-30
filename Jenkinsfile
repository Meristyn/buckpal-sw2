import groovy.json.JsonOutput

def runGradle(String tasks) {
    if (isUnix()) {
        sh "chmod +x gradlew && ./gradlew --no-daemon ${tasks}"
    } else {
        bat ".\\gradlew.bat --no-daemon ${tasks}"
    }
}

def runCmd(String unixCmd, String winCmd = unixCmd) {
    if (isUnix()) {
        sh unixCmd
    } else {
        bat winCmd
    }
}

def runCmdStatus(String unixCmd, String winCmd = unixCmd) {
    if (isUnix()) {
        return sh(script: unixCmd, returnStatus: true)
    } else {
        return bat(script: winCmd, returnStatus: true)
    }
}

def notifyGitHubIssue(String buildStatus) {
    try {
        withCredentials([string(credentialsId: 'github-token', variable: 'GITHUB_TOKEN')]) {
            def issueTitle = "[CI] Fallo en pipeline: ${env.JOB_NAME}"
            def failedStage = env.LAST_STAGE ?: 'Desconocida'
            def branchInfo = env.BRANCH_NAME ?: env.GIT_BRANCH ?: 'N/A'
            def details = """### Fallo detectado en Jenkins CI/CD
- **Job:** `${env.JOB_NAME}`
- **Build:** `#${env.BUILD_NUMBER}`
- **Estado:** `${buildStatus}`
- **Rama:** `${branchInfo}`
- **Etapa afectada:** `${failedStage}`
- **URL de la build:** ${env.BUILD_URL}
"""

            def issuesFile = 'build/tmp-github-issues.json'
            def payloadFile = 'build/tmp-github-payload.json'

            try {
                withEnv(["GH_LIST_URL=https://api.github.com/repos/${env.GITHUB_REPO}/issues?state=open&labels=Correcciones&per_page=100"]) {
                    runCmd(
                        'mkdir -p build && curl -sS -H "Authorization: Bearer $GITHUB_TOKEN" -H "Accept: application/vnd.github+json" "$GH_LIST_URL" -o build/tmp-github-issues.json',
                        'if not exist build mkdir build && curl -sS -H "Authorization: Bearer %GITHUB_TOKEN%" -H "Accept: application/vnd.github+json" "%GH_LIST_URL%" -o build\\tmp-github-issues.json'
                    )
                }

                def existingNumber = null
                def issues = readJSON(file: issuesFile)
                if (issues instanceof List) {
                    def match = issues.find { it instanceof Map && !it.pull_request && it.title == issueTitle }
                    if (match) {
                        existingNumber = match.number
                    }
                }

                if (existingNumber) {
                    echo "Ya existe un issue abierto (#${existingNumber}) con el titulo '${issueTitle}'; se agrega comentario..."
                    writeFile(file: payloadFile, encoding: 'UTF-8', text: JsonOutput.toJson([body: details]))
                    withEnv(["GH_POST_URL=https://api.github.com/repos/${env.GITHUB_REPO}/issues/${existingNumber}/comments"]) {
                        runCmd(
                            'curl -sS -X POST -H "Authorization: Bearer $GITHUB_TOKEN" -H "Accept: application/vnd.github+json" -H "Content-Type: application/json" --data-binary @build/tmp-github-payload.json "$GH_POST_URL" > /dev/null',
                            'curl -sS -X POST -H "Authorization: Bearer %GITHUB_TOKEN%" -H "Accept: application/vnd.github+json" -H "Content-Type: application/json" --data-binary @build\\tmp-github-payload.json "%GH_POST_URL%" > NUL'
                        )
                    }
                } else {
                    echo "Creando nuevo issue en GitHub (${env.GITHUB_REPO}) con etiqueta Correcciones..."
                    writeFile(file: payloadFile, encoding: 'UTF-8', text: JsonOutput.toJson([
                        title : issueTitle,
                        body  : details,
                        labels: ['Correcciones']
                    ]))
                    withEnv(["GH_POST_URL=https://api.github.com/repos/${env.GITHUB_REPO}/issues"]) {
                        runCmd(
                            'curl -sS -X POST -H "Authorization: Bearer $GITHUB_TOKEN" -H "Accept: application/vnd.github+json" -H "Content-Type: application/json" --data-binary @build/tmp-github-payload.json "$GH_POST_URL" > /dev/null',
                            'curl -sS -X POST -H "Authorization: Bearer %GITHUB_TOKEN%" -H "Accept: application/vnd.github+json" -H "Content-Type: application/json" --data-binary @build\\tmp-github-payload.json "%GH_POST_URL%" > NUL'
                        )
                    }
                }
            } finally {
                runCmdStatus(
                    'rm -f build/tmp-github-issues.json build/tmp-github-payload.json',
                    'del /f /q build\\tmp-github-issues.json build\\tmp-github-payload.json 2>NUL || exit /b 0'
                )
            }
        }
    } catch (Exception e) {
        echo "Se omite gestion de issue en GitHub (credencial 'github-token' faltante, plugin Pipeline Utility Steps ausente o error de red): ${e.message}"
    }
}

def notifySlack(String buildStatus) {
    try {
        withCredentials([string(credentialsId: 'slack-webhook', variable: 'SLACK_WEBHOOK_URL')]) {
            def failedStage = env.LAST_STAGE ?: 'N/A'
            def branchInfo = env.BRANCH_NAME ?: env.GIT_BRANCH ?: 'N/A'
            def icon = buildStatus == 'SUCCESS' ? ':white_check_mark:' : (buildStatus == 'UNSTABLE' ? ':warning:' : ':x:')
            def text = "${icon} *BuckPal CI/CD* — Estado: *${buildStatus}* | Job: `${env.JOB_NAME}` `#${env.BUILD_NUMBER}` | Rama: `${branchInfo}` | Ultima etapa: `${failedStage}` | <${env.BUILD_URL}|Ver build>"
            def payloadFile = 'build/tmp-slack-payload.json'

            try {
                writeFile(file: payloadFile, encoding: 'UTF-8', text: JsonOutput.toJson([text: text]))
                runCmd(
                    'curl -sS -X POST -H "Content-Type: application/json" --data-binary @build/tmp-slack-payload.json "$SLACK_WEBHOOK_URL" > /dev/null',
                    'curl -sS -X POST -H "Content-Type: application/json" --data-binary @build\\tmp-slack-payload.json "%SLACK_WEBHOOK_URL%" > NUL'
                )
            } finally {
                runCmdStatus(
                    'rm -f build/tmp-slack-payload.json',
                    'del /f /q build\\tmp-slack-payload.json 2>NUL || exit /b 0'
                )
            }
        }
    } catch (Exception e) {
        echo "Se omite notificacion a Slack (credencial 'slack-webhook' faltante o error de red): ${e.message}"
    }
}

pipeline {
    agent any

    tools {
        jdk 'JDK17'
    }

    triggers {
        githubPush()
        // Respaldo cuando Jenkins corre en red local y no es accesible desde los webhooks de GitHub
        pollSCM('H/2 * * * *')
    }

    environment {
        IMAGE_NAME     = 'buckpal-sw2'
        TEST_CONTAINER = "buckpal-test-${env.BUILD_NUMBER}"
        TEST_PORT      = '8082'
        DEPLOY_PORT    = '8081'
        GITHUB_REPO    = 'Meristyn/buckpal-sw2'
    }

    parameters {
        booleanParam(
            name: 'RUN_SELENIUM',
            defaultValue: true,
            description: 'Ejecutar pruebas E2E de caja negra con Selenium (requiere Chrome/Chromium en el agente).'
        )
        booleanParam(
            name: 'RUN_API_TESTS',
            defaultValue: true,
            description: 'Ejecutar pruebas de API (Gradle apiTest) contra la instancia efimera de prueba.'
        )
        booleanParam(
            name: 'RUN_PERFORMANCE',
            defaultValue: true,
            description: 'Ejecutar pruebas de rendimiento con Apache JMeter (TestBuckpalWeb.jmx).'
        )
        booleanParam(
            name: 'RUN_SECURITY',
            defaultValue: true,
            description: 'Ejecutar analisis de seguridad dinamico con OWASP ZAP.'
        )
        booleanParam(
            name: 'RUN_DOCKER_DEPLOY',
            defaultValue: true,
            description: 'Desplegar el contenedor de la aplicacion con Docker Compose al finalizar en verde.'
        )
        string(
            name: 'JMETER_HOME',
            defaultValue: '',
            description: 'Ruta opcional a la instalacion local de Apache JMeter; si esta vacia o no existe, usa justb4/jmeter en Docker.'
        )
    }

    options {
        timestamps()
        skipDefaultCheckout(true)
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 30, unit: 'MINUTES')
    }

    stages {

        stage('Checkout') {
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                echo 'Obteniendo codigo del repositorio...'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                echo 'Compilando codigo fuente y pruebas...'
                runGradle('clean compileJava compileTestJava')
            }
        }

        stage('Unit & Integration Tests') {
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                echo 'Ejecutando pruebas unitarias, de arquitectura, integracion y sistema...'
                runGradle('test jacocoTestReport')
            }
        }

        stage('E2E Selenium Tests') {
            when {
                expression { params.RUN_SELENIUM }
            }
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                echo 'Ejecutando pruebas E2E de caja negra con Selenium...'
                runGradle('blackboxTest jacocoTestReport')
            }
        }

        stage('SonarQube Analysis') {
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
                    echo 'Ejecutando analisis de calidad y cobertura con SonarQube...'
                    script {
                        if (isUnix()) {
                            withSonarQubeEnv('SonarQube') {
                                runGradle('sonar')
                            }
                        } else {
                            withEnv([
                                "JAVA_HOME=C:\\Program Files\\Eclipse Adoptium\\jdk-21.0.13.10002-hotspot",
                                "PATH+JDK21=C:\\Program Files\\Eclipse Adoptium\\jdk-21.0.13.10002-hotspot\\bin"
                            ]) {
                                withSonarQubeEnv('SonarQube') {
                                    runGradle('sonar')
                                }
                            }
                        }
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE', catchInterruptions: true) {
                    timeout(time: 2, unit: 'MINUTES') {
                        script {
                            def qg = waitForQualityGate(abortPipeline: false)
                            echo "Estado del Quality Gate de SonarQube: ${qg.status}"
                        }
                    }
                }
            }
        }

        stage('Package') {
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                echo 'Empaquetando artefacto Spring Boot (bootJar)...'
                runGradle('bootJar')
            }
        }

        stage('Docker Build') {
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                echo "Construyendo imagen Docker ${env.IMAGE_NAME}:${env.BUILD_NUMBER}..."
                runCmd("docker build -t ${env.IMAGE_NAME}:${env.BUILD_NUMBER} -t ${env.IMAGE_NAME}:latest .")
            }
        }

        stage('Start Test Instance') {
            when {
                expression { params.RUN_API_TESTS || params.RUN_PERFORMANCE || params.RUN_SECURITY }
            }
            steps {
                script {
                    env.LAST_STAGE = env.STAGE_NAME
                    echo "Iniciando instancia efimera ${env.TEST_CONTAINER} en puerto ${env.TEST_PORT} (perfil demo)..."
                    runCmdStatus(
                        "docker rm -f ${env.TEST_CONTAINER} 2>/dev/null || true",
                        "docker rm -f ${env.TEST_CONTAINER} 2>NUL || exit /b 0"
                    )
                    runCmd(
                        "docker run -d --name ${env.TEST_CONTAINER} -p ${env.TEST_PORT}:8080 -e SPRING_PROFILES_ACTIVE=demo ${env.IMAGE_NAME}:${env.BUILD_NUMBER}"
                    )
                    echo "Esperando a que http://localhost:${env.TEST_PORT}/v3/api-docs responda HTTP 200..."
                    try {
                        timeout(time: 90, unit: 'SECONDS') {
                            waitUntil(initialRecurrencePeriod: 2000) {
                                def status = runCmdStatus(
                                    "curl -sf http://localhost:${env.TEST_PORT}/v3/api-docs > /dev/null",
                                    "curl -sf http://localhost:${env.TEST_PORT}/v3/api-docs > NUL"
                                )
                                return status == 0
                            }
                        }
                    } catch (err) {
                        echo 'La instancia de prueba no respondio a tiempo. Ultimos logs del contenedor:'
                        runCmdStatus("docker logs ${env.TEST_CONTAINER}")
                        throw err
                    }
                }
            }
        }

        stage('API Tests') {
            when {
                expression { params.RUN_API_TESTS }
            }
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                echo "Ejecutando pruebas de API contra http://localhost:${env.TEST_PORT}..."
                runGradle("apiTest -Dapi.baseUrl=http://localhost:${env.TEST_PORT}")
            }
        }

        stage('Performance (JMeter)') {
            when {
                expression { params.RUN_PERFORMANCE }
            }
            steps {
                script {
                    env.LAST_STAGE = env.STAGE_NAME
                    echo 'Preparando directorio de reportes de JMeter...'
                    runCmd(
                        'rm -rf build/reports/jmeter && mkdir -p build/reports/jmeter',
                        'if exist build\\reports\\jmeter rmdir /s /q build\\reports\\jmeter && mkdir build\\reports\\jmeter'
                    )

                    def localJmeter = null
                    def configuredHome = params.JMETER_HOME?.trim()
                    if (configuredHome) {
                        def candidate = isUnix() ? "${configuredHome}/bin/jmeter" : "${configuredHome}\\bin\\jmeter.bat"
                        if (fileExists(candidate)) {
                            localJmeter = candidate
                        }
                    } else {
                        def pathCheck = runCmdStatus('command -v jmeter >/dev/null 2>&1', 'where jmeter >NUL 2>&1')
                        if (pathCheck == 0) {
                            localJmeter = 'jmeter'
                        }
                    }

                    if (localJmeter) {
                        echo "Ejecutando JMeter local (${localJmeter}) contra localhost:${env.TEST_PORT}..."
                        runCmd(
                            "\"${localJmeter}\" -n -t TestBuckpalWeb.jmx -Jhost=localhost -Jport=${env.TEST_PORT} -l build/reports/jmeter/results.jtl -j build/reports/jmeter/jmeter.log -e -o build/reports/jmeter/dashboard",
                            "\"${localJmeter}\" -n -t TestBuckpalWeb.jmx -Jhost=localhost -Jport=${env.TEST_PORT} -l build\\reports\\jmeter\\results.jtl -j build\\reports\\jmeter\\jmeter.log -e -o build\\reports\\jmeter\\dashboard"
                        )
                    } else {
                        echo 'JMeter local no disponible; ejecutando con contenedor justb4/jmeter...'
                        def addHost = isUnix() ? '--add-host=host.docker.internal:host-gateway' : ''
                        runCmd(
                            "docker run --rm ${addHost} -v \"${env.WORKSPACE}:/tests\" justb4/jmeter -n -t /tests/TestBuckpalWeb.jmx -Jhost=host.docker.internal -Jport=${env.TEST_PORT} -l /tests/build/reports/jmeter/results.jtl -j /tests/build/reports/jmeter/jmeter.log -e -o /tests/build/reports/jmeter/dashboard",
                            "docker run --rm -v \"${env.WORKSPACE}:/tests\" justb4/jmeter -n -t /tests/TestBuckpalWeb.jmx -Jhost=host.docker.internal -Jport=${env.TEST_PORT} -l /tests/build/reports/jmeter/results.jtl -j /tests/build/reports/jmeter/jmeter.log -e -o /tests/build/reports/jmeter/dashboard"
                        )
                    }

                    try {
                        publishHTML(target: [
                            allowMissing: true,
                            alwaysLinkToLastBuild: true,
                            keepAll: true,
                            reportDir: 'build/reports/jmeter/dashboard',
                            reportFiles: 'index.html',
                            reportName: 'JMeter Performance Report'
                        ])
                    } catch (NoSuchMethodError ignored) {
                        echo 'Plugin "HTML Publisher" no instalado en Jenkins; el dashboard de JMeter queda archivado como artefacto.'
                    }
                }
            }
        }

        stage('Security (OWASP ZAP)') {
            when {
                expression { params.RUN_SECURITY }
            }
            steps {
                script {
                    env.LAST_STAGE = env.STAGE_NAME
                    echo 'Preparando directorio de reportes de OWASP ZAP...'
                    runCmd(
                        'rm -rf build/reports/zap && mkdir -p build/reports/zap && chmod 777 build/reports/zap',
                        'if exist build\\reports\\zap rmdir /s /q build\\reports\\zap && mkdir build\\reports\\zap'
                    )

                    def targetUrl = "http://host.docker.internal:${env.TEST_PORT}"
                    def zapWorkDir = isUnix() ? "${env.WORKSPACE}/build/reports/zap" : "${env.WORKSPACE}\\build\\reports\\zap"
                    def addHost = isUnix() ? '--add-host=host.docker.internal:host-gateway' : ''

                    echo "Ejecutando OWASP ZAP Baseline Scan contra ${targetUrl}..."
                    def baselineExit = runCmdStatus(
                        "docker run --rm ${addHost} -v \"${zapWorkDir}:/zap/wrk:rw\" ghcr.io/zaproxy/zaproxy:stable zap-baseline.py -t ${targetUrl} -r zap-baseline-report.html -I",
                        "docker run --rm -v \"${zapWorkDir}:/zap/wrk:rw\" ghcr.io/zaproxy/zaproxy:stable zap-baseline.py -t ${targetUrl} -r zap-baseline-report.html -I"
                    )
                    echo "OWASP ZAP Baseline exit code: ${baselineExit}"

                    echo "Ejecutando OWASP ZAP API Scan contra ${targetUrl}/v3/api-docs..."
                    def apiScanExit = runCmdStatus(
                        "docker run --rm ${addHost} -v \"${zapWorkDir}:/zap/wrk:rw\" ghcr.io/zaproxy/zaproxy:stable zap-api-scan.py -t ${targetUrl}/v3/api-docs -f openapi -O ${targetUrl} -r zap-api-report.html -I",
                        "docker run --rm -v \"${zapWorkDir}:/zap/wrk:rw\" ghcr.io/zaproxy/zaproxy:stable zap-api-scan.py -t ${targetUrl}/v3/api-docs -f openapi -O ${targetUrl} -r zap-api-report.html -I"
                    )
                    echo "OWASP ZAP API Scan exit code: ${apiScanExit}"

                    if (baselineExit == 1 || apiScanExit == 1 || baselineExit > 2 || apiScanExit > 2) {
                        unstable("OWASP ZAP reporto hallazgos criticos o error de ejecucion (baseline=${baselineExit}, api=${apiScanExit}).")
                    }

                    try {
                        publishHTML(target: [
                            allowMissing: true,
                            alwaysLinkToLastBuild: true,
                            keepAll: true,
                            reportDir: 'build/reports/zap',
                            reportFiles: 'zap-baseline-report.html,zap-api-report.html',
                            reportName: 'OWASP ZAP Security Report'
                        ])
                    } catch (NoSuchMethodError ignored) {
                        echo 'Plugin "HTML Publisher" no instalado en Jenkins; los reportes ZAP quedan archivados como artefactos.'
                    }
                }
            }
        }

        stage('Deploy') {
            when {
                expression {
                    params.RUN_DOCKER_DEPLOY && (
                        !env.BRANCH_NAME || env.BRANCH_NAME == 'development' || env.BRANCH_NAME == 'main'
                    )
                }
            }
            steps {
                script { env.LAST_STAGE = env.STAGE_NAME }
                echo "Desplegando ${env.IMAGE_NAME}:${env.BUILD_NUMBER} en puerto ${env.DEPLOY_PORT} con Docker Compose (--no-build)..."
                runCmd(
                    "IMAGE_TAG=${env.BUILD_NUMBER} APP_PORT=${env.DEPLOY_PORT} docker compose up -d --no-build --force-recreate",
                    "set IMAGE_TAG=${env.BUILD_NUMBER}&& set APP_PORT=${env.DEPLOY_PORT}&& docker compose up -d --no-build --force-recreate"
                )
            }
        }
    }

    post {
        always {
            script {
                echo "Deteniendo y limpiando instancia efimera ${env.TEST_CONTAINER}..."
                runCmdStatus(
                    "docker rm -f ${env.TEST_CONTAINER} 2>/dev/null || true",
                    "docker rm -f ${env.TEST_CONTAINER} 2>NUL || exit /b 0"
                )
            }
            junit allowEmptyResults: true, testResults: '**/build/test-results/**/*.xml'
            script {
                try {
                    recordCoverage(
                        tools: [[parser: 'JACOCO', pattern: 'build/reports/jacoco/test/jacocoTestReport.xml']]
                    )
                } catch (NoSuchMethodError ignored) {
                    echo 'Plugin "Coverage" no instalado en Jenkins; se omite la publicacion grafica de JaCoCo.'
                }
            }
            archiveArtifacts artifacts: 'build/libs/*.jar, build/reports/jmeter/**, build/reports/zap/**', fingerprint: true, allowEmptyArchive: true
        }

        success {
            echo 'Pipeline ejecutado correctamente.'
            script {
                notifySlack('SUCCESS')
            }
        }

        unstable {
            echo 'Pipeline finalizado con advertencias. Revisar resultados de pruebas o Quality Gate.'
            script {
                notifyGitHubIssue('UNSTABLE')
                notifySlack('UNSTABLE')
            }
        }

        failure {
            echo 'Error en el pipeline. Revisar los resultados.'
            script {
                notifyGitHubIssue('FAILURE')
                notifySlack('FAILURE')
            }
        }
    }
}
