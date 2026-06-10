#!/usr/bin/env groovy

def call(Map config = [:]) {
    def slackChannel   = config.get('SLACK_CHANNEL_NAME', 'build-status')
    def environment    = config.get('ENVIRONMENT', 'dev')
    def codeBasePath   = config.get('CODE_BASE_PATH', "env/${environment}")
    def actionMessage  = config.get('ACTION_MESSAGE', "Deployment triggered")
    def keepApproval   = config.get('KEEP_APPROVAL_STAGE', 'true').toString().toBoolean()

    pipeline {
        agent any
        options {
            timeout(time: 2, unit: 'HOURS')
            ansiColor('xterm') 
        }
        stages {
            stage('Clone Repository') {
                steps {
                    script {
                        echo "Cloning Application Source Code..."
                        checkout scm
                    }
                }
            }
            stage('User Approval') {
                when { expression { return keepApproval == true } }
                steps {
                    script {
                        slackSend(channel: slackChannel, color: '#FFFF00', message: "Awaiting approval for ${environment}. ${actionMessage} - ${BUILD_URL}")
                        input message: "Approve deployment to ${environment}?", ok: "Proceed"
                    }
                }
            }
            stage('Playbook Execution') {
                steps {
                    script {
                        dir(codeBasePath) {
                            ansiblePlaybook(
                                playbook: 'site.yml',
                                inventory: 'hosts.ini',
                                credentialsId: 'ansible-ssh-key'
                            )
                        }
                    }
                }
            }
        }
        post {
            success {
                slackSend(channel: slackChannel, color: '#00FF00', message: "SUCCESS: Ansible deployment completed.")
            }
            failure {
                slackSend(channel: slackChannel, color: '#FF0000', message: "FAILURE: Ansible deployment failed. ${BUILD_URL}")
            }
        }
    }
}
