package com.hanumanvyayamshala.satyamassage

import android.app.Application
import com.hanumanvyayamshala.satyamassage.data.AppDatabase
import com.hanumanvyayamshala.satyamassage.data.BookingRepository

/** Simple manual dependency container (no DI framework needed at this size). */
class SatyaMassageApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: BookingRepository by lazy { BookingRepository(database.bookingDao()) }
}
