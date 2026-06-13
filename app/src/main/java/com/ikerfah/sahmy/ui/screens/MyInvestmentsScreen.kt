package com.ikerfah.sahmy.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikerfah.sahmy.data.model.Deal
import com.ikerfah.sahmy.ui.components.SahmyCard
import com.ikerfah.sahmy.ui.components.StatBlock
import com.ikerfah.sahmy.ui.components.StatusBadge
import com.ikerfah.sahmy.ui.money
import com.ikerfah.sahmy.ui.moneyFull
import com.ikerfah.sahmy.ui.theme.Slate500
import com.ikerfah.sahmy.ui.theme.Slate900

@Composable
fun MyInvestmentsScreen(
    deals: List<Deal>,
    onOpenRoom: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    val deployed = deals.sumOf { it.amountRequested }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp, top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(top = contentPadding.calculateTopPadding())) {
                Text("My investments", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Slate900)
                Text(
                    "Track your escrow deals and equity confirmations",
                    fontSize = 14.sp, color = Slate500,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (deals.isNotEmpty()) {
            item {
                SahmyCard {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        StatBlock("Capital deployed", moneyFull(deployed), Modifier.weight(1f))
                        StatBlock("Active deals", deals.size.toString(), Modifier.weight(1f))
                    }
                }
            }
        }
        if (deals.isEmpty()) {
            item {
                Text(
                    "You haven't funded any deals yet. Browse the marketplace to get started.",
                    color = Slate500,
                    modifier = Modifier.padding(top = 40.dp),
                )
            }
        }
        items(deals, key = { it.id }) { deal ->
            InvestmentRow(deal = deal, onClick = { onOpenRoom(deal.id) })
        }
    }
}

@Composable
private fun InvestmentRow(deal: Deal, onClick: () -> Unit) {
    SahmyCard(modifier = Modifier.clickable { onClick() }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(deal.smeName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    Text(deal.sector, fontSize = 13.sp, color = Slate500)
                }
                StatusBadge(deal.status)
            }
            Spacer(Modifier.padding(top = 10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                StatBlock("Invested", moneyFull(deal.amountRequested), Modifier.weight(1f))
                StatBlock("Equity", "${deal.equityOffered.toInt()}%", Modifier.weight(1f))
                StatBlock("Valuation", money(deal.impliedValuation), Modifier.weight(1f))
            }
        }
    }
}
