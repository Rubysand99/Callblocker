package com.ruby.callblocker02

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberRulesTest {
    @Test fun normalizeInternational() {
        assertEquals("02918999166", NumberRules.normalize("+842918999166"))
        assertEquals("02812345678", NumberRules.normalize("+84 28 1234 5678"))
        assertEquals("02812345678", NumberRules.normalize("0084281234 5678"))
        assertEquals("0912345678", NumberRules.normalize("0912 345 678"))
    }

    @Test fun blocksLandline02() {
        assertTrue(NumberRules.shouldBlock("02918999166", emptyList()))
        assertTrue(NumberRules.shouldBlock("+842438123456", emptyList()))
    }

    @Test fun keepsMobile() {
        assertFalse(NumberRules.shouldBlock("0912345678", emptyList()))
        assertFalse(NumberRules.shouldBlock("+84912345678", emptyList()))
        assertFalse(NumberRules.shouldBlock("", emptyList()))
    }

    @Test fun allowListWins() {
        assertFalse(NumberRules.shouldBlock("02438123456", listOf("024")))
        assertFalse(NumberRules.shouldBlock("+842438123456", listOf("02438123456")))
        assertTrue(NumberRules.shouldBlock("02838123456", listOf("024")))
    }
}
