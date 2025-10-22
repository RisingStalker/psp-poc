package com.exirom.poc.psppoc.core

object Luhn {
    fun isValid(card: String): Boolean {
        val digits = card.filter { it.isDigit() }.map { it.digitToInt() }
        if (digits.size < 12) return false
        val sum = digits.reversed().mapIndexed { i, d ->
            if (i % 2 == 1) {
                val x = d * 2
                if (x > 9) x - 9 else x
            } else d
        }.sum()
        return sum % 10 == 0
    }

    fun bin(card: String): String = card.filter(Char::isDigit).take(6)

    fun lastDigit(card: String): Int =
        card.filter(Char::isDigit).lastOrNull()?.digitToInt() ?: 0
}