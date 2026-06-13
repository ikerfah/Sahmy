package com.ikerfah.sahmy.data

import com.ikerfah.sahmy.data.model.Deal
import kotlinx.coroutines.flow.StateFlow

/**
 * Single seam between the UI and whatever backend is wired in.
 *
 * [OfflineDealRepository] keeps everything in memory with seed data so the
 * investor flow is fully demoable with no backend. [SupabaseDealRepository]
 * implements the same contract against Supabase. Swap them in [AppContainer]
 * via [AppConfig.useOffline] — nothing else in the app changes.
 */
interface DealRepository {

    /** Live list of all deals the current investor can see/act on. */
    val deals: StateFlow<List<Deal>>

    /**
     * Id of the investor acting in this session. Constant offline; the
     * authenticated `auth.uid()` once signed in online (so RLS + "my
     * investments" filtering line up).
     */
    val currentInvestorId: String

    /** Initial load (no-op for offline). Safe to call repeatedly. */
    suspend fun refresh()

    /** approved -> FUNDS_IN_ESCROW. Pays into platform escrow (faked). */
    suspend fun fundDeal(dealId: String, investorId: String)

    /** Investor confirms equity received (one half of dual confirmation). */
    suspend fun confirmReceipt(dealId: String)

    /** Demo helper: simulate the SME marking equity as transferred. */
    suspend fun simulateSmeTransfer(dealId: String)

    /** EQUITY_CONFIRMED -> COMPLETED, releasing funds minus the 3% fee. */
    suspend fun releaseFunds(dealId: String)

    /** Raise a conflict on an in-escrow deal -> DISPUTED. */
    suspend fun raiseDispute(dealId: String)
}
