ARG BUILD_TARGET="production"

FROM maven:3.10.2-eclipse-temurin-25 AS builder

ARG BUILD_TARGET
ARG BUILD_VERSION

WORKDIR /isaac-api
COPY pom.xml .
RUN mvn dependency:go-offline
COPY . /isaac-api
RUN mvn package -Dmaven.test.skip=true -Dsegue.version=$BUILD_VERSION -P $BUILD_TARGET

FROM jetty:12.1.16-jdk25-eclipse-temurin
ARG BUILD_TARGET
USER root
COPY --from=builder /isaac-api/target/isaac-api.war /var/lib/jetty/webapps/isaac-api.war
RUN chmod 755 /var/lib/jetty/webapps/*
RUN chown jetty /var/lib/jetty/webapps/*

# add the jetty base config (modules, logging and, for some targets, CORS); see src/main/jetty/README.md:
COPY src/main/jetty/common/ $JETTY_BASE/
COPY src/main/jetty/$BUILD_TARGET/ $JETTY_BASE/
# download files the enabled modules need, e.g. the log4j jars (approving their third-party licenses):
RUN java -jar "$JETTY_HOME/start.jar" --create-files --approve-all-licenses

# prepare things so that jetty runs in the docker entrypoint
USER jetty
WORKDIR $JETTY_BASE