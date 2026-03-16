# ---------- BUILD STAGE ----------
FROM maven:4.0.0-rc-5-eclipse-temurin-25-alpine AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests


# ---------- RUNTIME STAGE ----------
FROM eclipse-temurin:25-jre-ubi10-minimal

WORKDIR /app

ENV JAVA_OPTS=""

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

CMD ["sh", "-c", "java ${JAVA_OPTS} -Dspring.data.mongodb.uri='${SPRING_DATA_MONGODB_URI:-mongodb://admin:password@mongo:27017/club_cycle?authSource=admin}' -jar app.jar"]
