package com.hanumanvyayamshala.satyamassage.data

import kotlinx.coroutines.flow.Flow

class BookingRepository(private val dao: BookingDao) {

    val bookings: Flow<List<BookingEntity>> = dao.observeAll()

    fun booking(id: String): Flow<BookingEntity?> = dao.observeById(id)

    suspend fun save(booking: BookingEntity) = dao.insert(booking)
}
