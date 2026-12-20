package com.noviahome.multiesp.protocol

/** Uses local AP/LAN first and cloud as fallback. */
class LocalFirstAdapter(
    private val local: LocalHttpAdapter,
    private val cloud: CloudflareHttpAdapter
) : ProtocolAdapter {
    override suspend fun connect(): Result<Unit> = local.connect()
    override suspend fun publish(relayIndex: Int, value: Boolean): Result<Unit> =
        local.publish(relayIndex, value).recoverCatching { cloud.connect().getOrThrow(); cloud.publish(relayIndex, value).getOrThrow() }
    override suspend fun read(relayIndex: Int): Result<String> =
        local.read(relayIndex).recoverCatching { cloud.connect().getOrThrow(); cloud.read(relayIndex).getOrThrow() }
    override suspend fun disconnect() { local.disconnect(); cloud.disconnect() }
}
