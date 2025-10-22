package com.exirom.poc.psppoc.acquirer

import com.exirom.poc.psppoc.api.dto.PaymentRequest

interface Acquirer {
    val id: String
    suspend fun authorize(req: PaymentRequest): Boolean // true = approve
}
