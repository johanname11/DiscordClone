# Build Stage
FROM maven:3.8.5-openjdk-17 AS build
LABEL authors="jm"
LABEL project="DiscordKlone"
LABEL tag="0.0.1"

WORKDIR /app
COPY .. .
COPY src ./src
COPY pom.xml ./pom.xml
RUN mvn clean package -DskipTests

#  Run Stage
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]


