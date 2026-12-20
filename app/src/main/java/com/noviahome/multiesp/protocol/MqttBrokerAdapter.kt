package com.noviahome.multiesp.protocol

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.SSLSocketFactory

/** MQTT 3.1.1 client for a standalone broker or Blynk Device MQTT endpoint. */
class MqttBrokerAdapter(private val config: DeviceConnectionConfig) : ProtocolAdapter {
    @Volatile private var client: MqttAsyncClient? = null
    private val lastValues = mutableMapOf<Int, String>()

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching<Unit> {
            require(config.mqttHost.isNotBlank()) { "MQTT Broker belum diisi" }
            val scheme = if (config.mqttTls) "ssl" else "tcp"
            val uri = "$scheme://${config.mqttHost}:${config.mqttPort}"
            val clientId = config.mqttClientId.ifBlank { "novia-${config.deviceId.take(8)}" }
            val mqtt = MqttAsyncClient(uri, clientId, MemoryPersistence())
            val options = MqttConnectOptions().apply {
                isCleanSession = true
                connectionTimeout = 10
                keepAliveInterval = 45
                isAutomaticReconnect = true
                if (config.mqttUsername.isNotBlank()) {
                    userName = config.mqttUsername
                    password = config.mqttPassword.toCharArray()
                }
                if (config.mqttTls) socketFactory = SSLSocketFactory.getDefault() as javax.net.SocketFactory
            }
            mqtt.setCallback(object : MqttCallbackExtended {
                override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                    // Clean sessions discard subscriptions; restore them after every reconnect.
                    config.relayMappings.map { it.mqttStatusTopic }
                        .filter(String::isNotBlank).distinct().forEach { topic ->
                            runCatching { mqtt.subscribe(topic, 1) }
                        }
                }
                override fun connectionLost(cause: Throwable?) { /* Paho automatic reconnect remains active. */ }
                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    config.relayMappings.forEachIndexed { index, mapping ->
                        if (mapping.mqttStatusTopic.isNotBlank() && mapping.mqttStatusTopic == topic) {
                            synchronized(lastValues) { lastValues[index] = message?.toString().orEmpty() }
                        }
                    }
                }
                override fun deliveryComplete(token: IMqttDeliveryToken?) { }
            })
            val latch = CountDownLatch(1)
            val failure = AtomicReference<Throwable?>(null)
            mqtt.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(token: IMqttToken?) { latch.countDown() }
                override fun onFailure(token: IMqttToken?, exception: Throwable?) { failure.set(exception); latch.countDown() }
            })
            if (!latch.await(12, TimeUnit.SECONDS)) error("Timeout koneksi MQTT")
            failure.get()?.let { throw it }
            client = mqtt
            Unit
        }
    }

    override suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching<Unit> {
            val mqtt = client?.takeIf { it.isConnected } ?: error("MQTT belum terhubung")
            val topic = config.relayMappings.getOrNull(relayIndex)?.mqttCommandTopic
                ?: error("Topic relay tidak ditemukan")
            require(topic.isNotBlank()) { "Topic kontrol relay belum diisi" }
            val message = MqttMessage((if (value) "1" else "0").toByteArray()).apply { qos = 1; isRetained = false }
            val latch = CountDownLatch(1)
            val failure = AtomicReference<Throwable?>(null)
            mqtt.publish(topic, message, null, object : IMqttActionListener {
                override fun onSuccess(token: IMqttToken?) { latch.countDown() }
                override fun onFailure(token: IMqttToken?, exception: Throwable?) { failure.set(exception); latch.countDown() }
            })
            if (!latch.await(8, TimeUnit.SECONDS)) error("Timeout publish MQTT")
            failure.get()?.let { throw it }
            Unit
        }
    }

    override suspend fun read(relayIndex: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching { synchronized(lastValues) { lastValues[relayIndex] } ?: error("Status belum diterima dari topic status") }
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        runCatching { client?.disconnect()?.waitForCompletion(3_000) }
        runCatching { client?.close() }
        client = null
    }
}
