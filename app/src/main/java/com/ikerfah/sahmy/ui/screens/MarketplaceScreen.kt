package com.ikerfah.sahmy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikerfah.sahmy.data.model.Deal
import com.ikerfah.sahmy.ui.components.DealCard
import com.ikerfah.sahmy.ui.theme.Slate500
import com.ikerfah.sahmy.ui.theme.Slate900

@Composable
fun MarketplaceScreen(
    deals: List<Deal>,
    busy: Boolean,
    onOpenDeal: (String) -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(top = contentPadding.calculateTopPadding())) {
                Text("Marketplace", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Slate900)
                Text(
                    "Shariah-compliant deals open for equity investment",
                    fontSize = 14.sp,
                    color = Slate500,
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp),
                )
            }
        }
        if (busy) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (deals.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("No live deals right now.", color = Slate500, fontSize = 15.sp)
                    OutlinedButton(onClick = onRetry) {
                        Icon(Icons.Filled.Refresh, null, modifier = Modifier.height(18.dp))
                        Spacer(Modifier.padding(start = 6.dp))
                        Text("Retry")
                    }
                }
            }
        }
        items(deals, key = { it.id }) { deal ->
            DealCard(deal = deal, onClick = { onOpenDeal(deal.id) })
        }
    }
}
