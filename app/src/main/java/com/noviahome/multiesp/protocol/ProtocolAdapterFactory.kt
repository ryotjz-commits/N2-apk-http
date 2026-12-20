package com.noviahome.multiesp.protocol

import com.noviahome.multiesp.EspDeviceEntity
import com.noviahome.multiesp.SecureStorage

/** Creates the Cloudflare transport used directly or as the LocalFirst fallback. */
object ProtocolAdapterFactory {
    fun create(device: EspDeviceEntity): CloudflareHttpAdapter {
        val names = device.relayNames.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        val pins = device.blynkVirtualPins.split(',').map { it.trim() }
        val mappings = (0 until device.relayCount).map { index ->
            RelayMapping(names.getOrNull(index) ?: "Relay ${index + 1}", pins.getOrNull(index).orEmpty())
        }
        val token = runCatching { SecureStorage.decrypt(device.blynkTokenEncrypted) }.getOrDefault("")
        val config = DeviceConnectionConfig(
            deviceId = device.deviceId,
            relayMappings = mappings,
            cloudflareBaseUrl = device.mqttHost.trim(),
            cloudflareAppToken = token
        )
        return CloudflareHttpAdapter(config)
    }
}
