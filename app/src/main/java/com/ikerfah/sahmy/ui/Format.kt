package com.ikerfah.sahmy.ui

import java.util.Locale

/** Compact euro formatting used across the investor UI. */
fun money(amount: Double): String {
    val rounded = amount.toLong()
    return when {
        rounded >= 1_000_000 -> String.format(Locale.UK, "€%.1fM", amount / 1_000_000)
        rounded >= 1_000 -> String.format(Locale.UK, "€%,d", rounded)
        else -> String.format(Locale.UK, "€%,d", rounded)
    }
}

/** Full euro amount with thousands separators (e.g. €100,000). */
fun moneyFull(amount: Double): String =
    String.format(Locale.UK, "€%,d", amount.toLong())
