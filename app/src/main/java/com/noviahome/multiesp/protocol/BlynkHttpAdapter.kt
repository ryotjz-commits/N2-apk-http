package com.noviahome.multiesp.protocol

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Blynk Cloud Device HTTPS API adapter. */
class BlynkHttpAdapter(private val config: DeviceConnectionConfig) : ProtocolAdapter {
    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching<Unit> {
            require(config.blynkToken.isNotBlank()) { "Blynk Auth Token belum diisi" }
            require(config.blynkServer.startsWith("https://")) { "Blynk server harus HTTPS" }
            config.relayMappings.firstOrNull()?.blynkVirtualPin?.takeIf(String::isNotBlank)?.let { request("get", it) }
            Unit
        }
    }

    override suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching<Unit> {
            val pin = config.relayMappings.getOrNull(relayIndex)?.blynkVirtualPin
                ?: error("Virtual Pin relay ${relayIndex + 1} belum dikonfigurasi")
            require(pin.isNotBlank()) { "Virtual Pin relay ${relayIndex + 1} kosong" }
            request("update", pin, if (value) "1" else "0")
            Unit
        }
    }

    override suspend fun read(relayIndex: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val pin = config.relayMappings.getOrNull(relayIndex)?.blynkVirtualPin
                ?: error("Virtual Pin relay ${relayIndex + 1} belum dikonfigurasi")
            require(pin.isNotBlank()) { "Virtual Pin relay ${relayIndex + 1} kosong" }
            request("get", pin).trim().trim('[', ']', '"')
        }
    }


    /** Writes an automation command to a fixed N2 IOT virtual pin (V4..V19). */
    suspend fun writeAutomationPin(pinNumber: Int, value: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching<Unit> {
            require(pinNumber in 4..19) { "Virtual Pin otomatisasi harus V4 sampai V19" }
            request("update", "v$pinNumber", value)
            Unit
        }
    }

    suspend fun readAutomationPin(pinNumber: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(pinNumber in 4..19) { "Virtual Pin otomatisasi harus V4 sampai V19" }
            request("get", "v$pinNumber").trim().trim('[', ']', '\"')
        }
    }

    private fun request(action: String, pin: String, value: String? = null): String {
        val normalizedPin = pin.trim().lowercase().let { if (it.startsWith("v")) it else "v$it" }
        val query = buildString {
            append("token=").append(enc(config.blynkToken))
            append('&').append(enc(normalizedPin))
            if (value != null) append('=').append(enc(value))
        }
        val connection = (URL("${config.blynkServer.trimEnd('/')}/external/api/$action?$query").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json, text/plain, */*")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299 || body.contains("\"error\"", ignoreCase = true)) {
                error("Blynk API gagal ($code): ${body.take(180)}")
            }
            return body
        } finally { connection.disconnect() }
    }

    private fun enc(value: String) = URLEncoder.encode(value, Charsets.UTF_8.name())
    override suspend fun disconnect() = Unit
}
