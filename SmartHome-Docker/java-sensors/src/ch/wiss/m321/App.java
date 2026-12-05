package ch.wiss.m321;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * Simulierter MQTT-Sensor für Modul 321.
 * Veröffentlicht regelmässig numerische Messwerte
 * über einen MQTT-Broker.
 */
public class App {

    // Nach Anpassung nicht mehr gebraucht, 05.12.2026, AVU
    // private static final String BROKER =
    //         "tcp://localhost:1883";

    // MQTT-Broker über Docker-Umgebungsvariable konfigurieren.
    private static final String BROKER =
            System.getenv().getOrDefault(
                    "MQTT_BROKER",
                    "tcp://smarthome-mqtt-broker:1883"
            );

    // Nach Anpassung nicht mehr gebraucht, 05.12.2026, AVU
    // private static final String TOPIC = "sensors/s1";

    // MQTT-Topic für den jeweiligen Sensor konfigurieren.
    private static final String TOPIC =
            System.getenv().getOrDefault(
                    "MQTT_TOPIC",
                    "java/r1"
            );

    private static final String CLIENT_ID =
            MqttClient.generateClientId();

    private static final int QOS = 0;

    private static final int MIN_VALUE = 0;
    private static final int MAX_VALUE = 32767;

    // Nach Anpassung nicht mehr gebraucht, 05.12.2026, AVU
    // private static final long INTERVAL_MS = 1000L;

    // Sendeintervall über Docker-Umgebungsvariable konfigurieren.
    private static final long INTERVAL_MS =
            Long.parseLong(
                    System.getenv().getOrDefault(
                            "INTERVAL_MS",
                            "1000"
                    )
            );

    public static void main(String[] args) throws Exception {

        MqttClient client = new MqttClient(
                BROKER,
                CLIENT_ID,
                new MemoryPersistence()
        );

        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);

        try {

            // Verbindung zum MQTT-Broker herstellen.
            client.connect(options);

            System.out.println("MQTT verbunden: " + BROKER);
            System.out.println("Topic: " + TOPIC);

            // Sensorwerte fortlaufend veröffentlichen.
            while (!Thread.currentThread().isInterrupted()) {

                int value = generateSensorValue();

                publishSensorValue(client, value);

                Thread.sleep(INTERVAL_MS);
            }

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

        } finally {

            if (client.isConnected()) {
                client.disconnect();
            }

            client.close();
        }
    }

    /**
     * Erzeugt einen simulierten numerischen Messwert.
     */
    private static int generateSensorValue() {

        return ThreadLocalRandom.current().nextInt(
                MIN_VALUE,
                MAX_VALUE + 1
        );
    }

    /**
     * Übermittelt einen Messwert an das MQTT-Topic.
     */
    private static void publishSensorValue(
            MqttClient client,
            int value
    ) throws Exception {

        String payload = String.valueOf(value);

        MqttMessage message = new MqttMessage(
                payload.getBytes(StandardCharsets.UTF_8)
        );

        message.setQos(QOS);

        client.publish(TOPIC, message);

        System.out.println(TOPIC + " -> " + value);
    }
}
