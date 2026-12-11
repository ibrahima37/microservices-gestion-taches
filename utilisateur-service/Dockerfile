##POUR RENDER
#
## Étape 1 : Build de TOUS les services en une fois
##FROM maven:3.9.6-eclipse-temurin-17 AS build
##WORKDIR /app
##COPY . .
### On compile tout, sans tests pour aller vite
##RUN mvn clean package -DskipTests -pl config-service,discovery-service,gateway-service,utilisateur-service,tache-service -am
##
### Étape 2 : Image finale avec les 5 jars
##FROM eclipse-temurin:17-jre
##WORKDIR /app
##
##COPY --from=build /app/config-service/target/*.jar config.jar
##COPY --from=build /app/discovery-service/target/*.jar discovery.jar
##COPY --from=build /app/gateway-service/target/*.jar gateway.jar
##COPY --from=build /app/utilisateur-service/target/*.jar utilisateur.jar
##COPY --from=build /app/tache-service/target/*.jar tache.jar
##
##COPY start.sh start.sh
##RUN chmod +x start.sh
##EXPOSE 8080
##ENTRYPOINT ["./start.sh"]
#FROM maven:3.9.6-eclipse-temurin-17 AS build
#WORKDIR /app
#COPY pom.xml .
#COPY src ./src
#RUN mvn clean package -DskipTests
#
#FROM eclipse-temurin:17-jre
#WORKDIR /app
#COPY --from=build /app/target/*.jar app.jar
#EXPOSE 8082
#ENTRYPOINT ["java", "-jar", "app.jar"]

FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY config-service/pom.xml ./config-service/pom.xml
COPY discovery-service/pom.xml ./discovery-service/pom.xml
COPY gateway-service/pom.xml ./gateway-service/pom.xml
COPY tache-service/pom.xml ./tache-service/pom.xml

COPY utilisateur-service/pom.xml ./utilisateur-service/pom.xml
COPY utilisateur-service/src ./utilisateur-service/src
RUN mvn clean package -DskipTests -pl utilisateur-service -am
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/utilisateur-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]