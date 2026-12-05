# Schlankes Linux-Basisimage
FROM alpine:3.22

# Bash und MQTT-Client installieren
RUN apk add --no-cache bash mosquitto-clients

# Arbeitsverzeichnis definieren
WORKDIR /app

# Sensorskript übernehmen
COPY sensor.sh /app/sensor.sh

# Standardkonfiguration
ENV MQTT_HOST=smarthome-mqtt-broker
ENV TOPIC_PREFIX=bash
ENV INTERVALL=1

# Sensorskript ausführen
ENTRYPOINT ["/bin/bash", "/app/sensor.sh"]

# Standard-Sensorname
CMD ["r1"]
