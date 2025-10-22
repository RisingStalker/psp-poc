package com.exirom.poc.psppoc.core

import com.exirom.poc.psppoc.acquirer.AcquirerRegistry
import com.exirom.poc.psppoc.api.dto.PaymentRequest
import com.exirom.poc.psppoc.api.dto.PaymentResponse
import org.springframework.stereotype.Service

@Service
class PaymentService(
    private val store: TxStore,
    private val routing: RoutingService,
    private val registry: AcquirerRegistry
) {
    suspend fun process(req: PaymentRequest): PaymentResponse {
        require(req.merchantId.isNotBlank()) { "merchantId is required" }
        require(req.amount > 0) { "amount must be > 0" }
        require(req.currency.isNotBlank()) { "currency is required" }
        require(req.cardNumber.isNotBlank()) { "cardNumber is required" }
        require(Luhn.isValid(req.cardNumber)) { "Invalid card number (Luhn failed)" }

        val rec = store.createPending(req.merchantId, req.idempotencyKey)

        val acquirerId = routing.route(Luhn.bin(req.cardNumber))
        val acquirer = registry.get(acquirerId)

        val ok = acquirer.authorize(req)
        val status = if (ok) "Approved" else "Denied"

        val saved = store.update(rec.id, status, acquirerId)
        return PaymentResponse(saved.id, saved.status, saved.acquirer, "Processed")
    }
}
