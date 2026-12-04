# ---- Build stage: compile the app with Maven ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
# Download dependencies first so they are cached between builds
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---- Run stage: small Java runtime image ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app && mkdir -p /app/data && chown app:app /app/data
COPY --from=build /build/target/online-shop-*.jar app.jar
USER app
EXPOSE 8080
# The H2 database lives in /app/data; mount a volume there to keep users between restarts
VOLUME /app/data
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
