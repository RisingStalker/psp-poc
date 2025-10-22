package com.exirom.poc.psppoc.core

import org.springframework.stereotype.Service

@Service
class RoutingService {
    // Sum BIN digits; even -> ACQUIRER_A, odd -> ACQUIRER_B
    fun route(bin: String): String {
        val sum = bin.map { it.digitToInt() }.sum()
        return if (sum % 2 == 0) "ACQUIRER_A" else "ACQUIRER_B"
    }
}
