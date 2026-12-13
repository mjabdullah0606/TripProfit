package com.tripprofit.app.core.util

import java.math.BigDecimal
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/** Formats [amount] with a currency [symbol], e.g. `$1,234.50` or `-$3.20`. */
fun formatMoney(symbol: String, amount: Double): String {
    val safeAmount = if (amount.isFinite()) amount else 0.0
    val isNegative = (safeAmount * 100.0).roundToLong() < 0L
    val sign = if (isNegative) "-" else ""
    return String.format(Locale.getDefault(), "%s%s%,.2f", sign, symbol, abs(safeAmount))
}

/** Plain-text representation of [value] for editing, without exponent notation or trailing zeros. */
fun formatEditableNumber(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()

/**
 * Parses user input into a finite, non-negative number. Accepts both `.` and `,` as the decimal
 * separator. Returns null when the input is not valid.
 */
fun parseNonNegativeNumber(input: String): Double? =
    input.trim()
        .replace(',', '.')
        .toDoubleOrNull()
        ?.takeIf { it.isFinite() && it >= 0.0 }
