package com.ruby.callblocker02

/** Logic thuần (không phụ thuộc Android) để dễ kiểm thử. */
object NumberRules {

    /** Mục trong danh sách cho phép ngắn hơn mức này (vd "0", "02") bị bỏ qua để không vô tình tắt chặn. */
    const val MIN_ALLOW_LENGTH = 3

    /** Đưa số về dạng nội địa Việt Nam: +842812345678 -> 02812345678. */
    fun normalize(raw: String): String {
        val trimmed = raw.trim()
        val digits = trimmed.filter { it.isDigit() }
        return when {
            digits.isEmpty() -> ""
            trimmed.startsWith("+84") && digits.startsWith("84") -> national(digits.drop(2))
            digits.startsWith("0084") -> national(digits.drop(4))
            // Dạng quốc tế thiếu dấu +: 842812345678 (số nội địa luôn bắt đầu bằng 0 nên không nhầm)
            digits.startsWith("84") && digits.length >= 11 -> national(digits.drop(2))
            else -> digits
        }
    }

    /** Ghép số 0 đầu, bỏ số 0 thừa nếu có: "028..." hoặc "28..." đều thành "028...". */
    private fun national(rest: String): String =
        if (rest.isEmpty()) "" else "0" + rest.removePrefix("0")

    /** Số cố định Việt Nam bắt đầu bằng 02 (di động là 03/05/07/08/09). */
    fun startsWith02(raw: String): Boolean = normalize(raw).startsWith("02")

    /** Mục danh sách cho phép hợp lệ: đủ dài sau khi chuẩn hóa. */
    fun isValidAllowEntry(entry: String): Boolean = normalize(entry).length >= MIN_ALLOW_LENGTH

    /**
     * Quyết định chặn hay không.
     * allowList: các số hoặc tiền tố luôn được phép (vd: 0243xxxxxxx hoặc 024).
     * Mục quá ngắn (dưới [MIN_ALLOW_LENGTH] chữ số) bị bỏ qua.
     */
    fun shouldBlock(raw: String, allowList: List<String>): Boolean {
        val n = normalize(raw)
        if (!n.startsWith("02")) return false
        return allowList.map { normalize(it) }
            .filter { it.length >= MIN_ALLOW_LENGTH }
            .none { n.startsWith(it) }
    }
}
