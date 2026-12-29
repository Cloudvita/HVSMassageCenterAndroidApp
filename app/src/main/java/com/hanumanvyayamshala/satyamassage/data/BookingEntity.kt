package com.hanumanvyayamshala.satyamassage.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One saved booking. Dates are stored as epoch-day and slots / packages by enum name,
 * so no TypeConverters are needed. Derived helpers live in BookingExtensions.kt.
 */
@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val bookingId: String,
    val packageType: String,
    val totalAmount: Int,
    val dateEpochDay: Long,
    val timeSlot: String,
    val recipientName: String,
    val recipientAge: Int,
    val phone: String,
    val address: String,
    /** Quick-select tags joined with [TAG_SEPARATOR]. */
    val conditionTags: String,
    val notes: String,
    val disclaimerAccepted: Boolean,
    val createdAtMillis: Long,
) {
    companion object {
        const val TAG_SEPARATOR = "|"
    }
}
