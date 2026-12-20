package com.noviahome.multiesp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Estimasi energi berbasis status relay dan watt konfigurasi pengguna.
 * Bukan pengukuran listrik aktual. State disimpan agar sesi ON tetap berjalan
 * melewati restart aplikasi/perangkat selama status relay dapat dibaca kembali.
 */
data class RelayPowerSnapshot(
    val deviceId: Long,
    val relayIndex: Int,
    val relayName: String,
    val watt: Double,
    val isOn: Boolean,
    val energyWh: Double,
    val costRupiah: Double,
    val onSince: Long
)

data class PowerSession(
    val deviceId: Long,
    val relayIndex: Int,
    val relayName: String,
    val watt: Double,
    val energyWh: Double,
    val startedAt: Long,
    val endedAt: Long
)

class PowerMonitorEngine(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("power_monitor_v1", Context.MODE_PRIVATE)

    companion object {
        private const val DEFAULT_TARIFF = 415.0
        private const val HISTORY_LIMIT = 500
    }

    private fun base(deviceId: Long, relayIndex: Int) = "relay_${deviceId}_${relayIndex}"
    private fun key(deviceId: Long, relayIndex: Int, field: String) = "${base(deviceId, relayIndex)}_$field"

    @Synchronized
    fun setWatt(deviceId: Long, relayIndex: Int, relayName: String, watt: Double) {
        if (!watt.isFinite() || watt !in 0.0..10000.0) return
        val now = System.currentTimeMillis()
        val wasOn = prefs.getBoolean(key(deviceId, relayIndex, "on"), false)
        val start = prefs.getLong(key(deviceId, relayIndex, "since"), 0L)
        val oldWatt = getWatt(deviceId, relayIndex)
        val editor = prefs.edit().putFloat(key(deviceId, relayIndex, "watt"), watt.toFloat())
        // Perubahan beban saat relay ON memulai segmen baru; nilai watt lama tidak dihitung mundur.
        if (wasOn) {
            if (start > 0L && now > start && oldWatt > 0.0) {
                val wh = oldWatt * (now - start) / 3_600_000.0
                val totalKey = key(deviceId, relayIndex, "total_wh")
                editor.putFloat(totalKey, prefs.getFloat(totalKey, 0f) + wh.toFloat())
                appendSession(PowerSession(deviceId, relayIndex, relayName, oldWatt, wh, start, now))
            }
            // Mulai baseline watt baru sekarang; tidak menerapkan watt baru secara mundur.
            editor.putLong(key(deviceId, relayIndex, "since"), now)
        }
        editor.apply()
    }

    fun getWatt(deviceId: Long, relayIndex: Int): Double =
        prefs.getFloat(key(deviceId, relayIndex, "watt"), 0f).toDouble()

    fun tariff(): Double = prefs.getFloat("tariff_rupiah_kwh", DEFAULT_TARIFF.toFloat()).toDouble()

    @Synchronized
    fun setTariff(value: Double) {
        if (value.isFinite() && value in 1.0..100000.0) {
            prefs.edit().putFloat("tariff_rupiah_kwh", value.toFloat()).apply()
        }
    }

    @Synchronized
    fun updateRelay(deviceId: Long, relayIndex: Int, relayName: String, isOn: Boolean, now: Long = System.currentTimeMillis()) {
        val isOnKey = key(deviceId, relayIndex, "on")
        val startKey = key(deviceId, relayIndex, "since")
        val wasOn = prefs.getBoolean(isOnKey, false)
        val start = prefs.getLong(startKey, 0L)
        if (isOn && !wasOn) {
            prefs.edit().putBoolean(isOnKey, true).putLong(startKey, now).apply()
        } else if (!isOn && wasOn) {
            val safeStart = if (start > 0L && start <= now) start else now
            val watt = getWatt(deviceId, relayIndex)
            val wh = watt * (now - safeStart).coerceAtLeast(0L) / 3_600_000.0
            val totalKey = key(deviceId, relayIndex, "total_wh")
            val total = prefs.getFloat(totalKey, 0f).toDouble() + wh
            val editor = prefs.edit()
                .putFloat(totalKey, total.toFloat())
                .putBoolean(isOnKey, false)
                .putLong(startKey, 0L)
            if (wh > 0.0) appendSession(PowerSession(deviceId, relayIndex, relayName, watt, wh, safeStart, now))
            editor.apply()
        }
    }

    @Synchronized
    fun snapshots(devices: List<EspDeviceEntity>, now: Long = System.currentTimeMillis()): List<RelayPowerSnapshot> {
        val result = mutableListOf<RelayPowerSnapshot>()
        devices.forEach { device ->
            val names = device.relayNames.split(',')
            repeat(device.relayCount.coerceAtLeast(0)) { index ->
                val name = names.getOrNull(index)?.trim().orEmpty().ifBlank { "Relay ${index + 1}" }
                val watt = getWatt(device.id, index)
                val isOn = prefs.getBoolean(key(device.id, index, "on"), false)
                val start = prefs.getLong(key(device.id, index, "since"), 0L)
                val accumulated = prefs.getFloat(key(device.id, index, "total_wh"), 0f).toDouble()
                val liveWh = if (isOn && start > 0L && now >= start) watt * (now - start) / 3_600_000.0 else 0.0
                val energy = accumulated + liveWh
                result += RelayPowerSnapshot(device.id, index, name, watt, isOn, energy, energy / 1000.0 * tariff(), start)
            }
        }
        return result
    }

    @Synchronized
    fun resetAll(devices: List<EspDeviceEntity>, now: Long = System.currentTimeMillis()) {
        val editor = prefs.edit()
        devices.forEach { device ->
            repeat(device.relayCount.coerceAtLeast(0)) { index ->
                editor.putFloat(key(device.id, index, "total_wh"), 0f)
                if (prefs.getBoolean(key(device.id, index, "on"), false)) {
                    // Mulai ulang baseline sesi aktif agar konsumsi sebelum reset tidak ikut dihitung.
                    editor.putLong(key(device.id, index, "since"), now)
                }
            }
        }
        editor.putString("history", "[]").apply()
    }

    @Synchronized
    fun recentSessions(limit: Int = 20): List<PowerSession> {
        val array = runCatching { JSONArray(prefs.getString("history", "[]")) }.getOrElse { JSONArray() }
        val result = mutableListOf<PowerSession>()
        for (i in (array.length() - 1 downTo 0)) {
            val item = array.optJSONObject(i) ?: continue
            result += PowerSession(
                item.optLong("deviceId"), item.optInt("relayIndex"), item.optString("relayName"),
                item.optDouble("watt"), item.optDouble("energyWh"), item.optLong("startedAt"), item.optLong("endedAt")
            )
            if (result.size >= limit) break
        }
        return result
    }

    private fun appendSession(session: PowerSession) {
        val array = runCatching { JSONArray(prefs.getString("history", "[]")) }.getOrElse { JSONArray() }
        array.put(JSONObject().apply {
            put("deviceId", session.deviceId)
            put("relayIndex", session.relayIndex)
            put("relayName", session.relayName)
            put("watt", session.watt)
            put("energyWh", session.energyWh)
            put("startedAt", session.startedAt)
            put("endedAt", session.endedAt)
        })
        while (array.length() > HISTORY_LIMIT) array.remove(0)
        prefs.edit().putString("history", array.toString()).apply()
    }
}
