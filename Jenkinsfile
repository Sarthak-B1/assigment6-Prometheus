@Library('my-shared-library') _

node {
    checkout scm

    def config = [:]
    if (fileExists('monitoring-config.groovy')) {
        def configScript = load 'monitoring-config.groovy'
        
        config['SLACK_CHANNEL_NAME']  = configScript.SLACK_CHANNEL_NAME
        config['ENVIRONMENT']         = configScript.ENVIRONMENT
        config['CODE_BASE_PATH']      = configScript.CODE_BASE_PATH
        config['ACTION_MESSAGE']      = configScript.ACTION_MESSAGE
        config['KEEP_APPROVAL_STAGE'] = configScript.KEEP_APPROVAL_STAGE
    } else {
        error "Critical Error: 'monitoring-config.groovy' file not found!"
    }

    prometheusGrafanaDeploy(config)
}
