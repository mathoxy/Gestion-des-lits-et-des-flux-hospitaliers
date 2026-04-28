FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY patient-flow-service/pom.xml patient-flow-service/pom.xml
COPY patient-flow-service/src patient-flow-service/src
RUN mvn -f patient-flow-service/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/patient-flow-service/target/patient-flow-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","app.jar"]
