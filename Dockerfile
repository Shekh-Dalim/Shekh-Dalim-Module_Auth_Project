
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

COPY . .
RUN sed -i 's/\r$//' mvnw \
    && chmod +x mvnw \
    && ./mvnw -B -DskipTests clean package

FROM eclipse-temurin:25-jdk
WORKDIR /app

COPY --from=build /app/target/Dalim_Project_Backend-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]