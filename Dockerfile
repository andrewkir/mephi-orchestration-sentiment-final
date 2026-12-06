FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src src
RUN mvn -B package

FROM eclipse-temurin:21-jdk-alpine-3.22 AS runtime-build
RUN jlink --add-modules java.se,jdk.unsupported,jdk.crypto.ec --strip-debug \
    --no-header-files --no-man-pages --compress=zip-6 --output /runtime

FROM alpine:3.22
RUN apk add --no-cache libstdc++ zlib
WORKDIR /app
COPY --from=runtime-build /runtime /opt/java
COPY --from=build /workspace/target/sentiment-api-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["/opt/java/bin/java", "-XX:ActiveProcessorCount=2", "-XX:+UseSerialGC", "-Xmx64m", "-jar", "/app/app.jar"]
