package com.hanumanvyayamshala.satyamassage.model

const val SESSION_FEE = 500
const val HOME_VISIT_FEE = 250
const val SINGLE_SESSION_TOTAL = SESSION_FEE + HOME_VISIT_FEE // ₹750

data class PriceLine(
    val label: String,
    val amount: Int,
    val isDeduction: Boolean = false,
)

enum class SessionPackage(
    val title: String,
    val durationLabel: String,
    val sessionCount: Int,
    val total: Int,
) {
    SINGLE(
        title = "Single Session",
        durationLabel = "1 Hour",
        sessionCount = 1,
        total = SINGLE_SESSION_TOTAL,
    ),
    FIVE_PACK(
        title = "5-Session Value Package",
        durationLabel = "5 × 1 Hour",
        sessionCount = 5,
        total = 1999,
    );

    /** Price if each session were booked singly (massage + visit). */
    val regularPrice: Int get() = sessionCount * SINGLE_SESSION_TOTAL

    /** ₹0 for single; ₹1,751 for the 5-pack. */
    val savings: Int get() = regularPrice - total

    val displayName: String get() = "$title ($durationLabel)"

    val inclusionNote: String
        get() = when (this) {
            SINGLE -> "₹500 massage + ₹250 home visit"
            FIVE_PACK -> "All-inclusive — visiting charges included"
        }

    /** Itemized lines that always sum to [total]. */
    fun breakdown(): List<PriceLine> = when (this) {
        SINGLE -> listOf(
            PriceLine("Massage session (1 hour)", SESSION_FEE),
            PriceLine("Home visiting charges", HOME_VISIT_FEE),
        )
        FIVE_PACK -> listOf(
            PriceLine("5 sessions × ₹750 (massage + visit)", regularPrice),
            PriceLine("Package savings", savings, isDeduction = true),
        )
    }

    companion object {
        fun fromName(name: String): SessionPackage =
            entries.firstOrNull { it.name == name } ?: SINGLE
    }
}
