# Étape 1 : compiler l'application
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# les tests se lancent à part, avec : sh mvnw test
RUN mvn -B package -DskipTests

# Étape 2 : image finale, avec seulement Java et le .jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
