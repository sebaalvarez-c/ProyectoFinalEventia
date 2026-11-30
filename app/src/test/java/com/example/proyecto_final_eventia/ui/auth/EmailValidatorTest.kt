package com.example.proyecto_final_eventia.ui.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailValidatorTest {
    @Test fun acceptsWellFormedEmail() = assertTrue(isValidEmail("ana@eventia.test"))
    @Test fun rejectsAddressWithoutAtSign() = assertFalse(isValidEmail("ana.eventia.test"))
    @Test fun rejectsAddressWithoutDomainSuffix() = assertFalse(isValidEmail("ana@eventia"))
    @Test fun rejectsEmbeddedWhitespace() = assertFalse(isValidEmail("ana @eventia.test"))
    @Test fun trimsOuterWhitespace() = assertTrue(isValidEmail("  Ana@Eventia.test  "))
}
