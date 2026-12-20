package com.noviahome.multiesp.protocol

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** HTTPS client for the Novia Home Cloudflare Worker. */
class CloudflareHttpAdapter(private val config: DeviceConnectionConfig) : ProtocolAdapter {
    private val base = config.cloudflareBaseUrl.trimEnd('/')
    private fun call(method: String, path: String, payload: JSONObject? = null): String {
        require(base.startsWith("https://")) { "URL Cloudflare Worker harus HTTPS" }
        require(config.cloudflareAppToken.isNotBlank()) { "API key perangkat belum diisi" }
        val c = (URL(base + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method; connectTimeout = 8_000; readTimeout = 8_000
            setRequestProperty("X-Device-Key", config.cloudflareAppToken)
            setRequestProperty("Accept", "application/json")
            if (payload != null) { doOutput = true; setRequestProperty("Content-Type", "application/json") }
        }
        try {
            if (payload != null) c.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) error("Cloudflare API $code: ${body.take(160)}")
            return body
        } finally { c.disconnect() }
    }
    private val id get() = URLEncoder.encode(config.deviceId, "UTF-8")
    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) { runCatching { call("GET", "/api/devices/$id/state"); Unit } }
    override suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit> = withContext(Dispatchers.IO) { runCatching {
        require(relayIndex in config.relayMappings.indices) { "Relay tidak valid" }
        call("POST", "/api/devices/$id/commands", JSONObject().put("channel", relayIndex).put("state", if (value) 1 else 0)); Unit
    } }
    override suspend fun read(relayIndex: Int): Result<String> = withContext(Dispatchers.IO) { runCatching {
        val obj = JSONObject(call("GET", "/api/devices/$id/state"))
        require(relayIndex in config.relayMappings.indices) { "Relay tidak valid" }
        val channels = obj.getJSONArray("channels")
        require(relayIndex < channels.length()) { "Status relay tidak tersedia" }
        channels.getJSONObject(relayIndex).getInt("relay").toString()
    } }
    suspend fun writeAutomationPin(pinNumber: Int, value: String): Result<Unit> = withContext(Dispatchers.IO) { runCatching {
        require(pinNumber in 4..19); val ch=(pinNumber-4)%4
        when(pinNumber) {
            in 4..7 -> { val parts=value.split(","); val target=parts.firstOrNull().orEmpty().equals("ON",true); val sec=parts.getOrNull(1)?.toLongOrNull() ?: 0L; require(sec in 1..604800); call("POST", "/api/devices/$id/automation/timer", JSONObject().put("channel",ch).put("state",if(target)1 else 0).put("seconds",sec)) }
            else -> error("Gunakan endpoint jadwal Worker untuk konfigurasi jadwal (belum dipetakan oleh UI versi ini)")
        }; Unit
    } }
    suspend fun readAutomationPin(pinNumber: Int): Result<String> = withContext(Dispatchers.IO) { runCatching { call("GET", "/api/devices/$id/state") } }
    override suspend fun disconnect() = Unit
}
