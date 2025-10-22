package com.exirom.poc.psppoc.api

import com.exirom.poc.psppoc.api.dto.ErrorResponse
import com.exirom.poc.psppoc.api.dto.PaymentRequest
import com.exirom.poc.psppoc.core.PaymentService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/payments")
class PaymentController(private val service: PaymentService) {

    @PostMapping("/authorize")
    suspend fun authorize(@RequestBody req: PaymentRequest): ResponseEntity<Any> =
        try {
            ResponseEntity.ok(service.process(req))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(ErrorResponse(e.message ?: "Bad request"))
        }
}
