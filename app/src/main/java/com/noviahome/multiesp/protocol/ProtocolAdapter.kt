package com.noviahome.multiesp.protocol

interface ProtocolAdapter {
    suspend fun connect(): Result<Unit>
    suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit>
    suspend fun read(relayIndex: Int): Result<String>
    suspend fun writeAutomationPin(pinNumber: Int, value: String): Result<Unit> = Result.failure(UnsupportedOperationException("Otomatisasi tidak didukung"))
    suspend fun readAutomationPin(pinNumber: Int): Result<String> = Result.failure(UnsupportedOperationException("Otomatisasi tidak didukung"))
    suspend fun disconnect()
}

data class DeviceConnectionConfig(
    val deviceId: String,
    val protocol: String,
    val localBaseUrl: String = "",
    val cloudflareBaseUrl: String = "",
    val cloudflareAppToken: String = ""
)
