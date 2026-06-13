package com.ikerfah.sahmy.data

import com.ikerfah.sahmy.data.model.Deal
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory implementation backed by [SeedData]. Fully demoable with no
 * backend — the fallback for "present offline when a backend isn't ready".
 */
class OfflineDealRepository : DealRepository {

    private val _deals = MutableStateFlow(SeedData.deals())
    override val deals: StateFlow<List<Deal>> = _deals.asStateFlow()

    override val currentInvestorId: String = CURRENT_INVESTOR_ID

    override suspend fun refresh() { /* seed data already loaded */ }

    override suspend fun fundDeal(dealId: String, investorId: String) =
        mutate(dealId) { DealEngine.fund(it, investorId) }

    override suspend fun confirmReceipt(dealId: String) =
        mutate(dealId) { DealEngine.investorConfirmsReceipt(it) }

    override suspend fun simulateSmeTransfer(dealId: String) =
        mutate(dealId) { DealEngine.smeMarksTransferred(it) }

    override suspend fun releaseFunds(dealId: String) =
        mutate(dealId) { DealEngine.release(it) }

    override suspend fun raiseDispute(dealId: String) =
        mutate(dealId) { DealEngine.dispute(it) }

    private suspend fun mutate(dealId: String, transform: (Deal) -> Deal) {
        delay(250) // tiny latency so loading states are exercised in the demo
        _deals.update { list ->
            list.map { if (it.id == dealId) transform(it) else it }
        }
    }
}
