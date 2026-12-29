package com.hanumanvyayamshala.satyamassage.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hanumanvyayamshala.satyamassage.model.DayPeriod
import com.hanumanvyayamshala.satyamassage.model.PractitionerInfo
import com.hanumanvyayamshala.satyamassage.model.SessionPackage
import com.hanumanvyayamshala.satyamassage.model.TimeSlot
import com.hanumanvyayamshala.satyamassage.ui.BookingViewModel
import com.hanumanvyayamshala.satyamassage.ui.components.FlowScaffold
import com.hanumanvyayamshala.satyamassage.ui.components.InfoNote
import com.hanumanvyayamshala.satyamassage.ui.components.PrimaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SectionTitle
import com.hanumanvyayamshala.satyamassage.ui.components.SlotChip
import com.hanumanvyayamshala.satyamassage.util.toLongDisplay
import com.hanumanvyayamshala.satyamassage.util.toUtcMillis
import com.hanumanvyayamshala.satyamassage.util.utcMillisToLocalDate
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(vm: BookingViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val form by vm.form.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }
    val lastDay = remember { today.plusDays(TimeSlot.MAX_ADVANCE_DAYS) }

    // Past dates (and dates beyond the booking window) are greyed out and untappable.
    val selectableDates = remember {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val d = utcMillisToLocalDate(utcTimeMillis)
                return !d.isBefore(today) && !d.isAfter(lastDay)
            }
            override fun isSelectableYear(year: Int): Boolean = year in today.year..lastDay.year
        }
    }
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = form.date?.toUtcMillis(),
        selectableDates = selectableDates,
    )
    LaunchedEffect(pickerState.selectedDateMillis) {
        pickerState.selectedDateMillis?.let { vm.selectDate(utcMillisToLocalDate(it)) }
    }

    val date = form.date
    val slot = form.timeSlot

    FlowScaffold(
        title = "Pick Date & Time",
        step = 2,
        onBack = onBack,
        bottomAction = {
            PrimaryActionButton(
                text = if (form.scheduleValid) "Next: Recipient Details" else "Choose a date and time",
                onClick = onNext,
                enabled = form.scheduleValid,
                icon = if (form.scheduleValid) Icons.AutoMirrored.Filled.ArrowForward else null,
            )
        },
    ) {
        if (form.selectedPackage == SessionPackage.FIVE_PACK) {
            InfoNote(PractitionerInfo.FIVE_PACK_SCHEDULING_NOTE)
        }

        SectionTitle(
            if (form.selectedPackage == SessionPackage.FIVE_PACK) "1. Date for Session 1" else "1. Choose a date"
        )
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            DatePicker(
                state = pickerState,
                showModeToggle = false,
                title = null,
                colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
            )
        }

        SectionTitle("2. Choose a time")
        if (date == null) {
            Text(
                "Please tap a date on the calendar first.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DayPeriod.entries.forEach { period ->
                    Text(period.label, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TimeSlot.forPeriod(period).forEach { s ->
                            SlotChip(
                                label = s.label,
                                selected = slot == s,
                                enabled = s.isAvailableOn(date),
                                onClick = { vm.selectTimeSlot(s) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            if (TimeSlot.entries.none { it.isAvailableOn(date) }) {
                InfoNote("All of today's time slots have passed. Please choose another date.")
            }
        }

        if (date != null && slot != null) {
            InfoNote("Selected: ${date.toLongDisplay()} at ${slot.label}")
        }
    }
}
