package com.exirom.poc.psppoc.core

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.springframework.stereotype.Component

data class TxRecord(
    val id: String,
    val merchantId: String,
    val status: String,
    val acquirer: String? = null
)

@Component
class TxStore {
    private val byId = ConcurrentHashMap<String, TxRecord>()
    private val byKey = ConcurrentHashMap<String, String>() // idempotencyKey -> txId

    fun createPending(merchantId: String, idempotencyKey: String?): TxRecord {
        val existing = idempotencyKey?.let { byKey[it] }?.let { byId[it] }
        if (existing != null) return existing
        val id = UUID.randomUUID().toString()
        val rec = TxRecord(id, merchantId, "Pending")
        byId[id] = rec
        if (idempotencyKey != null) byKey[idempotencyKey] = id
        return rec
    }

    fun update(id: String, status: String, acquirer: String?): TxRecord {
        val updated = byId[id]!!.copy(status = status, acquirer = acquirer)
        byId[id] = updated
        return updated
    }

    fun get(id: String): TxRecord? = byId[id]
}
