package com.hanumanvyayamshala.satyamassage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hanumanvyayamshala.satyamassage.model.PractitionerInfo
import com.hanumanvyayamshala.satyamassage.model.SessionPackage
import com.hanumanvyayamshala.satyamassage.ui.BookingViewModel
import com.hanumanvyayamshala.satyamassage.ui.components.ConsentCheckbox
import com.hanumanvyayamshala.satyamassage.ui.components.DisclaimerBox
import com.hanumanvyayamshala.satyamassage.ui.components.FlowScaffold
import com.hanumanvyayamshala.satyamassage.ui.components.InfoNote
import com.hanumanvyayamshala.satyamassage.ui.components.LabeledValue
import com.hanumanvyayamshala.satyamassage.ui.components.PriceBreakdown
import com.hanumanvyayamshala.satyamassage.ui.components.PrimaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SecondaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SectionCard
import com.hanumanvyayamshala.satyamassage.util.toLongDisplay

@Composable
fun SummaryScreen(
    vm: BookingViewModel,
    onBack: () -> Unit,
    onConfirmed: (bookingId: String) -> Unit,
) {
    val form by vm.form.collectAsStateWithLifecycle()
    val pkg = form.selectedPackage
    val date = form.date
    val slot = form.timeSlot

    FlowScaffold(
        title = "Review & Confirm",
        step = 4,
        onBack = onBack,
        bottomAction = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                form.saveError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                if (!form.agreedToDisclaimer) {
                    Text(
                        "Tick “I Understand & Agree” to confirm.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                PrimaryActionButton(
                    text = if (form.isSaving) "Saving…" else "Confirm Booking",
                    onClick = { vm.confirmBooking(onConfirmed) },
                    enabled = form.canConfirm,
                    icon = Icons.Filled.Check,
                )
            }
        },
    ) {
        // Guard against lost state (e.g. process death) — send the user back to re-enter.
        if (date == null || slot == null || !form.detailsValid) {
            InfoNote("Some booking details are missing. Please go back and fill them in.")
            SecondaryActionButton("Go Back", onClick = onBack)
            return@FlowScaffold
        }

        SectionCard(title = "Package") {
            Text(pkg.displayName, style = MaterialTheme.typography.titleMedium)
            PriceBreakdown(pkg)
        }

        SectionCard(title = if (pkg == SessionPackage.FIVE_PACK) "Session 1 — Date & Time" else "Date & Time") {
            LabeledValue("Date", date.toLongDisplay())
            LabeledValue("Time", slot.label)
            if (pkg == SessionPackage.FIVE_PACK) {
                Text(
                    "The remaining 4 sessions will be scheduled directly with ${PractitionerInfo.NAME}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionCard(title = "Recipient") {
            LabeledValue("Name", "${form.recipientName.trim()}, ${form.age} years")
            LabeledValue("Phone", form.phone.trim())
            LabeledValue("Address", form.address.trim())
            LabeledValue(
                "Needs",
                buildList {
                    if (form.conditionTags.isNotEmpty()) add(form.conditionTags.joinToString(", "))
                    if (form.notes.isNotBlank()) add(form.notes.trim())
                }.joinToString(" — "),
            )
        }

        DisclaimerBox()
        ConsentCheckbox(checked = form.agreedToDisclaimer, onCheckedChange = vm::setAgreed)
    }
}
