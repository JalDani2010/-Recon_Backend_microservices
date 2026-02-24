# Use Amazon Corretto 17 (supports ARM64)
FROM amazoncorretto:17
WORKDIR /app

# Copy the pre-built JAR
COPY build/libs/*.jar app.jar

# Expose port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
