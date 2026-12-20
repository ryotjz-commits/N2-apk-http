package com.noviahome.multiesp.protocol

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

/** N2 native transport: local ESP32 HTTP first, Cloudflare Worker fallback for remote access. */
class N2HttpAdapter(private val config: DeviceConnectionConfig) : ProtocolAdapter {
    private val local = config.localBaseUrl.trim().trimEnd('/')
    private val worker = config.cloudflareBaseUrl.trim().trimEnd('/')
    private val appToken = config.cloudflareAppToken
    private val scheduleCache = mutableMapOf<Int, JSONObject>()
    private var localUnavailableUntil = 0L
    private var cachedState: JSONObject? = null
    private var cachedStateAt = 0L

    override suspend fun connect(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(local.startsWith("http://") || local.startsWith("https://") || local.isBlank()) { "Alamat lokal ESP32 tidak valid" }
            require((worker.isBlank() && appToken.isBlank()) || (worker.startsWith("https://") && appToken.length >= 32)) { "Worker URL/App Token Cloudflare tidak lengkap" }
            require(local.isNotBlank() || worker.isNotBlank()) { "Isi alamat lokal ESP32 atau konfigurasi Cloudflare" }
        }
    }

    override suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(relayIndex in 0..3) { "Channel relay tidak valid" }
            executeWithFallback(
                localAction = { localRequest("GET", "/api/relay?ch=$relayIndex&state=${if (value) 1 else 0}") },
                cloudCommand = JSONObject().put("type", "relay").put("channel", relayIndex).put("state", value)
            )
        }
    }

    override suspend fun read(relayIndex: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(relayIndex in 0..3) { "Channel relay tidak valid" }
            val state = readState()
            val channels = state.optJSONArray("channels") ?: error("Data channel tidak tersedia")
            val on = channels.optJSONObject(relayIndex)?.optBoolean("relay") ?: error("Status relay tidak tersedia")
            if (on) "1" else "0"
        }
    }

    override suspend fun writeAutomationPin(pinNumber: Int, value: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(pinNumber in 4..19) { "Nomor otomatisasi tidak valid" }
            val channel = when (pinNumber) { in 4..7 -> pinNumber - 4; in 8..11 -> pinNumber - 8; in 12..15 -> pinNumber - 12; else -> pinNumber - 16 }
            val command: JSONObject
            when (pinNumber) {
                in 4..7 -> {
                    if (value == "CANCEL") command = JSONObject().put("type", "timer").put("channel", channel).put("action", "cancel")
                    else {
                        val parts = value.split(',')
                        require(parts.size == 2 && parts[0] in listOf("ON", "OFF")) { "Format timer tidak valid" }
                        val seconds = parts[1].toIntOrNull() ?: 0
                        require(seconds in 1..604800) { "Durasi timer harus 1–604800 detik" }
                        command = JSONObject().put("type", "timer").put("channel", channel).put("action", "start").put("target", parts[0] == "ON").put("seconds", seconds)
                    }
                    executeWithFallback(
                        localAction = {
                            if (value == "CANCEL") localRequest("POST", "/api/timercancel?ch=$channel")
                            else { val sec = value.substringAfter(',').toInt(); localRequest("POST", "/api/timer?ch=$channel&target=${if (value.startsWith("ON")) 1 else 0}&seconds=$sec") }
                        }, cloudCommand = command
                    )
                }
                else -> {
                    val current = scheduleCache[channel] ?: (readState().optJSONArray("channels")?.optJSONObject(channel) ?: error("Status jadwal tidak tersedia")).let { source ->
                        JSONObject().put("onMinute", source.optInt("onMinute", source.optInt("scheduleOn", 0)))
                            .put("offMinute", source.optInt("offMinute", source.optInt("scheduleOff", 0)))
                            .put("enabled", source.optBoolean("enabled", source.optBoolean("scheduleEnabled", source.optBoolean("scheduleActive", false))))
                    }
                    val onMinute = if (pinNumber in 8..11) value.toIntOrNull() ?: error("Menit ON tidak valid") else current.optInt("onMinute")
                    val offMinute = if (pinNumber in 12..15) value.toIntOrNull() ?: error("Menit OFF tidak valid") else current.optInt("offMinute")
                    val enabled = if (pinNumber in 16..19) value == "1" else current.optBoolean("enabled")
                    require(onMinute in 0..1439 && offMinute in 0..1439) { "Waktu jadwal tidak valid" }
                    current.put("onMinute", onMinute).put("offMinute", offMinute).put("enabled", enabled)
                    scheduleCache[channel] = current
                    command = JSONObject().put("type", "schedule").put("channel", channel).put("enabled", enabled).put("onMinute", onMinute).put("offMinute", offMinute)
                    executeWithFallback(
                        localAction = { localRequest("POST", "/api/schedule?ch=$channel&en=${if (enabled) 1 else 0}&on=$onMinute&off=$offMinute") },
                        cloudCommand = command
                    )
                }
            }
        }
    }

    override suspend fun readAutomationPin(pinNumber: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(pinNumber in 8..19) { "Hanya status jadwal yang dapat dibaca" }
            val ch = when (pinNumber) { in 8..11 -> pinNumber - 8; in 12..15 -> pinNumber - 12; else -> pinNumber - 16 }
            val item = readState().optJSONArray("channels")?.optJSONObject(ch) ?: error("Status channel tidak tersedia")
            when (pinNumber) {
                in 8..11 -> item.optInt("onMinute", item.optInt("scheduleOn", 0)).toString()
                in 12..15 -> item.optInt("offMinute", item.optInt("scheduleOff", 0)).toString()
                else -> if (item.optBoolean("enabled", item.optBoolean("scheduleEnabled", item.optBoolean("scheduleActive", false)))) "1" else "0"
            }
        }
    }

    private fun executeWithFallback(localAction: () -> Unit, cloudCommand: JSONObject) {
        var localFailure: Throwable? = null
        if (local.isNotBlank() && System.currentTimeMillis() >= localUnavailableUntil) {
            try { localAction(); localUnavailableUntil = 0L; return }
            catch (t: Throwable) { localFailure = t; localUnavailableUntil = System.currentTimeMillis() + 15_000L }
        }
        if (worker.isNotBlank() && appToken.isNotBlank()) {
            enqueueCloud(cloudCommand)
            return
        }
        throw IllegalStateException(localFailure?.message ?: "Tidak ada jalur koneksi yang dikonfigurasi")
    }

    private fun readState(): JSONObject {
        val now = System.currentTimeMillis()
        cachedState?.let { if (now - cachedStateAt < 1_000L) return JSONObject(it.toString()) }
        if (local.isNotBlank() && now >= localUnavailableUntil) {
            try {
                val localState = JSONObject(http("GET", "$local/api/state"))
                localUnavailableUntil = 0L
                cachedState = localState
                cachedStateAt = now
                return JSONObject(localState.toString())
            } catch (_: Throwable) { localUnavailableUntil = System.currentTimeMillis() + 15_000L }
        }
        require(worker.isNotBlank() && appToken.isNotBlank()) { "ESP32 lokal tidak terjangkau dan Cloudflare belum dikonfigurasi" }
        val response = JSONObject(http("GET", "$worker/v1/devices/${enc(config.deviceId)}/state", bearer = appToken))
        if (!response.optBoolean("ok")) error(response.optString("error", "Gagal membaca Cloudflare"))
        if (!response.optBoolean("online")) error("ESP32 belum mengirim status ke Cloudflare (offline atau belum terkonfigurasi)")
        val cloudState = response.optJSONObject("state") ?: error("Status ESP32 belum tersedia di Cloudflare")
        cachedState = cloudState
        cachedStateAt = System.currentTimeMillis()
        return JSONObject(cloudState.toString())
    }

    private fun enqueueCloud(command: JSONObject) {
        require(worker.isNotBlank() && appToken.isNotBlank()) { "Cloudflare belum dikonfigurasi" }
        val body = JSONObject().put("command", command).put("requestId", UUID.randomUUID().toString())
        val response = JSONObject(http("POST", "$worker/v1/devices/${enc(config.deviceId)}/commands", body.toString(), appToken))
        if (!response.optBoolean("ok")) error(response.optString("error", "Cloudflare menolak perintah"))
        cachedState = null
    }

    private fun localRequest(method: String, path: String) {
        val root = JSONObject(http(method, "$local$path"))
        if (root.has("ok") && !root.optBoolean("ok")) error(root.optString("error", "ESP32 menolak perintah"))
        cachedState = null
    }

    private fun http(method: String, url: String, body: String? = null, bearer: String? = null): String {
        val c = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 3500
            readTimeout = 5000
            useCaches = false
            setRequestProperty("Accept", "application/json")
            if (bearer != null) setRequestProperty("Authorization", "Bearer $bearer")
            if (body != null) { doOutput = true; setRequestProperty("Content-Type", "application/json; charset=utf-8") }
        }
        try {
            if (body != null) c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) error("HTTP $code: ${text.take(180)}")
            return text
        } finally { c.disconnect() }
    }

    private fun enc(v: String) = URLEncoder.encode(v, Charsets.UTF_8.name())
    override suspend fun disconnect() = Unit
}
