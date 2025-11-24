# Build the application
FROM maven:3.8.4-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY . .
RUN mvn clean package -DskipTests

# Create the runtime image
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the Spring Boot application JAR
COPY --from=build /workspace/app/spring-boot-app/target/spring-boot-app-*.jar app.jar

# Copy the UDF JAR
COPY --from=build /workspace/app/snowpark-udf/target/snowpark-udf-*.jar udf.jar

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]