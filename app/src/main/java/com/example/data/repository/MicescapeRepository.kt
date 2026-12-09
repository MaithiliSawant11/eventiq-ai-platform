package com.example.data.repository

import com.example.data.local.EventEntity
import com.example.data.local.MicescapeDao
import com.example.data.local.PaymentEntity
import com.example.data.local.VendorEntity
import kotlinx.coroutines.flow.Flow

class MicescapeRepository(private val dao: MicescapeDao) {

    val allVendors: Flow<List<VendorEntity>> = dao.getAllVendors()
    val allEvents: Flow<List<EventEntity>> = dao.getAllEvents()
    val allPayments: Flow<List<PaymentEntity>> = dao.getAllPayments()

    fun getVendorsByCategory(category: String): Flow<List<VendorEntity>> {
        return if (category == "All Vendors" || category.isEmpty()) {
            dao.getAllVendors()
        } else {
            dao.getVendorsByCategory(category)
        }
    }

    suspend fun toggleFavorite(vendorId: String, currentFavorite: Boolean) {
        dao.updateFavorite(vendorId, !currentFavorite)
    }

    suspend fun createEvent(event: EventEntity) {
        dao.insertEvent(event)
    }

    suspend fun deleteEvent(event: EventEntity) {
        dao.deleteEvent(event)
    }

    suspend fun reconcileAllPayments() {
        dao.reconcileAllPayments()
    }
}
