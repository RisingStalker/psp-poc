package com.exirom.poc.psppoc.acquirer

import org.springframework.stereotype.Component

@Component
class AcquirerRegistry(acquirers: List<Acquirer>) {
    private val map = acquirers.associateBy { it.id }
    fun get(id: String): Acquirer = map[id] ?: error("Unknown acquirer: $id")
}
