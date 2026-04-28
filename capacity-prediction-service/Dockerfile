FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY capacity-prediction-service/pom.xml capacity-prediction-service/pom.xml
COPY capacity-prediction-service/src capacity-prediction-service/src
RUN mvn -f capacity-prediction-service/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/capacity-prediction-service/target/capacity-prediction-service-1.0.0.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java","-jar","app.jar"]
