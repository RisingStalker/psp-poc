package com.exirom.poc.psppoc.acquirer

import com.exirom.poc.psppoc.api.dto.PaymentRequest
import com.exirom.poc.psppoc.core.Luhn
import org.springframework.stereotype.Component

@Component
class AcquirerA : Acquirer {
    override val id = "ACQUIRER_A"
    override suspend fun authorize(req: PaymentRequest): Boolean =
        Luhn.lastDigit(req.cardNumber) % 2 == 0
}
