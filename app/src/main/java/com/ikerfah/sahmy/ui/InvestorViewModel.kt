package com.ikerfah.sahmy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikerfah.sahmy.data.AppContainer
import com.ikerfah.sahmy.data.DealRepository
import com.ikerfah.sahmy.data.model.Deal
import com.ikerfah.sahmy.data.model.DealStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InvestorUiState(
    val marketplace: List<Deal> = emptyList(),
    val myInvestments: List<Deal> = emptyList(),
    val busy: Boolean = false,
    val toast: String? = null,
)

class InvestorViewModel(
    private val repo: DealRepository = AppContainer.dealRepository,
) : ViewModel() {

    private val _transient = MutableStateFlow(TransientState())

    val uiState: StateFlow<InvestorUiState> =
        combine(repo.deals, _transient) { deals, transient ->
            InvestorUiState(
                marketplace = deals.filter { it.status == DealStatus.APPROVED },
                myInvestments = deals.filter { it.investorId == repo.currentInvestorId }
                    .sortedByDescending { it.status.ordinal },
                busy = transient.busy,
                toast = transient.toast,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InvestorUiState())

    val deals: StateFlow<List<Deal>> = repo.deals

    fun dealFlow(dealId: String): StateFlow<Deal?> =
        repo.deals.map { list -> list.firstOrNull { it.id == dealId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            _transient.value = _transient.value.copy(busy = true)
            val result = runCatching { repo.refresh() }
            _transient.value = TransientState(
                busy = false,
                toast = result.exceptionOrNull()?.let { "Offline — showing demo data" },
            )
        }
    }

    fun retry() {
        viewModelScope.launch {
            _transient.value = _transient.value.copy(busy = true)
            val result = runCatching { repo.refresh() }
            _transient.value = TransientState(
                busy = false,
                toast = result.fold({ null }, { "Load failed: ${it.message}" }),
            )
        }
    }

    fun fund(dealId: String) = act("Payment received — funds held in escrow") {
        repo.fundDeal(dealId, repo.currentInvestorId)
    }

    fun confirmReceipt(dealId: String) = act("Equity receipt confirmed") {
        repo.confirmReceipt(dealId)
    }

    fun simulateSmeTransfer(dealId: String) = act("SME marked equity as transferred") {
        repo.simulateSmeTransfer(dealId)
    }

    fun releaseFunds(dealId: String) = act("Funds released to the SME (minus 3% fee)") {
        repo.releaseFunds(dealId)
    }

    fun raiseDispute(dealId: String) = act("Dispute raised — an admin will review") {
        repo.raiseDispute(dealId)
    }

    fun consumeToast() {
        _transient.value = _transient.value.copy(toast = null)
    }

    private fun act(successToast: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            _transient.value = _transient.value.copy(busy = true)
            val result = runCatching { block() }
            _transient.value = TransientState(
                busy = false,
                toast = result.fold({ successToast }, { it.message ?: "Something went wrong" }),
            )
        }
    }

    private data class TransientState(val busy: Boolean = false, val toast: String? = null)
}
