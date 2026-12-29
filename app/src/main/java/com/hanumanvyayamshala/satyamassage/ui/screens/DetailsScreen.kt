package com.hanumanvyayamshala.satyamassage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hanumanvyayamshala.satyamassage.model.PractitionerInfo
import com.hanumanvyayamshala.satyamassage.ui.BookingViewModel
import com.hanumanvyayamshala.satyamassage.ui.components.BigTextField
import com.hanumanvyayamshala.satyamassage.ui.components.FlowScaffold
import com.hanumanvyayamshala.satyamassage.ui.components.PrimaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SectionTitle
import com.hanumanvyayamshala.satyamassage.ui.components.ToggleOptionRow

@Composable
fun DetailsScreen(vm: BookingViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val form by vm.form.collectAsStateWithLifecycle()
    // Errors appear only after the first "Next" tap, so the form doesn't start out red.
    var showErrors by rememberSaveable { mutableStateOf(false) }

    FlowScaffold(
        title = "Who Is It For?",
        step = 3,
        onBack = onBack,
        bottomAction = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showErrors && !form.detailsValid) {
                    Text(
                        "Please fill in the items marked in red above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                PrimaryActionButton(
                    text = "Next: Review Booking",
                    onClick = { if (form.detailsValid) onNext() else showErrors = true },
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                )
            }
        },
    ) {
        SectionTitle("Person receiving the massage")

        BigTextField(
            value = form.recipientName,
            onValueChange = vm::updateName,
            label = "Full name",
            leadingIcon = Icons.Filled.Person,
            error = if (showErrors) form.nameError else null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
        )
        BigTextField(
            value = form.age,
            onValueChange = vm::updateAge,
            label = "Age (years)",
            error = if (showErrors) form.ageError else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        )
        BigTextField(
            value = form.phone,
            onValueChange = vm::updatePhone,
            label = "Contact phone number",
            leadingIcon = Icons.Filled.Phone,
            error = if (showErrors) form.phoneError else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
        )
        BigTextField(
            value = form.address,
            onValueChange = vm::updateAddress,
            label = "Home address (with landmark)",
            leadingIcon = Icons.Filled.LocationOn,
            error = if (showErrors) form.addressError else null,
            singleLine = false,
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )

        SectionTitle("About the person & their needs")
        Text(
            "Tap any that apply, and/or write a short note.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PractitionerInfo.CONDITION_TAGS.forEach { tag ->
                ToggleOptionRow(
                    text = tag,
                    checked = tag in form.conditionTags,
                    onToggle = { vm.toggleTag(tag) },
                )
            }
        }
        BigTextField(
            value = form.notes,
            onValueChange = vm::updateNotes,
            label = "Short description",
            placeholder = "e.g. 78 years old, walks slowly, lower-back stiffness after a fall",
            error = if (showErrors) form.needsError else null,
            singleLine = false,
            minLines = 4,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
    }
}
