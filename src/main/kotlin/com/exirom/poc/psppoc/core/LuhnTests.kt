package com.exirom.poc.psppoc.core

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class LuhnTests {
    @Test fun validCard()   { assertTrue(Luhn.isValid("4111111111111111")) }
    @Test fun invalidCard() { assertFalse(Luhn.isValid("4111111111111112")) }
}
