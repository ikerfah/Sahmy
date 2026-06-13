package com.ikerfah.sahmy.data

import com.ikerfah.sahmy.data.model.Deal
import com.ikerfah.sahmy.data.model.DealFlag
import com.ikerfah.sahmy.data.model.DealStatus

/** The demo investor (matches the seeded "investor" profile in Supabase). */
const val CURRENT_INVESTOR_ID = "inv-1"

private fun pass(code: String, label: String, detail: String) =
    DealFlag(code = code, label = label, detail = detail, severity = "pass")

/** A clean set of "all pass" screening flags for a compliant deal. */
private fun cleanFlags() = listOf(
    pass("completeness", "Completeness", "All required fields and documents present."),
    pass("sector", "Shariah sector screen", "Sector is permissible."),
    pass("financial", "Shariah financial screen", "Debt/assets 0%, interest income/revenue 0% — within limits."),
    pass("eligibility", "Eligibility", "Meets minimum revenue and operating history."),
    pass("valuation", "Valuation sanity", "Implied valuation within 15× revenue."),
)

/**
 * Demo-ready seed deals so the investor flow is immediately walkable offline:
 * a few live deals to fund, plus one already in escrow under this investor to
 * show the deal room. Mirrors the shape of the real Supabase `deals` rows.
 */
object SeedData {

    fun deals(): List<Deal> = listOf(
        Deal(
            id = "deal-organic",
            smeName = "Olive & Sprout Organics",
            sector = "Agriculture & Food",
            country = "Morocco",
            yearsInOperation = 6,
            amountRequested = 100_000.0,
            equityOffered = 15.0,
            useOfFunds = "Expand cold-chain logistics and onboard 40 new organic farms across the region.",
            pitch = "Profitable organic produce distributor connecting 120 farms to urban grocers, " +
                "growing 28% year on year with healthy margins.",
            revenue = 300_000.0,
            netProfit = 54_000.0,
            totalAssets = 210_000.0,
            flags = cleanFlags(),
            shariahStatus = "compliant",
            status = DealStatus.APPROVED,
        ),
        Deal(
            id = "deal-solar",
            smeName = "Helios MicroSolar",
            sector = "Renewable Energy",
            country = "Egypt",
            yearsInOperation = 4,
            amountRequested = 75_000.0,
            equityOffered = 12.0,
            useOfFunds = "Scale rooftop solar installations for small businesses and finance inventory.",
            pitch = "Installs and maintains rooftop solar for SMEs on a profit-share model. " +
                "Recurring maintenance revenue and a strong installation backlog.",
            revenue = 180_000.0,
            netProfit = 26_000.0,
            totalAssets = 140_000.0,
            flags = cleanFlags(),
            shariahStatus = "compliant",
            status = DealStatus.APPROVED,
        ),
        Deal(
            id = "deal-textile",
            smeName = "Atlas Handlooms",
            sector = "Ethical Textiles",
            country = "Tunisia",
            yearsInOperation = 9,
            amountRequested = 60_000.0,
            equityOffered = 18.0,
            useOfFunds = "Open a second workshop and launch a direct-to-consumer line.",
            pitch = "Heritage handloom textile maker with a loyal wholesale base, " +
                "expanding into direct-to-consumer with strong gross margins.",
            revenue = 220_000.0,
            netProfit = 31_000.0,
            totalAssets = 160_000.0,
            flags = cleanFlags(),
            shariahStatus = "compliant",
            status = DealStatus.APPROVED,
        ),
        // Already funded by this investor — opens straight into the deal room.
        Deal(
            id = "deal-agritech",
            smeName = "GreenRows AgriTech",
            sector = "AgriTech",
            country = "Jordan",
            yearsInOperation = 5,
            amountRequested = 90_000.0,
            equityOffered = 20.0,
            useOfFunds = "Deploy soil-sensor kits to 500 smallholder farms and grow the agronomy team.",
            pitch = "IoT soil sensors and agronomy advice that lift smallholder yields, " +
                "sold on subscription with strong retention.",
            revenue = 240_000.0,
            netProfit = 30_000.0,
            totalAssets = 175_000.0,
            flags = cleanFlags(),
            shariahStatus = "compliant",
            status = DealStatus.FUNDS_IN_ESCROW,
            investorId = CURRENT_INVESTOR_ID,
            platformFee = 2_700.0,
        ),
    )
}
