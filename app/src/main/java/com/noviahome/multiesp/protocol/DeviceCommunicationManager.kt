package com.noviahome.multiesp.protocol

import com.noviahome.multiesp.EspDeviceEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/** Serializes adapter creation/use per manager and keeps one session per saved device. */
class DeviceCommunicationManager(private val localAddress: String = "192.168.4.1") {
    private val adapters = ConcurrentHashMap<Long, ProtocolAdapter>()
    private val adapterSignatures = ConcurrentHashMap<Long, String>()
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
                val cloud = cloudAdapter(device)
                cloud.writeAutomationPin(pinNumber, value).getOrThrow()
            }
        }

    suspend fun readAutomationPin(device: EspDeviceEntity, pinNumber: Int): Result<String> =
        lockFor(device.id).withLock {
            runCatching {
                val cloud = cloudAdapter(device)
                cloud.readAutomationPin(pinNumber).getOrThrow()
            }
        }

    private fun cloudAdapter(device: EspDeviceEntity) = ProtocolAdapterFactory.create(device)

    private suspend fun adapterFor(device: EspDeviceEntity): ProtocolAdapter {
        val signature = listOf(localAddress, device.deviceId, device.relayCount, device.relayNames,
            device.mqttHost, device.blynkTokenEncrypted, device.protocol).joinToString("|")
        val current = adapters[device.id]
        if (current != null && adapterSignatures[device.id] == signature) return current
        if (current != null) {
            adapters.remove(device.id)?.disconnect()
            adapterSignatures.remove(device.id)
        }
        val local = LocalHttpAdapter(localAddress, device.relayCount)
        val selected: ProtocolAdapter = if (local.connect().isSuccess) {
            LocalFirstAdapter(local, cloudAdapter(device))
        } else {
            cloudAdapter(device).also { it.connect().getOrThrow() }
        }
        adapters[device.id] = selected
        adapterSignatures[device.id] = signature
        return selected
    }

    suspend fun disconnect(deviceId: Long) = lockFor(deviceId).withLock {
        adapters.remove(deviceId)?.disconnect()
        adapterSignatures.remove(deviceId)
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
