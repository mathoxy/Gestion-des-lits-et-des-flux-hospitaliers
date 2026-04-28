FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY dashboard-service/pom.xml dashboard-service/pom.xml
COPY dashboard-service/src dashboard-service/src
RUN mvn -f dashboard-service/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/dashboard-service/target/dashboard-service-1.0.0.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java","-jar","app.jar"]
