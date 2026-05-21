package com.snapwork.weatherapp.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying validity and boundary checks for the shared Validator utility.
 */
class ValidatorTest {

    @Test
    fun isValidEmail_returns_true_for_correct_formats() {
        assertTrue(Validator.isValidEmail("test@skycast.com"))
        assertTrue(Validator.isValidEmail("user.name+tag@example.co.uk"))
        assertTrue(Validator.isValidEmail("info@sub.domain.org"))
    }

    @Test
    fun isValidEmail_returns_false_for_incorrect_formats() {
        assertFalse(Validator.isValidEmail("test"))
        assertFalse(Validator.isValidEmail("test@"))
        assertFalse(Validator.isValidEmail("test@com"))
        assertFalse(Validator.isValidEmail("@skycast.com"))
        assertFalse(Validator.isValidEmail("test @skycast.com"))
        assertFalse(Validator.isValidEmail(null))
        assertFalse(Validator.isValidEmail(""))
    }

    @Test
    fun isValidPassword_returns_true_for_valid_lengths() {
        assertTrue(Validator.isValidPassword("123456"))
        assertTrue(Validator.isValidPassword("superSecurePassword99"))
    }

    @Test
    fun isValidPassword_returns_false_for_short_lengths() {
        assertFalse(Validator.isValidPassword("12345"))
        assertFalse(Validator.isValidPassword("1"))
        assertFalse(Validator.isValidPassword(""))
        assertFalse(Validator.isValidPassword(null))
    }
}
