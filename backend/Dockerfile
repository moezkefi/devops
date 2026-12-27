FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/backend-1.0.0.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
