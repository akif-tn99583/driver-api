FROM eclipse-temurin:21-jre-alpine AS agents-downloader
ARG ELASTIC_APM_AGENT_VERSION=1.53.0
ARG OTEL_JAVA_AGENT_VERSION=2.22.0

RUN apk add --no-cache curl ca-certificates

ADD https://repo1.maven.org/maven2/co/elastic/apm/elastic-apm-agent/${ELASTIC_APM_AGENT_VERSION}/elastic-apm-agent-${ELASTIC_APM_AGENT_VERSION}.jar /elastic-apm-agent.jar

ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v${OTEL_JAVA_AGENT_VERSION}/opentelemetry-javaagent.jar /opentelemetry-javaagent.jar

FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /build

COPY gradlew build.gradle settings.gradle ./
COPY gradle/ gradle/

RUN ./gradlew dependencies --no-daemon

COPY src ./src
RUN ./gradlew clean build -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

RUN apk add --no-cache busybox-extras curl

RUN addgroup dravoogroup && adduser --ingroup dravoogroup --disabled-password dravooapp

WORKDIR /app

COPY --from=builder /build/build/libs/*.jar app.jar
COPY --from=agents-downloader /elastic-apm-agent.jar /app/elastic-apm-agent.jar
COPY --from=agents-downloader /opentelemetry-javaagent.jar /app/opentelemetry-javaagent.jar

RUN mkdir -p /app/logs && chown -R dravooapp:dravoogroup /app

USER dravooapp

EXPOSE 8082
ENV SPRING_PROFILES_ACTIVE=dev

ENTRYPOINT ["java","-XX:+UseContainerSupport", \
    "-XX:InitialRAMPercentage=50.0", \
    "-XX:MaxRAMPercentage=70.0", \
    "-XX:+UseG1GC", \
    "-XX:MaxGCPauseMillis=200", \
    "-XX:+UseStringDeduplication", \
    "-XX:+HeapDumpOnOutOfMemoryError", \
    "-javaagent:/app/opentelemetry-javaagent.jar", \
    "-jar", "app.jar", \
    "--spring.profiles.active=${SPRING_PROFILES_ACTIVE}"]
