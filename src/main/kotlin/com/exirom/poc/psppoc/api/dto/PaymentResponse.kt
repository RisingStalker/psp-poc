package com.exirom.poc.psppoc.api.dto

data class PaymentResponse(
    val transactionId: String,
    val status: String,   // Pending|Approved|Denied
    val acquirer: String?,
    val message: String
)

data class ErrorResponse(val error: String)