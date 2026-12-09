package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [VendorEntity::class, EventEntity::class, PaymentEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun micescapeDao(): MicescapeDao

    companion object {
        fun getDatabase(context: Context, scope: CoroutineScope, uid: String): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "micescape_user_$uid"
            ).build().also { database ->
                scope.launch(Dispatchers.IO) { populateDatabase(database.micescapeDao()) }
            }
        }

        suspend private fun populateDatabase(dao: MicescapeDao) {
            val locations = listOf(
                "Bengaluru, Karnataka", "Mumbai, Maharashtra", "Delhi / NCR",
                "Jaipur, Rajasthan", "Hyderabad, Telangana", "Chennai, Tamil Nadu"
            )
            val services = linkedMapOf(
                "Caterers" to "Event Catering", "Decorators" to "Floral Decor",
                "Mehendi" to "Mehendi Studio", "Makeup Artists" to "Bridal Makeup",
                "Photographers" to "Event Photography", "Theme Decor" to "Theme Styling"
            )
            val catalog = locations.flatMapIndexed { cityIndex, location ->
                val city = location.substringBefore(',')
                services.entries.mapIndexed { serviceIndex, (category, service) ->
                    VendorEntity(
                        id = "demo-$cityIndex-$serviceIndex",
                        name = "$city $service",
                        category = category,
                        rating = 0f,
                        description = "Example listing for exploring the vendor directory.",
                        priceRange = "Pricing unavailable",
                        location = location,
                        imageUrl = ""
                    )
                }
            }
            dao.insertVendors(catalog)
        }
    }
}
