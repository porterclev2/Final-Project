FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/tasking-service-1.0-SNAPSHOT.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
