package com.exirom.poc.psppoc.core

import com.exirom.poc.psppoc.api.dto.PaymentRequest
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.springframework.stereotype.Component

/**
 * Simple in-memory data store for transaction records.
 * Fulfills assignment requirement #4 (Mock Data Storage)
 */
data class TxRecord(
    val transactionId: String,
    val merchantId: String,
    val maskedCard: String,
    val amount: Long,
    val currency: String,
    val status: String,              // Pending | Approved | Denied
    val acquirer: String? = null,
    val createdAt: Instant = Instant.now()
)

@Component
class TxStore {

    // transactionId -> record
    private val txById = ConcurrentHashMap<String, TxRecord>()

    // optional idempotency key -> transactionId
    private val txByKey = ConcurrentHashMap<String, String>()

    /** Mask card before storing (e.g., 411111******1111). */
    private fun maskCard(card: String): String {
        val digits = card.filter(Char::isDigit)
        return if (digits.length > 10)
            digits.take(6) + "******" + digits.takeLast(4)
        else "****"
    }

    /** Creates a Pending record (idempotent if key provided). */
    fun createPending(req: PaymentRequest): TxRecord {
        val existing = req.idempotencyKey?.let { txByKey[it] }?.let { txById[it] }
        if (existing != null) return existing

        val id = UUID.randomUUID().toString()
        val record = TxRecord(
            transactionId = id,
            merchantId = req.merchantId,
            maskedCard = maskCard(req.cardNumber),
            amount = req.amount,
            currency = req.currency,
            status = "Pending"
        )
        txById[id] = record
        if (req.idempotencyKey != null) txByKey[req.idempotencyKey] = id
        return record
    }

    /** Updates status after acquirer decision. */
    fun updateStatus(id: String, newStatus: String, acquirer: String?): TxRecord {
        val old = txById[id] ?: error("Transaction not found")
        val updated = old.copy(status = newStatus, acquirer = acquirer)
        txById[id] = updated
        return updated
    }

    /** Retrieve record for inspection (debug/test). */
    fun getById(id: String): TxRecord? = txById[id]
}
