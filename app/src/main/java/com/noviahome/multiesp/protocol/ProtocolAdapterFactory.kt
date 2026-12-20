package com.noviahome.multiesp.protocol

import com.noviahome.multiesp.BLYNK
import com.noviahome.multiesp.BLYNK_MQTT_CONVERTER
import com.noviahome.multiesp.BLYNK_MQTT
import com.noviahome.multiesp.MQTT_BROKER
import com.noviahome.multiesp.EspDeviceEntity
import com.noviahome.multiesp.SecureStorage

object ProtocolAdapterFactory {
    fun create(device: EspDeviceEntity): ProtocolAdapter {
        val names = device.relayNames.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        val pins = device.blynkVirtualPins.split(',').map { it.trim() }
        // MQTT mapping per relay: command/topic|status/topic, comma-separated.
        val topicMappings = device.mqttTopics.split(',').map { raw ->
            val parts = raw.trim().split('|', limit = 2)
            parts.getOrElse(0) { "" }.trim() to parts.getOrElse(1) { "" }.trim()
        }
        val relayMappings = (0 until device.relayCount).map { index ->
            val topics = topicMappings.getOrNull(index) ?: ("" to "")
            RelayMapping(
                name = names.getOrNull(index) ?: "Relay ${index + 1}",
                blynkVirtualPin = pins.getOrNull(index).orEmpty(),
                mqttCommandTopic = topics.first,
                mqttStatusTopic = topics.second
            )
        }
        val token = runCatching { SecureStorage.decrypt(device.blynkTokenEncrypted) }.getOrDefault("")
        val password = runCatching { SecureStorage.decrypt(device.mqttPasswordEncrypted) }.getOrDefault("")
        val config = DeviceConnectionConfig(
            deviceId = device.deviceId,
            protocol = device.protocol,
            relayMappings = relayMappings,
            blynkToken = token,
            blynkServer = if (device.mqttHost.isNotBlank()) device.mqttHost else "",
            mqttHost = if (device.protocol == BLYNK_MQTT && device.mqttHost.isBlank()) "blynk.cloud" else device.mqttHost,
            mqttPort = if (device.protocol == BLYNK_MQTT && device.mqttPort == 1883) 8883 else device.mqttPort,
            mqttUsername = if (device.protocol == BLYNK_MQTT && device.mqttUsername.isBlank()) "device" else device.mqttUsername,
            mqttPassword = if (device.protocol == BLYNK_MQTT) token else password,
            mqttClientId = device.mqttClientId,
            mqttTls = device.mqttTls || device.protocol == BLYNK_MQTT
        )
        return when (device.protocol) {
            BLYNK -> CloudflareHttpAdapter(config)
            BLYNK_MQTT_CONVERTER -> error("Protokol converter Blynk lama tidak digunakan untuk Cloudflare. Pilih CLOUDFLARE HTTP API.")
            BLYNK_MQTT, MQTT_BROKER -> error(
                "Perangkat ini masih memakai konfigurasi MQTT lama. Buka Pengaturan Perangkat, " +
                    "pilih Blynk Cloud HTTPS API, periksa Virtual Pin V0–V3, lalu simpan."
            )
            else -> error("Protokol tidak dikenal: ${device.protocol}")
        }
    }
}
