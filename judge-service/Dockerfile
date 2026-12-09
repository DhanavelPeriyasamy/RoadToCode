FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/roadtocode-judge-0.1.0-SNAPSHOT.jar judge.jar
USER 10001:10001
ENTRYPOINT ["java", "-cp", "/app/judge.jar", "com.codearena.judge.JudgeApplication"]
