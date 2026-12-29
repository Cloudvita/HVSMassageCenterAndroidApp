package com.hanumanvyayamshala.satyamassage.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hanumanvyayamshala.satyamassage.data.BookingEntity
import com.hanumanvyayamshala.satyamassage.data.date
import com.hanumanvyayamshala.satyamassage.data.isUpcoming
import com.hanumanvyayamshala.satyamassage.data.sessionPackage
import com.hanumanvyayamshala.satyamassage.data.slot
import com.hanumanvyayamshala.satyamassage.data.timeLabel
import com.hanumanvyayamshala.satyamassage.ui.BookingViewModel
import com.hanumanvyayamshala.satyamassage.ui.components.PrimaryActionButton
import com.hanumanvyayamshala.satyamassage.util.toRupees
import com.hanumanvyayamshala.satyamassage.util.toShortDisplay
import java.time.LocalDate

@Composable
fun MyBookingsScreen(
    vm: BookingViewModel,
    onOpen: (bookingId: String) -> Unit,
    onBook: () -> Unit,
) {
    val bookings by vm.bookings.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }
    val upcoming = remember(bookings) {
        bookings.filter { it.isUpcoming(today) }
            .sortedWith(compareBy<BookingEntity>({ it.dateEpochDay }, { it.slot?.ordinal ?: Int.MAX_VALUE }))
    }
    val past = remember(bookings) { bookings.filterNot { it.isUpcoming(today) } }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Text(
            "My Bookings",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp).semantics { heading() },
        )

        if (bookings.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    Icons.Filled.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp),
                )
                Text(
                    "No bookings yet.\nYour booked sessions will appear here.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                PrimaryActionButton("Book a Home Session", onClick = onBook)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (upcoming.isNotEmpty()) {
                    item(key = "header_upcoming") { ListHeader("Upcoming (${upcoming.size})") }
                    items(upcoming, key = { it.bookingId }) { BookingListCard(it, onOpen) }
                }
                if (past.isNotEmpty()) {
                    item(key = "header_past") { ListHeader("Past (${past.size})") }
                    items(past, key = { it.bookingId }) { BookingListCard(it, onOpen) }
                }
            }
        }
    }
}

@Composable
private fun ListHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp).semantics { heading() },
    )
}

@Composable
private fun BookingListCard(b: BookingEntity, onOpen: (String) -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClickLabel = "Open booking details", role = Role.Button) { onOpen(b.bookingId) },
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${b.date.toShortDisplay()} · ${b.timeLabel}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${b.recipientName}, ${b.recipientAge} yrs",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    "${b.sessionPackage.title} · ${b.totalAmount.toRupees()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "ID ${b.bookingId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(upcoming = b.isUpcoming())
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}
