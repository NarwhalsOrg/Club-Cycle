FROM maven:4.0.0-rc-5-eclipse-temurin-25-alpine AS builder

WORKDIR /app

# Copy only pom first (better caching)
COPY pom.xml .

RUN mvn dependency:resolve -DincludeScope=compile

# Copy source
COPY src ./src

# Build jar
RUN mvn clean package -DskipTests


# ---------- RUNTIME STAGE ----------
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy built jar from builder
COPY --from=builder /app/target/*.jar app.jar

# Expose app port
EXPOSE 8080

# Run app
ENTRYPOINT ["java", "-jar", "app.jar"]