package com.noviahome.multiesp.protocol

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.SSLSocketFactory

/** Official Blynk Device MQTT API: ds/<name> uplink and downlink/ds/<name> subscription. */
class BlynkMqttAdapter(private val config: DeviceConnectionConfig) : ProtocolAdapter {
    @Volatile private var client: MqttAsyncClient? = null
    private val values = mutableMapOf<Int, String>()

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(config.blynkToken.isNotBlank()) { "Blynk Auth Token belum diisi" }
            require(config.mqttHost.isNotBlank()) { "Blynk regional MQTT server belum diisi" }
            require(config.relayMappings.all { it.blynkVirtualPin.isNotBlank() }) {
                "Isi nama Datastream untuk setiap relay"
            }
            val uri = "ssl://${config.mqttHost}:${config.mqttPort}"
            val id = config.mqttClientId.ifBlank { "" }
            val mqtt = MqttAsyncClient(uri, id, MemoryPersistence())
            val options = MqttConnectOptions().apply {
                isCleanSession = true
                connectionTimeout = 12
                keepAliveInterval = 45
                isAutomaticReconnect = true
                userName = "device"
                password = config.blynkToken.toCharArray()
                socketFactory = SSLSocketFactory.getDefault() as javax.net.SocketFactory
            }
            mqtt.setCallback(object : MqttCallbackExtended {
                override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                    // Re-subscribe because this client uses a clean MQTT session.
                    runCatching { mqtt.subscribe("downlink/ds/#", 1) }
                }
                override fun connectionLost(cause: Throwable?) { /* Paho automatic reconnect remains active. */ }
                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    val prefix = "downlink/ds/"
                    val name = topic?.takeIf { it.startsWith(prefix) }?.removePrefix(prefix) ?: return
                    config.relayMappings.forEachIndexed { index, mapping ->
                        if (mapping.blynkVirtualPin == name) synchronized(values) {
                            values[index] = message?.toString().orEmpty()
                        }
                    }
                }
                override fun deliveryComplete(token: IMqttDeliveryToken?) { }
            })
            awaitAction { listener -> mqtt.connect(options, null, listener) }
            client = mqtt
        }
    }

    override suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val mqtt = client?.takeIf { it.isConnected } ?: error("Blynk MQTT belum terhubung")
            val name = config.relayMappings.getOrNull(relayIndex)?.blynkVirtualPin
                ?: error("Datastream relay tidak ditemukan")
            require(name.isNotBlank()) { "Nama Datastream kosong" }
            awaitAction { listener ->
                mqtt.publish("ds/$name", MqttMessage((if (value) "1" else "0").toByteArray()).apply { qos = 1 }, null, listener)
            }
        }
    }

    override suspend fun read(relayIndex: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val mqtt = client?.takeIf { it.isConnected } ?: error("Blynk MQTT belum terhubung")
            val name = config.relayMappings.getOrNull(relayIndex)?.blynkVirtualPin
                ?: error("Datastream relay tidak ditemukan")
            awaitAction { listener -> mqtt.publish("get/ds", MqttMessage(name.toByteArray()), null, listener) }
            delay(200)
            synchronized(values) { values[relayIndex] } ?: error("Nilai Datastream belum diterima dari Blynk")
        }
    }

    private fun awaitAction(start: (IMqttActionListener) -> IMqttToken) {
        val latch = CountDownLatch(1)
        val failure = AtomicReference<Throwable?>(null)
        start(object : IMqttActionListener {
            override fun onSuccess(token: IMqttToken?) { latch.countDown() }
            override fun onFailure(token: IMqttToken?, exception: Throwable?) { failure.set(exception); latch.countDown() }
        })
        if (!latch.await(12, TimeUnit.SECONDS)) error("Timeout komunikasi Blynk MQTT")
        failure.get()?.let { throw it }
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        runCatching { client?.disconnect()?.waitForCompletion(3_000) }
        runCatching { client?.close() }
        client = null
    }
}
