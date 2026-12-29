package com.hanumanvyayamshala.satyamassage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hanumanvyayamshala.satyamassage.model.SessionPackage
import com.hanumanvyayamshala.satyamassage.ui.BookingViewModel
import com.hanumanvyayamshala.satyamassage.ui.components.FlowScaffold
import com.hanumanvyayamshala.satyamassage.ui.components.PackageOptionCard
import com.hanumanvyayamshala.satyamassage.ui.components.PriceBreakdown
import com.hanumanvyayamshala.satyamassage.ui.components.PrimaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SectionCard

@Composable
fun PackageScreen(vm: BookingViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val form by vm.form.collectAsStateWithLifecycle()

    FlowScaffold(
        title = "Choose a Package",
        step = 1,
        onBack = onBack,
        bottomAction = {
            PrimaryActionButton(
                text = "Next: Date & Time",
                onClick = onNext,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
            )
        },
    ) {
        Text("Tap one option.", style = MaterialTheme.typography.bodyLarge)

        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SessionPackage.entries.forEach { pkg ->
                PackageOptionCard(
                    pkg = pkg,
                    selected = form.selectedPackage == pkg,
                    onSelect = { vm.selectPackage(pkg) },
                )
            }
        }

        SectionCard(title = "Price Breakdown — ${form.selectedPackage.title}") {
            PriceBreakdown(form.selectedPackage)
        }
    }
}
