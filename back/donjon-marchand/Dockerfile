# --- Étape 1 : compilation du JAR avec le wrapper Maven ---
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Dépendances d'abord (mises en cache tant que le pom.xml ne change pas)
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -q package -DskipTests

# --- Étape 2 : image d'exécution légère ---
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
