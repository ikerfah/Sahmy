package com.ikerfah.sahmy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikerfah.sahmy.data.model.DealStatus
import com.ikerfah.sahmy.ui.theme.Emerald600
import com.ikerfah.sahmy.ui.theme.Slate300
import com.ikerfah.sahmy.ui.theme.Slate500
import com.ikerfah.sahmy.ui.theme.Slate900
import com.ikerfah.sahmy.ui.theme.StatusRed

private data class Step(val title: String, val subtitle: String)

private val ESCROW_STEPS = listOf(
    Step("Funds in escrow", "Your investment is held securely by the platform"),
    Step("Equity confirmed", "Both parties confirm the equity transfer"),
    Step("Completed", "Funds released to the SME, minus the 3% fee"),
)

/** Maps a deal status to how far along the 3-step escrow journey it is. */
private fun reachedIndex(status: DealStatus): Int = when (status) {
    DealStatus.FUNDS_IN_ESCROW, DealStatus.DISPUTED -> 0
    DealStatus.EQUITY_CONFIRMED -> 1
    DealStatus.COMPLETED -> 2
    else -> -1
}

@Composable
fun EscrowTracker(status: DealStatus, modifier: Modifier = Modifier) {
    val reached = reachedIndex(status)
    val refunded = status == DealStatus.REFUNDED
    Column(modifier = modifier.fillMaxWidth()) {
        ESCROW_STEPS.forEachIndexed { index, step ->
            val done = index <= reached
            val active = index == reached
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    StepDot(done = done, active = active)
                    if (index != ESCROW_STEPS.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(34.dp)
                                .background(if (index < reached) Emerald600 else Slate300),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.padding(bottom = 14.dp)) {
                    Text(
                        step.title,
                        fontSize = 15.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (done) Slate900 else Slate500,
                    )
                    Text(step.subtitle, fontSize = 13.sp, color = Slate500)
                }
            }
        }
        if (refunded) {
            Text(
                "This deal was refunded — funds were returned to you.",
                fontSize = 13.sp,
                color = StatusRed,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun StepDot(done: Boolean, active: Boolean) {
    val color = if (done) Emerald600 else Color.Transparent
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Slate300),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(if (active) 12.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (active) Emerald600 else Color.White),
                )
            }
        }
    }
}
