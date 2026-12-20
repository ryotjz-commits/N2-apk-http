package com.noviahome.multiesp.protocol

import com.noviahome.multiesp.EspDeviceEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/** Serializes adapter creation/use per manager and keeps one session per saved device. */
class DeviceCommunicationManager {
    private val adapters = ConcurrentHashMap<Long, ProtocolAdapter>()
    private val deviceLocks = ConcurrentHashMap<Long, Mutex>()
    private fun lockFor(deviceId: Long) = deviceLocks.getOrPut(deviceId) { Mutex() }

    suspend fun setRelay(device: EspDeviceEntity, relayIndex: Int, value: Boolean): Result<Unit> =
        lockFor(device.id).withLock {
            runCatching {
                val adapter = adapterFor(device)
                adapter.publish(relayIndex, value).getOrThrow()
            }
        }

    suspend fun readRelay(device: EspDeviceEntity, relayIndex: Int): Result<String> =
        lockFor(device.id).withLock {
            runCatching {
                val adapter = adapterFor(device)
                adapter.read(relayIndex).getOrThrow()
            }
        }


    suspend fun writeAutomationPin(device: EspDeviceEntity, pinNumber: Int, value: String): Result<Unit> =
        lockFor(device.id).withLock {
            runCatching {
                val adapter = adapterFor(device)
                val cloud = adapter as? CloudflareHttpAdapter
                    ?: error("Otomatisasi hanya tersedia untuk koneksi Cloudflare HTTP API")
                cloud.writeAutomationPin(pinNumber, value).getOrThrow()
            }
        }

    suspend fun readAutomationPin(device: EspDeviceEntity, pinNumber: Int): Result<String> =
        lockFor(device.id).withLock {
            runCatching {
                val adapter = adapterFor(device)
                val cloud = adapter as? CloudflareHttpAdapter
                    ?: error("Otomatisasi hanya tersedia untuk koneksi Cloudflare HTTP API")
                cloud.readAutomationPin(pinNumber).getOrThrow()
            }
        }

    private suspend fun adapterFor(device: EspDeviceEntity): ProtocolAdapter {
        adapters[device.id]?.let { return it }
        val adapter = ProtocolAdapterFactory.create(device)
        adapter.connect().getOrThrow()
        adapters[device.id] = adapter
        return adapter
    }

    suspend fun disconnect(deviceId: Long) = lockFor(deviceId).withLock {
        adapters.remove(deviceId)?.disconnect()
    }

    /** Disconnect sessions for records removed from Room. */
    suspend fun retainDevices(existingIds: Set<Long>) {
        val removed = adapters.keys.filterNot(existingIds::contains)
        removed.forEach { id -> disconnect(id) }
    }

    suspend fun disconnectAll() {
        adapters.keys.toList().forEach { id -> disconnect(id) }
    }
}
