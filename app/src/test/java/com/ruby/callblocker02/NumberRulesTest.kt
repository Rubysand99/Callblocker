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

    @Test fun normalizeEdgeCases() {
        // Số 0 thừa sau mã quốc gia
        assertEquals("02812345678", NumberRules.normalize("+84 028 1234 5678"))
        // Thiếu dấu +
        assertEquals("02812345678", NumberRules.normalize("842812345678"))
        assertEquals("0912345678", NumberRules.normalize("84912345678"))
        // Ký tự phân cách
        assertEquals("02438123456", NumberRules.normalize("(024) 3812-3456"))
        // Rỗng / không có chữ số
        assertEquals("", NumberRules.normalize(""))
        assertEquals("", NumberRules.normalize("+"))
        assertEquals("", NumberRules.normalize("+84"))
    }

    @Test fun blocksLandline02() {
        assertTrue(NumberRules.shouldBlock("02918999166", emptyList()))
        assertTrue(NumberRules.shouldBlock("+842438123456", emptyList()))
        assertTrue(NumberRules.shouldBlock("842438123456", emptyList()))
        assertTrue(NumberRules.shouldBlock("+84 024 3812 3456", emptyList()))
    }

    @Test fun keepsMobile() {
        assertFalse(NumberRules.shouldBlock("0912345678", emptyList()))
        assertFalse(NumberRules.shouldBlock("+84912345678", emptyList()))
        assertFalse(NumberRules.shouldBlock("84912345678", emptyList()))
        assertFalse(NumberRules.shouldBlock("", emptyList()))
    }

    @Test fun allowListWins() {
        assertFalse(NumberRules.shouldBlock("02438123456", listOf("024")))
        assertFalse(NumberRules.shouldBlock("+842438123456", listOf("02438123456")))
        assertTrue(NumberRules.shouldBlock("02838123456", listOf("024")))
        assertFalse(NumberRules.shouldBlock("02438123456", listOf("+8424")))
    }

    @Test fun tooShortAllowEntriesAreIgnored() {
        // "0" và "02" sẽ cho qua mọi số 02 -> phải bị bỏ qua
        assertTrue(NumberRules.shouldBlock("02438123456", listOf("0")))
        assertTrue(NumberRules.shouldBlock("02438123456", listOf("02")))
        assertTrue(NumberRules.shouldBlock("02438123456", listOf("abc", "")))
    }

    @Test fun validAllowEntry() {
        assertTrue(NumberRules.isValidAllowEntry("024"))
        assertTrue(NumberRules.isValidAllowEntry("02838123456"))
        assertTrue(NumberRules.isValidAllowEntry("+8424"))
        assertFalse(NumberRules.isValidAllowEntry("0"))
        assertFalse(NumberRules.isValidAllowEntry("02"))
        assertFalse(NumberRules.isValidAllowEntry("abc"))
    }
}
