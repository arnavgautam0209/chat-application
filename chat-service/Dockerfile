FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml ./
COPY common-lib ./common-lib
COPY chat-service/pom.xml ./chat-service/

RUN mvn -f chat-service/pom.xml dependency:go-offline

COPY chat-service/src ./chat-service/src
RUN mvn -f chat-service/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/chat-service/target/*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
