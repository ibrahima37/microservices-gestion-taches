##!/bin/bash
#
## 1. Config en premier (il doit être prêt pour les autres)
#java -jar config.jar --server.port=8888 &
#echo "Config démarré... attente 15s"
#sleep 15
#
## 2. Discovery (Eureka)
#java -jar discovery.jar --server.port=8761 --spring.config.import=optional:configserver:http://localhost:8888 &
#echo "Discovery démarré... attente 15s"
#sleep 15
#
## 3. Les 3 autres EN MÊME TEMPS
#java -jar gateway.jar --server.port=8080 --spring.config.import=optional:configserver:http://localhost:8888 --eureka.client.service-url.defaultZone=http://localhost:8761/eureka/ &
#java -jar utilisateur.jar --server.port=8081 --spring.config.import=optional:configserver:http://localhost:8888 --eureka.client.service-url.defaultZone=http://localhost:8761/eureka/ --spring.datasource.url=${DATABASE_URL_UTILISATEUR} &
#java -jar tache.jar --server.port=8082 --spring.config.import=optional:configserver:http://localhost:8888 --eureka.client.service-url.defaultZone=http://localhost:8761/eureka/ --spring.datasource.url=${DATABASE_URL_TACHE} &
#
#echo "Tous les services sont lancés !"
## Garde le conteneur en vie
#wait