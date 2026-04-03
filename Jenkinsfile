pipeline {
  environment {
    DOCKER_REPO = 'containers.cisco.com/ecdigital/oecd-wellness-hub'
    WEBEX_TEAMS_ROOM = '9a3ef3d0-0eae-11ef-b67c-0f45813e8310'
  }

  agent any
    stages {
    stage ('Pre-Build') {
        steps {
          echo "Pre-Build Workspace: ${env.WORKSPACE}"
            notifyBuildStart()
        }
    }
    stage('Compile application') {
      agent {
        docker {
          image 'registry.access.redhat.com/ubi9/openjdk-21:1.20-2'
        }
      }
      steps {
        echo "Compile application Workspace: ${env.WORKSPACE}"
        sh 'mvn -v'
        sh 'java -version'
        dir('.mvn')  {
          sh 'pwd -P'
        }
        dir('target')  {
          sh 'pwd -P'
          sh 'ls -l'
          sh 'rm -rf *'
        }
        dir('.m2') {
            sh 'pwd -P'
            sh 'ls -l'
        }
        
        sh "mvn clean install -Dmaven.repo.local=${env.WORKSPACE}/.m2/repository"
        sh 'pwd'
        sh 'ls -l'
        stash includes: 'target/**/*', name: 'target'
      }
    }
    stage('Building image') {
      steps {
        sh 'pwd'
        sh 'ls -l'
        unstash 'target'
        sh 'ls -l'
        sh 'ls -l target'
        dockerBuild()
      }
    }
    stage('Push image') {
      steps {
        dockerPush()
        notifyDocker()
      }
    }
    stage ('Deploy to dev') {
      steps {
          
          
          // This step will automatically include the docker image stored in env $DOCKER_PUSH_TAG, or you can specify the image
          // parameter to this step to manually indicate the image.
          
          triggerSpinnakerDevDeployment(
              // The dev environments we are deploying to
              environments: ["dev"],

              // This secret is used to ensure only you can call the trigger. This is set up as constraint in your Spinnaker job.
              // It sends with a key name of "secret".
              // You MUST change this, or anyone might be able to trigger your pipeline.
              // Additionally, we STRONGLY recommend that instead of using plain text, that you add a Jenkins credential,
              // and use "withCredentials" step to safely pass that value into this step
              secret: "2b6caae500756c935b8ea6ace231d882",
          )                        
      }
    }
  }
  post {
      always {
          notifyBuildEnd()
      }
  }
}
