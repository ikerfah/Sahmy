package com.ikerfah.sahmy.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikerfah.sahmy.data.model.Deal
import com.ikerfah.sahmy.ui.money
import com.ikerfah.sahmy.ui.moneyFull
import com.ikerfah.sahmy.ui.theme.Slate100
import com.ikerfah.sahmy.ui.theme.Slate500
import com.ikerfah.sahmy.ui.theme.Slate900

@Composable
fun DealCard(deal: Deal, onClick: () -> Unit, modifier: Modifier = Modifier) {
    SahmyCard(modifier = modifier.clickable { onClick() }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(deal.smeName, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Slate900)
                    Text(deal.sector, fontSize = 13.sp, color = Slate500)
                }
                if (deal.isShariahCompliant) ShariahBadge()
            }
            Spacer(Modifier.padding(top = 6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, null, tint = Slate500, modifier = Modifier.padding(end = 2.dp).width(14.dp))
                Text("${deal.country} · ${deal.yearsInOperation} yrs operating", fontSize = 13.sp, color = Slate500)
            }
            Spacer(Modifier.padding(top = 12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                StatBlock("Raising", moneyFull(deal.amountRequested), modifier = Modifier.weight(1f))
                StatBlock("Equity", "${deal.equityOffered.toInt()}%", modifier = Modifier.weight(1f))
                StatBlock("Valuation", money(deal.impliedValuation), modifier = Modifier.weight(1f))
            }
        }
    }
}
