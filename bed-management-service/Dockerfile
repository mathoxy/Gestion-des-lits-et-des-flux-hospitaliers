FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY bed-management-service/pom.xml bed-management-service/pom.xml
COPY bed-management-service/src bed-management-service/src
RUN mvn -f bed-management-service/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/bed-management-service/target/bed-management-service-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","app.jar"]
