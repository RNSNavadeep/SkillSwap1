# Multi-stage Dockerfile for deploying SkillSwap (Java 17 Spring Boot + Thymeleaf + H2)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN mkdir -p /app/data
COPY --from=build /app/target/skillswap-1.0.0.jar /app/skillswap.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Xmx512m -jar /app/skillswap.jar --server.port=${PORT:-8080}"]
