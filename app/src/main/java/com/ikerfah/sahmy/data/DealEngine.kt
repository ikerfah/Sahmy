package com.ikerfah.sahmy.data

import com.ikerfah.sahmy.data.model.Deal
import com.ikerfah.sahmy.data.model.DealStatus
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Pure escrow state-machine transitions, shared by both the offline and
 * Supabase repositories so online/offline behaviour stays identical.
 */
object DealEngine {

    /** Funding deadline window once money is in escrow (demo: 7 days). */
    private const val ESCROW_WINDOW_DAYS = 7L

    /** approved -> investor accepts & pays -> FUNDS_IN_ESCROW. Locks the deal. */
    fun fund(deal: Deal, investorId: String, now: Instant = Instant.now()): Deal {
        require(deal.status == DealStatus.APPROVED) { "Deal is not open for funding" }
        return deal.copy(
            status = DealStatus.FUNDS_IN_ESCROW,
            investorId = investorId,
            platformFee = deal.computedFee,
            fundedAt = now.toString(),
            deadline = now.plus(ESCROW_WINDOW_DAYS, ChronoUnit.DAYS).toString(),
        )
    }

    /** SME marks equity transferred; settles if the investor has already confirmed. */
    fun smeMarksTransferred(deal: Deal): Deal =
        settleIfDualConfirmed(deal.copy(smeConfirmedEquity = true))

    /** Investor confirms equity received; settles if the SME has already confirmed. */
    fun investorConfirmsReceipt(deal: Deal): Deal =
        settleIfDualConfirmed(deal.copy(investorConfirmedReceipt = true))

    /** EQUITY_CONFIRMED -> platform releases funds minus fee -> COMPLETED. */
    fun release(deal: Deal): Deal {
        require(deal.status == DealStatus.EQUITY_CONFIRMED) { "Equity not yet confirmed" }
        return deal.copy(status = DealStatus.COMPLETED, platformFee = deal.computedFee)
    }

    /** Either party raises a conflict -> DISPUTED. */
    fun dispute(deal: Deal): Deal {
        require(deal.status == DealStatus.FUNDS_IN_ESCROW) { "Nothing to dispute" }
        return deal.copy(status = DealStatus.DISPUTED)
    }

    /** Timeout or cancel before equity confirmation -> REFUNDED. */
    fun refund(deal: Deal): Deal =
        deal.copy(status = DealStatus.REFUNDED, investorConfirmedReceipt = false)

    private fun settleIfDualConfirmed(deal: Deal): Deal =
        if (deal.smeConfirmedEquity && deal.investorConfirmedReceipt) {
            deal.copy(status = DealStatus.EQUITY_CONFIRMED)
        } else deal
}
