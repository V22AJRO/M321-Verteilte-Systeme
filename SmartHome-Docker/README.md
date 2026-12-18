# SmartHome Docker – Modul 321

[Dokumentation Block 8 mit Testplan und Testprotokoll (PDF)](docs/Modul321_Block8_Ajro_Vullnet_mit_Deckblatt.pdf)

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
| Zeitreihen und Alarmregeln | Prometheus | 1 |
| Container-Metriken | cAdvisor | 1 |
| Broker-Metriken | Mosquitto-Exporter | 1 |
| Erreichbarkeit des Demo-Endpunkts | Node-Exporter | 1 |

## Voraussetzungen

- Docker Engine
- Docker Compose V2
- Git
- Internetverbindung für den Image-Build
- Freie lokale TCP-Ports 3001, 8080, 9090 und 9234
- Linux-Testumgebung mit Zugriff auf /dev/kmsg und /dev/disk für den privilegierten cAdvisor-Container

## Installation und Start

Repository über GitHub klonen und anschliessend
in das Projektverzeichnis wechseln.

    git clone --branch modul321-prometheus-monitoring https://github.com/V22AJRO/M321-Verteilte-Systeme.git
    cd M321-Verteilte-Systeme/SmartHome-Docker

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

## Monitoring und Alarmierung

Unter [Targets](http://localhost:9090/targets) sollten nach dem Start die vier Jobs
`prometheus`, `cadvisor`, `mosquitto` und `nodes` als **UP** erscheinen.
Prometheus ruft die Messwerte alle 15 Sekunden ab und wertet die Regeln in
`prometheus/rules.yaml` alle 15 Sekunden aus. Grafana verwendet dafür die
Datenquelle `http://prometheus:9090` im Docker-Netz.

    docker compose exec -T prometheus promtool check config /etc/prometheus/prometheus.yml

### Ausfalltests in der lokalen Testumgebung

[Alerts](http://localhost:9090/alerts) öffnen. Vor jedem Test müssen beide Regeln
inaktiv sein. Jeweils einen Dienst stoppen, den Wechsel von **Pending** zu
**Firing** beobachten und den Dienst anschliessend wieder starten.

| Regel | Stopp | Wiederanlauf |
|---|---|---|
| NodeDown | `docker compose stop node-exporter` | `docker compose start node-exporter` |
| ContainerDown | `docker compose stop bash-r1` | `docker compose start bash-r1` |

- **NodeDown** prüft die Erreichbarkeit des Node-Exporters. Der Abruf muss mindestens eine Minute lang fehlschlagen.
- **ContainerDown** prüft bei erreichbarem cAdvisor sieben Container. Fehlt die Zeitreihe oder ist der letzte Kontakt älter als 30 Sekunden, beginnt die Wartezeit von einer Minute. Im Test löste der Alarm bei einem Messwertalter von rund 91 Sekunden aus.

Nach dem Neustart müssen beide Regeln wieder **Inactive** anzeigen.
Der Empfang von MQTT-Nachrichten wird separat mit dem obigen Empfangstest geprüft.

## Netzwerk

Alle zehn Container kommunizieren über das
gemeinsame Docker-Bridge-Netzwerk:

    smarthome-network

Der MQTT-Broker verwendet intern den TCP-Port 1883.
Grafana ist über den lokalen TCP-Port 3001 erreichbar.

## Persistente Speicherung

Folgende Docker-Volumes werden verwendet:

- smarthome-mqtt-data
- smarthome-grafana-data
- smarthome-prometheus-data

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
