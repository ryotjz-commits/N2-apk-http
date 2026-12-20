package com.noviahome.multiesp.protocol

interface ProtocolAdapter {
    suspend fun connect(): Result<Unit>
    suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit>
    suspend fun read(relayIndex: Int): Result<String>
    suspend fun disconnect()
}

data class RelayMapping(val name: String, val virtualPin: String = "")

data class DeviceConnectionConfig(
    val deviceId: String,
    val relayMappings: List<RelayMapping>,
    val cloudflareBaseUrl: String,
    val cloudflareAppToken: String
)
