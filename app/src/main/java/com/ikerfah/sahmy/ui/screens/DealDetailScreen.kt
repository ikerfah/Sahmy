package com.ikerfah.sahmy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikerfah.sahmy.data.model.Deal
import com.ikerfah.sahmy.data.model.DealFlag
import com.ikerfah.sahmy.ui.components.KeyValueRow
import com.ikerfah.sahmy.ui.components.SahmyCard
import com.ikerfah.sahmy.ui.components.SectionTitle
import com.ikerfah.sahmy.ui.components.ShariahBadge
import com.ikerfah.sahmy.ui.components.StatBlock
import com.ikerfah.sahmy.ui.money
import com.ikerfah.sahmy.ui.moneyFull
import com.ikerfah.sahmy.ui.theme.Emerald600
import com.ikerfah.sahmy.ui.theme.Slate500
import com.ikerfah.sahmy.ui.theme.Slate700
import com.ikerfah.sahmy.ui.theme.Slate900
import com.ikerfah.sahmy.ui.theme.StatusAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealDetailScreen(
    deal: Deal,
    busy: Boolean,
    onBack: () -> Unit,
    onFund: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(deal.smeName, fontWeight = FontWeight.SemiBold) },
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
        bottomBar = { FundBar(deal = deal, busy = busy, onFund = onFund) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (deal.isShariahCompliant) ShariahBadge()
            }
            Text(deal.sector, fontSize = 14.sp, color = Slate500)
            Text(
                deal.pitch,
                fontSize = 16.sp,
                color = Slate700,
                lineHeight = 24.sp,
            )

            // Terms — musharakah / profit-and-loss sharing framing.
            SahmyCard {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("INVESTMENT TERMS")
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth()) {
                        StatBlock("Capital sought", moneyFull(deal.amountRequested), Modifier.weight(1f))
                        StatBlock("Equity offered", "${deal.equityOffered.toInt()}%", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth()) {
                        StatBlock("Implied valuation", money(deal.impliedValuation), Modifier.weight(1f))
                        StatBlock("Platform fee", "3%", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            "Returns are shared as profit and loss in proportion to your " +
                                "${deal.equityOffered.toInt()}% equity stake (musharakah). " +
                                "You become a part-owner of the business — there is no fixed return.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            // Use of funds
            SahmyCard {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("USE OF FUNDS")
                    Spacer(Modifier.height(6.dp))
                    Text(deal.useOfFunds, fontSize = 14.sp, color = Slate700, lineHeight = 21.sp)
                }
            }

            // Business snapshot
            SahmyCard {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("BUSINESS SNAPSHOT")
                    Spacer(Modifier.height(6.dp))
                    KeyValueRow("Country", deal.country)
                    KeyValueRow("Years operating", deal.yearsInOperation.toString())
                    KeyValueRow("Annual revenue", moneyFull(deal.revenue))
                    KeyValueRow("Net profit", moneyFull(deal.netProfit))
                    KeyValueRow("Total assets", moneyFull(deal.totalAssets))
                }
            }

            // Shariah screening
            SahmyCard {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("SHARIAH SCREENING")
                    Spacer(Modifier.height(8.dp))
                    deal.flags.forEach { FlagRow(it) }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun FlagRow(flag: DealFlag) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = if (flag.passed) Emerald600 else StatusAmber,
            modifier = Modifier.height(18.dp),
        )
        Spacer(Modifier.padding(start = 4.dp))
        Column {
            Text(flag.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Slate900)
            Text(flag.reason, fontSize = 13.sp, color = Slate500, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun FundBar(deal: Deal, busy: Boolean, onFund: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Button(
                onClick = onFund,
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
                    Icon(Icons.Filled.Lock, null, modifier = Modifier.height(18.dp))
                    Spacer(Modifier.padding(start = 6.dp))
                    Text(
                        "Fund ${money(deal.amountRequested)} into escrow",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Text(
                "Funds are held securely until equity transfer is confirmed by both parties.",
                fontSize = 11.sp,
                color = Slate500,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
