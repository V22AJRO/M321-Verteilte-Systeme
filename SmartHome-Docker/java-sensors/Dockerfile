# Build-Umgebung mit Maven und Java 21
FROM maven:3.9.9-eclipse-temurin-21 AS build

# Arbeitsverzeichnis definieren
WORKDIR /app

# Maven-Konfiguration übernehmen
COPY pom.xml .

# Java-Quellcode übernehmen
COPY src ./src

# Ausführbare JAR-Datei inklusive Abhängigkeiten erstellen
RUN mvn -B clean package

# Laufzeitumgebung mit Java 21
FROM eclipse-temurin:21-jre

# Arbeitsverzeichnis definieren
WORKDIR /app

# Fertige JAR-Datei aus der Build-Umgebung übernehmen
COPY --from=build /app/target/MavenDemo-1.0-SNAPSHOT-jar-with-dependencies.jar /app/sensor.jar

# Standardkonfiguration
ENV MQTT_BROKER=tcp://smarthome-mqtt-broker:1883
ENV MQTT_TOPIC=java/r1
ENV INTERVAL_MS=1000

# Java-Sensor starten
ENTRYPOINT ["java", "-jar", "/app/sensor.jar"]
