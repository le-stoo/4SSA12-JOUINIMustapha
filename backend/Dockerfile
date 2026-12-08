# ===== Image Docker du backend Spring Boot =====
# Image de base légère (Alpine) avec seulement le JRE Java 17 (pas besoin du JDK pour exécuter).
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Le .jar est construit AVANT par Maven (stage "Build" du pipeline Jenkins : mvn package).
COPY target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
