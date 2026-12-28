pipeline {
    agent any

    tools {
        maven 'MAVEN_3' // Maven installed via Global Tool Configuration
    }

    triggers {
        cron('''
             0 22 * * 1-5
            ''')
    }

    parameters {
        string(
            name: 'BRANCH',
            defaultValue: 'main',
            description: 'Git branch'
        )
        choice(
            name: 'TESTNG_SUITE',
            choices: ['testng.xml', 'testng-android.xml', 'testng-ios.xml'],
            description: 'TestNG suite file'
        )
        string(
            name: 'SCENARIO_TAG',
            defaultValue: '@sanity',
            description: 'Scenario Tag to be triggered'
        )
    }

    environment {
        SAUCE_USERNAME = credentials('sauce-username')
        SAUCE_ACCESS_KEY = credentials('sauce-access-key')
    }

    stages {
        stage('Git Checkout') {
            steps {
                git branch: "${params.BRANCH}",
                credentialsId: 'github-creds',
                url: 'https://github.com/automationworldindia/SwagLabsAppiumTests-Practise.git'
            }
        }

        stage('Run Appium Tests') {
            steps {
                catchError(buildResult: 'UNSTABLE', stageResult: 'FAILURE') {
                    sh """
                          mvn clean test \
                            -DsuiteXmlFile=${params.TESTNG_SUITE} \
                            -Dremote.username=${SAUCE_USERNAME} \
                            -Dremote.accessKey=${SAUCE_ACCESS_KEY} \
                            -Dcucumber.filter.tags=${params.SCENARIO_TAG}
                       """
                }
            }
        }

        stage('Allure Report') {
            steps {
                allure(
                    includeProperties: false,
                    jdk: '',
                    commandline: 'allure',
                    results: [[path: 'target/allure-results']]
                )
            }
        }
    }

    post {
        failure {
            echo '❌ Test execution failed'
        }
        success {
            echo '✅ Tests completed successfully'
        }
    }
}