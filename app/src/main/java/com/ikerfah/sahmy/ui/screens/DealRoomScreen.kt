package com.ikerfah.sahmy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikerfah.sahmy.data.model.Deal
import com.ikerfah.sahmy.data.model.DealStatus
import com.ikerfah.sahmy.ui.components.EscrowTracker
import com.ikerfah.sahmy.ui.components.KeyValueRow
import com.ikerfah.sahmy.ui.components.SahmyCard
import com.ikerfah.sahmy.ui.components.SectionTitle
import com.ikerfah.sahmy.ui.components.StatusBadge
import com.ikerfah.sahmy.ui.moneyFull
import com.ikerfah.sahmy.ui.theme.Emerald600
import com.ikerfah.sahmy.ui.theme.Slate500
import com.ikerfah.sahmy.ui.theme.Slate900
import com.ikerfah.sahmy.ui.theme.StatusRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealRoomScreen(
    deal: Deal,
    busy: Boolean,
    onBack: () -> Unit,
    onConfirmReceipt: () -> Unit,
    onSimulateSme: () -> Unit,
    onRelease: () -> Unit,
    onDispute: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Deal room", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(deal.smeName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    Text(deal.sector, fontSize = 13.sp, color = Slate500)
                }
                StatusBadge(deal.status)
            }

            SahmyCard {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("ESCROW PROGRESS")
                    Spacer(Modifier.height(14.dp))
                    EscrowTracker(deal.status)
                }
            }

            SahmyCard {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("DEAL SUMMARY")
                    Spacer(Modifier.height(6.dp))
                    KeyValueRow("Amount in escrow", moneyFull(deal.amountRequested))
                    KeyValueRow("Equity stake", "${deal.equityOffered.toInt()}%")
                    KeyValueRow("Platform fee (3%)", moneyFull(deal.computedFee))
                    KeyValueRow("Net to SME on release", moneyFull(deal.payoutToSme))
                }
            }

            // Dual confirmation status
            if (deal.status == DealStatus.FUNDS_IN_ESCROW || deal.status == DealStatus.EQUITY_CONFIRMED) {
                SahmyCard {
                    Column(Modifier.padding(16.dp)) {
                        SectionTitle("EQUITY TRANSFER")
                        Spacer(Modifier.height(8.dp))
                        ConfirmationRow("SME marked equity transferred", deal.smeConfirmedEquity)
                        ConfirmationRow("You confirmed receipt", deal.investorConfirmedReceipt)
                    }
                }
            }

            ActionArea(
                deal = deal,
                busy = busy,
                onConfirmReceipt = onConfirmReceipt,
                onSimulateSme = onSimulateSme,
                onRelease = onRelease,
                onDispute = onDispute,
            )
        }
    }
}

@Composable
private fun ConfirmationRow(label: String, done: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.HourglassEmpty,
            contentDescription = null,
            tint = if (done) Emerald600 else Slate500,
            modifier = Modifier.height(18.dp),
        )
        Spacer(Modifier.padding(start = 8.dp))
        Text(
            label,
            fontSize = 14.sp,
            color = Slate900,
            fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun ActionArea(
    deal: Deal,
    busy: Boolean,
    onConfirmReceipt: () -> Unit,
    onSimulateSme: () -> Unit,
    onRelease: () -> Unit,
    onDispute: () -> Unit,
) {
    when (deal.status) {
        DealStatus.FUNDS_IN_ESCROW -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!deal.investorConfirmedReceipt) {
                PrimaryAction("Confirm equity received", busy, onConfirmReceipt)
            } else {
                InfoNote("Waiting for the SME to mark the equity as transferred.")
            }
            if (!deal.smeConfirmedEquity) {
                OutlinedButton(
                    onClick = onSimulateSme,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) { Text("Simulate: SME marks equity transferred") }
            }
            TextButton(onClick = onDispute, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text("Raise a dispute", color = StatusRed)
            }
        }

        DealStatus.EQUITY_CONFIRMED ->
            PrimaryAction("Release funds to SME (minus 3% fee)", busy, onRelease)

        DealStatus.COMPLETED ->
            InfoNote("Completed — funds released to the SME and your ${deal.equityOffered.toInt()}% equity is recorded.")

        DealStatus.DISPUTED ->
            InfoNote("This deal is under dispute. An admin will review and resolve it.")

        DealStatus.REFUNDED ->
            InfoNote("This deal was refunded and your funds were returned.")

        else -> {}
    }
}

@Composable
private fun PrimaryAction(label: String, busy: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !busy,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.height(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun InfoNote(text: String) {
    Text(text, fontSize = 14.sp, color = Slate500, lineHeight = 20.sp)
}
