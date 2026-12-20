package com.noviahome.multiesp.protocol

import com.noviahome.multiesp.EspDeviceEntity
import com.noviahome.multiesp.N2_HTTP
import com.noviahome.multiesp.SecureStorage

object ProtocolAdapterFactory {
    fun create(device: EspDeviceEntity): ProtocolAdapter {
        val config = DeviceConnectionConfig(
            deviceId = device.deviceId,
            protocol = device.protocol,
            localBaseUrl = device.localBaseUrl,
            cloudflareBaseUrl = device.cloudflareBaseUrl,
            cloudflareAppToken = runCatching { SecureStorage.decrypt(device.cloudflareAppTokenEncrypted) }.getOrDefault("")
        )
        return when (device.protocol) {
            N2_HTTP -> N2HttpAdapter(config)
            else -> error("Protokol tidak dikenal: ${device.protocol}. Pilih N2 HTTP + Cloudflare.")
        }
    }
}
