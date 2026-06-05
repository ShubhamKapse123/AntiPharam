FROM docker.io/library/eclipse-temurin:17-jre-alpine
VOLUME /tmp
ARG JAR_FILE=target/fugu-integration-service-*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
