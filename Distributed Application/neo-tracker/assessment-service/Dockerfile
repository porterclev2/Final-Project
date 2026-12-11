FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/assessment-service-1.0-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
