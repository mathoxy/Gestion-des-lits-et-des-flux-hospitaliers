FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY notification-ops-service/pom.xml notification-ops-service/pom.xml
COPY notification-ops-service/src notification-ops-service/src
RUN mvn -f notification-ops-service/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/notification-ops-service/target/notification-ops-service-1.0.0.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java","-jar","app.jar"]
