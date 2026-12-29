package com.hanumanvyayamshala.satyamassage.data

import com.hanumanvyayamshala.satyamassage.model.PractitionerInfo
import com.hanumanvyayamshala.satyamassage.model.SessionPackage
import com.hanumanvyayamshala.satyamassage.model.TimeSlot
import com.hanumanvyayamshala.satyamassage.util.toLongDisplay
import com.hanumanvyayamshala.satyamassage.util.toRupees
import java.time.LocalDate

val BookingEntity.sessionPackage: SessionPackage
    get() = SessionPackage.fromName(packageType)

val BookingEntity.date: LocalDate
    get() = LocalDate.ofEpochDay(dateEpochDay)

val BookingEntity.slot: TimeSlot?
    get() = TimeSlot.fromName(timeSlot)

val BookingEntity.timeLabel: String
    get() = slot?.label ?: timeSlot

val BookingEntity.tags: List<String>
    get() = if (conditionTags.isBlank()) emptyList()
    else conditionTags.split(BookingEntity.TAG_SEPARATOR)

fun BookingEntity.isUpcoming(today: LocalDate = LocalDate.now()): Boolean = !date.isBefore(today)

/** Human-readable summary of the person's needs (tags + free text). */
val BookingEntity.needsSummary: String
    get() = buildList {
        if (tags.isNotEmpty()) add(tags.joinToString(", "))
        if (notes.isNotBlank()) add(notes.trim())
    }.joinToString(" — ").ifBlank { "—" }

/** Plain-text message sent to the practitioner over WhatsApp / share sheet. */
fun BookingEntity.toShareMessage(): String {
    val pkg = sessionPackage
    return buildString {
        appendLine("🙏 Namaste ${PractitionerInfo.NAME},")
        appendLine("I would like to book a home massage session.")
        appendLine()
        appendLine("Booking ID: $bookingId")
        appendLine("Package: ${pkg.displayName}")
        when (pkg) {
            SessionPackage.SINGLE -> appendLine(
                "Amount: ${totalAmount.toRupees()} (₹500 session + ₹250 home visit)"
            )
            SessionPackage.FIVE_PACK -> appendLine(
                "Amount: ${totalAmount.toRupees()} (all-inclusive, visiting charges included)"
            )
        }
        appendLine("Date: ${date.toLongDisplay()}")
        appendLine("Time: $timeLabel")
        if (pkg == SessionPackage.FIVE_PACK) {
            appendLine("(This is Session 1 — the remaining 4 sessions to be scheduled with you.)")
        }
        appendLine()
        appendLine("Recipient: $recipientName, $recipientAge years")
        appendLine("Contact: $phone")
        appendLine("Address: $address")
        appendLine("Needs: $needsSummary")
        appendLine()
        append("Disclaimer read and agreed in the app. Kindly confirm the visit. Thank you!")
    }
}
