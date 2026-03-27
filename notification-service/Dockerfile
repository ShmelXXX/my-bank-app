FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY target/notification-service.jar app.jar
EXPOSE 8086
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=docker", "/app/app.jar"]
