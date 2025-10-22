package com.exirom.poc.psppoc.api.dto

data class PaymentRequest(
    val merchantId: String,
    val amount: Long,
    val currency: String,
    val cardNumber: String,
    val expiry: String,   // MM/YY
    val cvv: String,
    val idempotencyKey: String? = null
)