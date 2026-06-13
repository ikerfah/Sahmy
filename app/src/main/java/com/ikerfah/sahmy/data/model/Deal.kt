package com.ikerfah.sahmy.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Escrow / deal lifecycle. Investor-relevant states are surfaced in the deal room
 * as a progress tracker. Shariah framing: equity musharakah, never interest/loan.
 */
@Serializable
enum class DealStatus {
    @SerialName("draft") DRAFT,
    @SerialName("under_review") UNDER_REVIEW,
    @SerialName("approved") APPROVED,
    @SerialName("rejected") REJECTED,
    @SerialName("funds_in_escrow") FUNDS_IN_ESCROW,
    @SerialName("equity_confirmed") EQUITY_CONFIRMED,
    @SerialName("completed") COMPLETED,
    @SerialName("refunded") REFUNDED,
    @SerialName("disputed") DISPUTED;

    val isLiveForInvestor: Boolean get() = this == APPROVED
    val isInEscrowFlow: Boolean
        get() = this in setOf(FUNDS_IN_ESCROW, EQUITY_CONFIRMED, COMPLETED, DISPUTED, REFUNDED)
}

/**
 * Advisory screening flag attached to an application. Matches the backend
 * jsonb shape `{code, label, detail, severity}` where severity is "pass"|"warn".
 */
@Serializable
data class DealFlag(
    val code: String = "",
    val label: String,
    val detail: String = "",
    val severity: String = "pass",
) {
    val passed: Boolean get() = severity.equals("pass", ignoreCase = true)
    val reason: String get() = detail
}

/** A single SME funding deal, matched 1:1 with one investor (no syndication). */
@Serializable
data class Deal(
    val id: String,
    @SerialName("sme_name") val smeName: String,
    val sector: String,
    val country: String,
    @SerialName("years_in_operation") val yearsInOperation: Int,
    @SerialName("amount_requested") val amountRequested: Double,
    @SerialName("equity_offered") val equityOffered: Double,
    @SerialName("use_of_funds") val useOfFunds: String,
    val pitch: String,
    val revenue: Double,
    @SerialName("net_profit") val netProfit: Double,
    @SerialName("total_assets") val totalAssets: Double,
    @SerialName("interest_bearing_debt") val interestBearingDebt: Double = 0.0,
    @SerialName("interest_income") val interestIncome: Double = 0.0,
    val flags: List<DealFlag> = emptyList(),
    @SerialName("shariah_status") val shariahStatus: String = "compliant",
    val status: DealStatus = DealStatus.APPROVED,
    @SerialName("investor_id") val investorId: String? = null,
    @SerialName("platform_fee") val platformFee: Double = 0.0,
    @SerialName("sme_confirmed_equity") val smeConfirmedEquity: Boolean = false,
    @SerialName("investor_confirmed_receipt") val investorConfirmedReceipt: Boolean = false,
    // timestamptz, ISO-8601 string (e.g. "2026-06-27T11:10:16Z"); null until funded.
    @SerialName("deadline") val deadline: String? = null,
    @SerialName("funded_at") val fundedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
) {
    /** Implied pre-money valuation from the equity split. */
    val impliedValuation: Double
        get() = if (equityOffered > 0) amountRequested / (equityOffered / 100.0) else 0.0

    val isShariahCompliant: Boolean get() = shariahStatus == "compliant"

    /** 3% platform service fee, taken on release. */
    val computedFee: Double get() = amountRequested * 0.03
    val payoutToSme: Double get() = amountRequested - computedFee
}
