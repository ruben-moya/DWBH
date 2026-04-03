FROM containers.dockerhub.com/organization/hardened_ubuntu:latest 
#needs to be replaced with the actual image
#FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:1.20-2
USER root
RUN apt-get update -y
RUN apt-get install -y openjdk-21-jdk
RUN apt-get install --only-upgrade libexpat1 -y

#RUN apt-get install -y binutils unzip
ENV APP_DIR ${HOME}/app
RUN mkdir ${APP_DIR}
ENV DATA_DIR ${APP_DIR}/data
RUN mkdir ${DATA_DIR}
RUN mkdir ${DATA_DIR}/files

COPY target/wellnesshub-*.jar ${APP_DIR}/wellnesshub.jar
COPY pom.xml ${APP_DIR}
RUN chmod -R 777 ${APP_DIR}

WORKDIR ${APP_DIR}

#PORT
EXPOSE 8080

USER 185
CMD ["java", "--add-modules", "java.se", \
     "--add-exports", "java.base/jdk.internal.ref=ALL-UNNAMED", \
     "--add-opens", "java.base/java.lang=ALL-UNNAMED", \
     "--add-opens", "java.base/sun.nio.ch=ALL-UNNAMED", \
     "--add-opens", "java.management/sun.management=ALL-UNNAMED", \
     "--add-opens", "jdk.management/com.sun.management.internal=ALL-UNNAMED", \
     "-jar", "wellnesshub.jar"]
