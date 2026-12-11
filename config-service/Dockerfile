#FROM maven:3.9.6-eclipse-temurin-17 AS build
#WORKDIR /app
#COPY pom.xml .
#COPY src ./src
#RUN mvn clean package -DskipTests
#
#FROM eclipse-temurin:17-jre
#WORKDIR /app
#COPY --from=build /app/target/*.jar app.jar
#EXPOSE 8888
#ENTRYPOINT ["java", "-jar", "app.jar"]
#
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# ✅ 1. On copie LE PARENT d'abord
COPY pom.xml .
COPY config-service/pom.xml ./config-service/pom.xml
COPY discovery-service/pom.xml ./discovery-service/pom.xml
COPY gateway-service/pom.xml ./gateway-service/pom.xml
COPY utilisateur-service/pom.xml ./utilisateur-service/pom.xml
COPY tache-service/pom.xml ./tache-service/pom.xml
COPY config-service/src ./config-service/src

# ✅ 3. On build SEULEMENT ce module + ses dépendances (-am)
RUN mvn clean package -DskipTests -pl config-service -am

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/config-service/target/*.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]
