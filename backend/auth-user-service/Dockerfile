# Stage 1: build the jar with Maven and the JDK.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
# Dependencies first, so Docker reuses this layer while pom.xml is unchanged.
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# Tests need a database; they run outside the image build.
RUN mvn -B package -DskipTests

# Stage 2: run the jar with only the Java runtime.
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Non-root. A numeric id lets Kubernetes verify it.
USER 1000
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
