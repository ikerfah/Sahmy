package com.ikerfah.sahmy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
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
import com.ikerfah.sahmy.ui.theme.Emerald50
import com.ikerfah.sahmy.ui.theme.StatusAmber
import com.ikerfah.sahmy.ui.theme.StatusAmberBg
import com.ikerfah.sahmy.ui.theme.StatusBlue
import com.ikerfah.sahmy.ui.theme.StatusBlueBg
import com.ikerfah.sahmy.ui.theme.StatusGreen
import com.ikerfah.sahmy.ui.theme.StatusGreenBg
import com.ikerfah.sahmy.ui.theme.StatusRed
import com.ikerfah.sahmy.ui.theme.StatusRedBg
import com.ikerfah.sahmy.ui.theme.StatusSlate
import com.ikerfah.sahmy.ui.theme.StatusSlateBg

private data class BadgeStyle(val label: String, val fg: Color, val bg: Color)

private fun statusStyle(status: DealStatus): BadgeStyle = when (status) {
    DealStatus.APPROVED -> BadgeStyle("Open for funding", StatusGreen, StatusGreenBg)
    DealStatus.FUNDS_IN_ESCROW -> BadgeStyle("Funds in escrow", StatusAmber, StatusAmberBg)
    DealStatus.EQUITY_CONFIRMED -> BadgeStyle("Equity confirmed", StatusBlue, StatusBlueBg)
    DealStatus.COMPLETED -> BadgeStyle("Completed", StatusGreen, StatusGreenBg)
    DealStatus.DISPUTED -> BadgeStyle("In dispute", StatusRed, StatusRedBg)
    DealStatus.REFUNDED -> BadgeStyle("Refunded", StatusSlate, StatusSlateBg)
    DealStatus.UNDER_REVIEW -> BadgeStyle("Under review", StatusBlue, StatusBlueBg)
    DealStatus.REJECTED -> BadgeStyle("Rejected", StatusRed, StatusRedBg)
    DealStatus.DRAFT -> BadgeStyle("Draft", StatusSlate, StatusSlateBg)
}

@Composable
fun StatusBadge(status: DealStatus, modifier: Modifier = Modifier) {
    val s = statusStyle(status)
    Pill(text = s.label, fg = s.fg, bg = s.bg, modifier = modifier)
}

@Composable
fun ShariahBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Emerald50)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Verified,
            contentDescription = null,
            tint = Emerald600,
            modifier = Modifier.size(14.dp),
        )
        Text(
            "Shariah-compliant",
            color = Emerald600,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun Pill(text: String, fg: Color, bg: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = fg,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}
