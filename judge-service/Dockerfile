FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B verify
FROM docker:28-cli AS cli
FROM eclipse-temurin:21-jre-jammy
COPY --from=cli /usr/local/bin/docker /usr/local/bin/docker
COPY --from=build /app/target/judge.jar /app/judge.jar
USER 10001:10001
ENTRYPOINT ["java","-XX:MaxRAMPercentage=65","-jar","/app/judge.jar"]
