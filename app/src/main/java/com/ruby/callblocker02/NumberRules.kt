package com.ruby.callblocker02

/** Logic thuần (không phụ thuộc Android) để dễ kiểm thử. */
object NumberRules {

    /** Đưa số về dạng nội địa Việt Nam: +842812345678 -> 02812345678. */
    fun normalize(raw: String): String {
        val trimmed = raw.trim()
        val digits = trimmed.filter { it.isDigit() }
        return when {
            digits.isEmpty() -> ""
            trimmed.startsWith("+84") && digits.startsWith("84") -> "0" + digits.drop(2)
            digits.startsWith("0084") -> "0" + digits.drop(4)
            else -> digits
        }
    }

    /** Số cố định Việt Nam bắt đầu bằng 02 (di động là 03/05/07/08/09). */
    fun startsWith02(raw: String): Boolean = normalize(raw).startsWith("02")

    /**
     * Quyết định chặn hay không.
     * allowList: các số hoặc tiền tố luôn được phép (vd: 0243xxxxxxx hoặc 024).
     */
    fun shouldBlock(raw: String, allowList: List<String>): Boolean {
        val n = normalize(raw)
        if (!n.startsWith("02")) return false
        return allowList.map { normalize(it) }
            .filter { it.isNotEmpty() }
            .none { n.startsWith(it) }
    }
}
