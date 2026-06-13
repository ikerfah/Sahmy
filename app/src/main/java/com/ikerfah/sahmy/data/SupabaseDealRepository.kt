package com.ikerfah.sahmy.data

import android.util.Log
import com.ikerfah.sahmy.data.model.Deal
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * Online implementation against Supabase Postgres (PostgREST). Reuses the
 * exact same [DealEngine] transitions as the offline repo, then persists the
 * changed columns. Reads/writes are governed by Row Level Security.
 */
class SupabaseDealRepository(
    private val supabase: SupabaseClient,
    private val investorEmail: String,
    private val investorPassword: String,
    private val scope: CoroutineScope,
    private val table: String = "deals",
) : DealRepository {

    private val _deals = MutableStateFlow<List<Deal>>(emptyList())
    override val deals: StateFlow<List<Deal>> = _deals.asStateFlow()

    @Volatile private var isOnline: Boolean = false
    @Volatile private var realtimeStarted: Boolean = false

    @Volatile
    private var investorId: String = CURRENT_INVESTOR_ID
    override val currentInvestorId: String get() = investorId

    override suspend fun refresh() {
        try {
            if (supabase.auth.currentUserOrNull() == null) {
                supabase.auth.signInWith(Email) {
                    email = investorEmail
                    password = investorPassword
                }
            }
            supabase.auth.currentUserOrNull()?.id?.let { investorId = it }
            _deals.value = supabase.from(table).select().decodeList<Deal>()
            isOnline = true
            startRealtimeIfNeeded()
        } catch (e: Exception) {
            // Network unreachable (e.g. emulator DNS) — show seed data so demo works.
            isOnline = false
            if (_deals.value.isEmpty()) {
                _deals.value = SeedData.deals()
            }
            throw e  // re-throw so ViewModel can show the "Offline" toast
        }
    }

    private fun startRealtimeIfNeeded() {
        if (realtimeStarted) return
        realtimeStarted = true
        scope.launch {
            val channel = supabase.channel("deals-live")
            val inserts = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") { this.table = this@SupabaseDealRepository.table }
            val updates = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") { this.table = this@SupabaseDealRepository.table }
            val deletes = channel.postgresChangeFlow<PostgresAction.Delete>(schema = "public") { this.table = this@SupabaseDealRepository.table }
            merge(inserts, updates, deletes).onEach { action ->
                Log.d("SahmyRT", "Change: ${action::class.simpleName}")
                try {
                    _deals.value = supabase.from(table).select().decodeList<Deal>()
                } catch (e: Exception) {
                    Log.w("SahmyRT", "Re-fetch failed: ${e.message}")
                }
            }.launchIn(this)
            channel.subscribe(blockUntilSubscribed = true)
            Log.d("SahmyRT", "Subscribed to deals channel")
        }
    }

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
        val current = _deals.value.firstOrNull { it.id == dealId }
            ?: supabase.from(table).select().decodeList<Deal>().first { it.id == dealId }
        val updated = transform(current)
        supabase.from(table).update(
            {
                set("status", updated.status)
                set("investor_id", updated.investorId)
                set("platform_fee", updated.platformFee)
                set("sme_confirmed_equity", updated.smeConfirmedEquity)
                set("investor_confirmed_receipt", updated.investorConfirmedReceipt)
                set("deadline", updated.deadline)
                set("funded_at", updated.fundedAt)
            }
        ) {
            filter { eq("id", dealId) }
        }
        refresh()
    }
}
