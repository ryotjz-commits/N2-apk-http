package com.noviahome.multiesp.protocol

interface ProtocolAdapter {
    suspend fun connect(): Result<Unit>
    suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit>
    suspend fun read(relayIndex: Int): Result<String>
    suspend fun disconnect()
}

data class RelayMapping(
    val name: String,
    val blynkVirtualPin: String = "",
    val mqttCommandTopic: String = "",
    val mqttStatusTopic: String = ""
)

data class DeviceConnectionConfig(
    val deviceId: String,
    val protocol: String,
    val relayMappings: List<RelayMapping>,
    val blynkToken: String = "",
    val blynkServer: String = "https://blynk.cloud",
    val mqttHost: String = "",
    val mqttPort: Int = 1883,
    val mqttUsername: String = "",
    val mqttPassword: String = "",
    val mqttClientId: String = "",
    val mqttTls: Boolean = false
)
