package com.noviahome.multiesp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Reads current relay states from the ESP32 local dashboard API. No internet/cloud required. */
class LocalEspStateClient {
    suspend fun readRelayStates(address: String): List<Boolean?> = withContext(Dispatchers.IO) {
        val host = address.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
        require(host.isNotBlank()) { "Alamat ESP32 belum diisi" }
        val connection = (URL("http://$host/api/state").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 2500
            readTimeout = 2500
            useCaches = false
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code dari ESP32")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(body)
            val channels = root.optJSONArray("channels")
                ?: throw IllegalStateException("Respons /api/state tidak memiliki channels")
            buildList {
                for (index in 0 until channels.length()) {
                    val channel = channels.optJSONObject(index)
                    if (channel == null || !channel.has("relay")) {
                        add(null)
                    } else {
                        val raw = channel.opt("relay")
                        val state = when (raw) {
                            is Boolean -> raw
                            is Number -> raw.toInt() != 0
                            is String -> when (raw.trim().lowercase()) {
                                "1", "true", "on", "high" -> true
                                "0", "false", "off", "low" -> false
                                else -> null
                            }
                            else -> null
                        }
                        add(state)
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
    }
}
