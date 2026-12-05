# SmartHome Docker – Modul 321

## Projektbeschreibung

Dieses Projekt demonstriert die Containerisierung
eines verteilten SmartHome-Systems.

Vier simulierte Sensoren veröffentlichen numerische
Messwerte über das MQTT-Protokoll. Ein zentraler
Mosquitto-Broker vermittelt die Nachrichten.
Grafana visualisiert die Messwerte in Echtzeit.

## Systemkomponenten

| Komponente | Technologie | Anzahl |
|---|---|---:|
| MQTT-Broker | Eclipse Mosquitto | 1 |
| Bash-Sensor | Bash / Alpine Linux | 2 |
| Java-Sensor | Java 21 / Eclipse Paho | 2 |
| Visualisierung | Grafana | 1 |

## Voraussetzungen

- Docker Engine
- Docker Compose V2
- Git
- Internetverbindung für den Image-Build
- Freier lokaler TCP-Port 3001

## Installation und Start

Repository über GitHub klonen und anschliessend
in das Projektverzeichnis wechseln.

Docker-Compose-Konfiguration überprüfen:

    docker compose config --quiet

Docker-Images erstellen und Container starten:

    docker compose up -d --build

Containerstatus überprüfen:

    docker compose ps

## Grafana

Grafana ist lokal unter folgender Adresse erreichbar:

http://localhost:3001

Bei einer Neuinstallation gelten standardmässig
folgende initiale Zugangsdaten, sofern diese nicht
durch die Konfiguration überschrieben werden:

- Benutzername: admin
- Passwort: admin

Das initiale Passwort muss geändert werden.

Die MQTT-Datenquelle und das Dashboard werden
über die Provisionierungsdateien bereitgestellt.

Dashboard: SmartHome Docker - Modul 321

## MQTT-Topics

| Sensor | Topic |
|---|---|
| Bash-Sensor R1 | bash/r1 |
| Bash-Sensor R2 | bash/r2 |
| Java-Sensor R1 | java/r1 |
| Java-Sensor R2 | java/r2 |

Die Sensoren erzeugen simulierte ganzzahlige
Messwerte zwischen 0 und 32767.

Das konfigurierte Sendeintervall beträgt eine Sekunde.

## Funktionsprüfung

MQTT-Nachrichten aller vier Sensoren empfangen:

    docker exec smarthome-mqtt-broker mosquitto_sub -h localhost -t "bash/#" -t "java/#" -v -C 20 -W 15

Containerprotokolle anzeigen:

    docker compose logs --tail 50

Grafana-Systemstatus überprüfen:

http://localhost:3001/api/health

## Netzwerk

Alle sechs Container kommunizieren über das
gemeinsame Docker-Bridge-Netzwerk:

    smarthome-network

Der MQTT-Broker verwendet intern den TCP-Port 1883.
Grafana ist über den lokalen TCP-Port 3001 erreichbar.

## Persistente Speicherung

Folgende Docker-Volumes werden verwendet:

- smarthome-mqtt-data
- smarthome-grafana-data

Die Volumes bleiben beim regulären Entfernen
der Container erhalten.

Das MQTT-Plugin visualisiert Live-Daten.
Eine dauerhafte Speicherung historischer
Sensormesswerte ist nicht Bestandteil des Systems.

## System stoppen

    docker compose down

Die persistenten Volumes bleiben erhalten.

## Sicherheit

Das System ist für eine lokale Lernumgebung
konzipiert. Der MQTT-Broker erlaubt anonyme
Verbindungen innerhalb des Docker-Netzwerks.

Grafana ist ausschliesslich an die lokale
Loopback-Adresse 127.0.0.1 gebunden.

## Dokumentation

Die Projektdokumentation, Testplanung und
Testprotokolle werden im Verzeichnis docs abgelegt.

## Modul

Modul 321 – Verteilte Systeme
