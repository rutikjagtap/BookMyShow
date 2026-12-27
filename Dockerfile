
# Stage 1: Build application
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY settings.xml /root/.m2/settings.xml
COPY src ./src

RUN mvn -B -DskipTests package

# Stage 2: Run application
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/bookmyshow-*.jar app.jar
COPY start.sh /app/start.sh

RUN sed -i 's/\r$//' /app/start.sh

EXPOSE 10000

ENTRYPOINT ["sh", "/app/start.sh"]

