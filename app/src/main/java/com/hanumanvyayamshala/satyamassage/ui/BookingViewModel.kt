package com.hanumanvyayamshala.satyamassage.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hanumanvyayamshala.satyamassage.SatyaMassageApp
import com.hanumanvyayamshala.satyamassage.data.BookingEntity
import com.hanumanvyayamshala.satyamassage.data.BookingRepository
import com.hanumanvyayamshala.satyamassage.model.SessionPackage
import com.hanumanvyayamshala.satyamassage.model.TimeSlot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Everything the user has entered in the current booking flow. */
data class BookingFormState(
    val selectedPackage: SessionPackage = SessionPackage.SINGLE,
    val date: LocalDate? = null,
    val timeSlot: TimeSlot? = null,
    val recipientName: String = "",
    val age: String = "",
    val phone: String = "",
    val address: String = "",
    val conditionTags: Set<String> = emptySet(),
    val notes: String = "",
    val agreedToDisclaimer: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: String? = null,
) {
    val scheduleValid: Boolean get() = date != null && timeSlot != null

    val nameError: String?
        get() = if (recipientName.isBlank()) "Please enter the person's name" else null

    val ageError: String?
        get() = age.toIntOrNull().let { if (it == null || it !in 1..120) "Please enter a valid age" else null }

    val phoneError: String?
        get() = phone.count(Char::isDigit).let {
            if (it !in 10..13) "Please enter a 10-digit mobile number" else null
        }

    val addressError: String?
        get() = if (address.trim().length < 8) "Please enter the full home address" else null

    val needsError: String?
        get() = if (conditionTags.isEmpty() && notes.isBlank())
            "Tap at least one option above, or write a short note" else null

    val detailsValid: Boolean
        get() = listOf(nameError, ageError, phoneError, addressError, needsError).all { it == null }

    val canConfirm: Boolean
        get() = scheduleValid && detailsValid && agreedToDisclaimer && !isSaving
}

class BookingViewModel(private val repository: BookingRepository) : ViewModel() {

    private val _form = MutableStateFlow(BookingFormState())
    val form: StateFlow<BookingFormState> = _form.asStateFlow()

    val bookings: StateFlow<List<BookingEntity>> = repository.bookings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun booking(id: String): Flow<BookingEntity?> = repository.booking(id)

    // ---- Flow control -------------------------------------------------------

    fun startNewBooking(preselected: SessionPackage?) {
        _form.value = BookingFormState(selectedPackage = preselected ?: SessionPackage.SINGLE)
    }

    fun selectPackage(pkg: SessionPackage) = _form.update { it.copy(selectedPackage = pkg) }

    /** Picking a new date clears the time slot if it is no longer available on that date. */
    fun selectDate(date: LocalDate) = _form.update { s ->
        s.copy(date = date, timeSlot = s.timeSlot?.takeIf { it.isAvailableOn(date) })
    }

    fun selectTimeSlot(slot: TimeSlot) = _form.update { it.copy(timeSlot = slot) }

    // ---- Recipient details --------------------------------------------------

    fun updateName(v: String) = _form.update { it.copy(recipientName = v.take(60)) }
    fun updateAge(v: String) = _form.update { it.copy(age = v.filter(Char::isDigit).take(3)) }
    fun updatePhone(v: String) = _form.update {
        it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(16))
    }
    fun updateAddress(v: String) = _form.update { it.copy(address = v.take(300)) }
    fun updateNotes(v: String) = _form.update { it.copy(notes = v.take(500)) }

    fun toggleTag(tag: String) = _form.update { s ->
        s.copy(conditionTags = if (tag in s.conditionTags) s.conditionTags - tag else s.conditionTags + tag)
    }

    // ---- Consent & save -----------------------------------------------------

    fun setAgreed(agreed: Boolean) = _form.update { it.copy(agreedToDisclaimer = agreed) }

    fun confirmBooking(onSaved: (bookingId: String) -> Unit) {
        val s = _form.value
        if (!s.canConfirm) return
        _form.update { it.copy(isSaving = true, saveError = null) }

        viewModelScope.launch {
            try {
                val entity = s.toEntity(generateBookingId(s.date!!))
                repository.save(entity)
                // Form stays as-is (isSaving = true) until the next startNewBooking(),
                // so the summary screen doesn't flash empty while navigating away.
                onSaved(entity.bookingId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _form.update {
                    it.copy(isSaving = false, saveError = "Sorry, the booking could not be saved. Please try again.")
                }
            }
        }
    }

    companion object {
        private const val ID_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // no 0/O/1/I confusion
        private val ID_DATE = DateTimeFormatter.ofPattern("yyMMdd")

        /** e.g. "SV-261214-K7QM" */
        fun generateBookingId(date: LocalDate): String =
            "SV-" + date.format(ID_DATE) + "-" + (1..4).map { ID_CHARS.random() }.joinToString("")

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SatyaMassageApp
                BookingViewModel(app.repository)
            }
        }
    }
}

private fun BookingFormState.toEntity(id: String) = BookingEntity(
    bookingId = id,
    packageType = selectedPackage.name,
    totalAmount = selectedPackage.total,
    dateEpochDay = date!!.toEpochDay(),
    timeSlot = timeSlot!!.name,
    recipientName = recipientName.trim(),
    recipientAge = age.toInt(),
    phone = phone.trim(),
    address = address.trim(),
    conditionTags = conditionTags.joinToString(BookingEntity.TAG_SEPARATOR),
    notes = notes.trim(),
    disclaimerAccepted = agreedToDisclaimer,
    createdAtMillis = System.currentTimeMillis(),
)
