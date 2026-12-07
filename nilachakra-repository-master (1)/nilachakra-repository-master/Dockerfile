# -------- Stage 1: Build the Spring Boot app --------
FROM eclipse-temurin:17-jdk-focal AS builder

WORKDIR /app

# Copy Maven wrapper and config
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Give execute permission to Maven wrapper
RUN chmod +x mvnw

# Download dependencies (cached)
RUN ./mvnw dependency:go-offline

# Copy source code
COPY src src

# Build the Spring Boot jar
RUN ./mvnw clean package -DskipTests

# -------- Stage 2: Runtime image --------
FROM eclipse-temurin:17-jre-focal

WORKDIR /app

# Copy the built jar from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose port (Render will set PORT)
EXPOSE 9092

# Run Spring Boot app using Render's PORT environment variable
ENTRYPOINT ["sh", "-c", "java -jar -Dserver.port=${PORT} app.jar"]
