package com.noviahome.multiesp.protocol

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Local AP/LAN transport for the N2 IOT firmware. */
class LocalHttpAdapter(address: String, private val relayCount: Int) : ProtocolAdapter {
    private val baseUrl = "http://${address.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')}"

    private fun request(path: String): String {
        val connection = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 1800
            readTimeout = 2200
            useCaches = false
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            check(code in 200..299) { "ESP32 HTTP $code: ${body.take(120)}" }
            return body
        } finally { connection.disconnect() }
    }

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { readState(); Unit }
    }

    override suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(relayIndex in 0 until relayCount) { "Nomor relay tidak valid" }
            val result = JSONObject(request("/api/relay?ch=$relayIndex&state=${if (value) 1 else 0}"))
            check(result.optBoolean("ok", true)) { "ESP32 menolak perintah relay" }
        }
    }

    override suspend fun read(relayIndex: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(relayIndex in 0 until relayCount) { "Nomor relay tidak valid" }
            val channels = readState().getJSONArray("channels")
            require(relayIndex < channels.length()) { "Status relay tidak tersedia" }
            if (channels.getJSONObject(relayIndex).optBoolean("relay")) "1" else "0"
        }
    }

    fun readAll(): Result<List<Boolean>> = runCatching {
        val channels = readState().getJSONArray("channels")
        require(channels.length() >= relayCount) { "Jumlah channel ESP32 tidak sesuai" }
        (0 until relayCount).map { channels.getJSONObject(it).getBoolean("relay") }
    }

    private fun readState() = JSONObject(request("/api/state"))
    override suspend fun disconnect() = Unit
}
