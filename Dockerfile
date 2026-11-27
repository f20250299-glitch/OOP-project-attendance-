FROM maven:3-eclipse-temurin-25-noble AS build
WORKDIR /workspace
COPY pom.xml ./
COPY src ./src
RUN mvn -B -Pproduction -DskipTests package

FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=build /workspace/target/attendance-management-1.0.0.jar /app/app.jar
RUN mkdir -p /app/data
ENV DATA_DIR=/app/data \
    PORT=8080 \
    APP_TIMEZONE=Asia/Dubai \
    APP_BASE_URL=http://localhost:8080 \
    SESSION_COOKIE_SECURE=false
EXPOSE 8080
VOLUME ["/app/data"]
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
