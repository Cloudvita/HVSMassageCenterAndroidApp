package com.hanumanvyayamshala.satyamassage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hanumanvyayamshala.satyamassage.data.BookingEntity
import com.hanumanvyayamshala.satyamassage.data.date
import com.hanumanvyayamshala.satyamassage.data.isUpcoming
import com.hanumanvyayamshala.satyamassage.data.needsSummary
import com.hanumanvyayamshala.satyamassage.data.sessionPackage
import com.hanumanvyayamshala.satyamassage.data.timeLabel
import com.hanumanvyayamshala.satyamassage.data.toShareMessage
import com.hanumanvyayamshala.satyamassage.model.PractitionerInfo
import com.hanumanvyayamshala.satyamassage.model.SessionPackage
import com.hanumanvyayamshala.satyamassage.ui.BookingViewModel
import com.hanumanvyayamshala.satyamassage.ui.components.FlowScaffold
import com.hanumanvyayamshala.satyamassage.ui.components.InfoNote
import com.hanumanvyayamshala.satyamassage.ui.components.LabeledValue
import com.hanumanvyayamshala.satyamassage.ui.components.PriceBreakdown
import com.hanumanvyayamshala.satyamassage.ui.components.PrimaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SecondaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SectionCard
import com.hanumanvyayamshala.satyamassage.ui.theme.SuccessContainer
import com.hanumanvyayamshala.satyamassage.ui.theme.SuccessGreen
import com.hanumanvyayamshala.satyamassage.util.PractitionerContact
import com.hanumanvyayamshala.satyamassage.util.toLongDisplay

@Composable
fun ReceiptScreen(
    vm: BookingViewModel,
    bookingId: String,
    isFresh: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
) {
    val booking by remember(bookingId) { vm.booking(bookingId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val context = LocalContext.current

    FlowScaffold(
        title = if (isFresh) "Booking Saved" else "Booking Receipt",
        onBack = if (isFresh) onHome else onBack,
    ) {
        val b = booking
        if (b == null) {
            Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@FlowScaffold
        }

        if (isFresh) SuccessBanner()

        ReceiptCard(b)

        PrimaryActionButton(
            text = "Send Booking via WhatsApp",
            onClick = { PractitionerContact.sendWhatsApp(context, b.toShareMessage()) },
            icon = Icons.AutoMirrored.Filled.Send,
        )
        SecondaryActionButton(
            text = "Call Practitioner",
            onClick = { PractitionerContact.dial(context) },
            icon = Icons.Filled.Phone,
        )
        if (isFresh) {
            SecondaryActionButton(text = "Back to Home", onClick = onHome, icon = Icons.Filled.Home)
        }
        InfoNote(
            "This booking is saved on this phone. Please send it on WhatsApp or call so " +
                "${PractitionerInfo.NAME} can confirm the visit."
        )
    }
}

@Composable
private fun SuccessBanner() {
    Surface(shape = RoundedCornerShape(22.dp), color = SuccessContainer, modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(64.dp))
            Text(
                "Thank you! Your booking is saved.",
                style = MaterialTheme.typography.titleLarge,
                color = SuccessGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                "Next step: tap “Send Booking via WhatsApp” below.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ReceiptCard(b: BookingEntity) {
    val pkg = b.sessionPackage
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Booking ID", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    b.bookingId,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                )
            }
            StatusPill(upcoming = b.isUpcoming())
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LabeledValue("Package", pkg.displayName)
        LabeledValue(if (pkg == SessionPackage.FIVE_PACK) "Session 1 date" else "Date", b.date.toLongDisplay())
        LabeledValue("Time", b.timeLabel)
        if (pkg == SessionPackage.FIVE_PACK) {
            Text(
                "Remaining 4 sessions to be scheduled directly with ${PractitionerInfo.NAME}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        PriceBreakdown(pkg)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LabeledValue("Recipient", "${b.recipientName}, ${b.recipientAge} years")
        LabeledValue("Phone", b.phone)
        LabeledValue("Address", b.address)
        LabeledValue("Needs", b.needsSummary)
    }
}

@Composable
fun StatusPill(upcoming: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (upcoming) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            if (upcoming) "Upcoming" else "Past",
            style = MaterialTheme.typography.labelMedium,
            color = if (upcoming) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}
