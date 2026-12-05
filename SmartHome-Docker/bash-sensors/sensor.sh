#!/bin/bash

# Konfiguration

# Nach Anpassung nicht mehr gebraucht, 05.12.2026, AVU
# MQTT_HOST="localhost"
# TOPIC_PREFIX="sensors"
# INTERVALL=1

# Konfiguration über Docker-Umgebungsvariablen
MQTT_HOST="${MQTT_HOST:-smarthome-mqtt-broker}"
TOPIC_PREFIX="${TOPIC_PREFIX:-bash}"
INTERVALL="${INTERVALL:-1}"

# Sensorname als Parameter übernehmen
SENSOR_NAME="$1"
TOPIC="${TOPIC_PREFIX}/${SENSOR_NAME}"

# Fortlaufend Sensordaten senden
while true
do
    # Zufallszahl generieren
    MESSWERT=$RANDOM

    # Nachricht an MQTT-Broker senden
    mosquitto_pub -h "$MQTT_HOST" -t "$TOPIC" -m "$MESSWERT"

    # Ausgabe im Terminal
    echo "$TOPIC: $MESSWERT"

    # Eine Sekunde warten
    sleep "$INTERVALL"
done
