package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vendors")
data class VendorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // CATERING, DECORATOR, MEHENDI, MAKEUP, PHOTOGRAPHY, THEME DECOR
    val rating: Float,
    val description: String,
    val priceRange: String,
    val location: String,
    val imageUrl: String,
    val isFavorite: Boolean = false,
    @ColumnInfo(defaultValue = "''") val websiteUrl: String = ""
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val name: String,
    val eventType: String,
    val primaryDate: String,
    val startTime: String,
    val city: String,
    val guestCount: Int,
    val budgetEstimate: Double,
    val status: String, // Active, Draft, Completed
    val categoryBadge: String = "Wedding",
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val vendorName: String,
    val amount: String,
    val status: String // Paid, Pending, Overdue
)
