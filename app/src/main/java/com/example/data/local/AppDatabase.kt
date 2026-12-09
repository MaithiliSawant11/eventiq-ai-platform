package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "micescape_db"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.micescapeDao())
                    }
                }
            }
        }

        suspend fun populateDatabase(dao: MicescapeDao) {
            // Seed Vendors from mockup
            val initialVendors = listOf(
                VendorEntity(
                    id = "v1",
                    name = "Royal Mysore Caterers",
                    category = "Caterers",
                    rating = 4.8f,
                    description = "Specialists in South Indian Temple-style and Contemporary Multi-cuisine menus.",
                    priceRange = "₹5,000 - ₹8,000 / plate",
                    location = "Indiranagar, Bengaluru",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuABwhbCQOawyJ7GgszY3NCVodSNHLCjyQmq2yc7i1BuV4Q-fByykCoLpRkTP3BSvd8KNEWEiO-KBYfayld3CDaFVO0rtyAJP_BEsuvM-S3knM5lE9X5o7w67TuefS91xst6MiLmfvAM20nVUK1e_V3aKUwR1S37sSNxlaCfHF22YZwQqbRmwtZD8PWm2uezFF1jpz3NvYu3O_ANigK31SfYzxFUvOCDYwMyeuUWjtMgs2SEu-koGQAV"
                ),
                VendorEntity(
                    id = "v2",
                    name = "Vismaya Floral Arts",
                    category = "Decorators",
                    rating = 4.9f,
                    description = "Bespoke floral installations and traditional Mandap concepts for premium events.",
                    priceRange = "₹2,50,000 - ₹15,00,000",
                    location = "Sadashivanagar, Bengaluru",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDrVL9WGlyelms-iU-I1k_hdeDMUtsI6Ys-HM3Wua65dlaHKS-WfzklixeEMjqItE2L9oLTTqZK6ib25b4Gul3Ak0amdxRAeqgY_qj2brn0FwEBYSpctjoZM1HS71q614wTyP17a2FJ5Ka6JaJBg6t0f0Z3ZEAAxYbmVadwaEDOwPuzqY1FeXR5GCsSyC0SsoOKbCC5ePNQZ6sP1wtK2Ph3GPPXNlCfl9wKAFWxt8o6vo5ArAwhEFJ6"
                ),
                VendorEntity(
                    id = "v3",
                    name = "Nikita Henna Studio",
                    category = "Mehendi",
                    rating = 4.7f,
                    description = "Fusion styles, organic henna, and rapid application for large-scale events.",
                    priceRange = "₹15,000 - ₹45,000",
                    location = "Jayanagar, Bengaluru",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCSdHZnN9ye1utt20rxCYzcqy7-TN5Hy6R87eCNASfhTXsTAFlDUlmsXG407fu6ihjU-u2-XWyQCrsgEz5jVpIJrgn1jxd_SZ82uTZeden8MIB8K75LBrUogaDrGfSwaa-PZ4EZ3-V1sKT29QNu_o_MyzpKt9xpmYU50O_J30W3zFbPgrxUpxHXDO79t3EVROHiVJottoOs9H0Cs-E038rNTdZEWAaR0pK3XGmL2g7smfOPt6c3WOMI"
                ),
                VendorEntity(
                    id = "v4",
                    name = "Glow & Grace",
                    category = "Makeup Artists",
                    rating = 4.8f,
                    description = "HD Airbrush makeup and traditional bridal transformations for all skin tones.",
                    priceRange = "₹35,000 - ₹75,000",
                    location = "Koramangala, Bengaluru",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDfPYGPIlbZqx13mD2-JY-HsuDuKRl_n1mm7xUBPDqJsJWoj6qkO5ylCu2j48IH9YCysiOiiPHY4k3QW_mYpOXdmJcqXI1U0Ree0-KruM31P6RZwXrPQT8LVeL7oSs3QT_qkptQAnqSzKnDIIOjlNMDU2BegaUM3fbzCvAGXBWfxZdJLJqCUbLDc81yeX1Nn6MrwOFGs2EoYqmWsIgb3elpl9wP0rSn9ntDrUksEjrQc3Q6VLXVABEl"
                ),
                VendorEntity(
                    id = "v5",
                    name = "Eternal Frames",
                    category = "Photographers",
                    rating = 5.0f,
                    description = "Candid storytelling and cinematic wedding films with a focus on emotional depth.",
                    priceRange = "₹1,20,000 - ₹3,00,000",
                    location = "Whitefield, Bengaluru",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDdUsanD-Ulro28lpfFUNZgukVSs2r61vgBEQ2dLhNOhBpLDyzvRl_XVra9rgydI3zMEHhhseTp8cK68o717NUll43w9DCN3NS5Zf5xS9cp_xnTzCCVHKb4R9Ek27OIdYRTzoWIC3fSxG3QLycoO5HEGwWD6DUg8vFxKDPVVwyPQYlqECOw24p-jSgKklVqDHf81PVlEgQGeJKLrV4FMd-fCxDmmb28LIVKdXPNmKZVSwKtXBwz5TXj"
                ),
                VendorEntity(
                    id = "v6",
                    name = "Urban Utsav Designs",
                    category = "Theme Decor",
                    rating = 4.6f,
                    description = "Specialists in fusion-themed events and modern corporate-social crossovers.",
                    priceRange = "₹4,00,000 - ₹10,00,000",
                    location = "HSR Layout, Bengaluru",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuD_YDmIyNoMHAdXaqN4XQFBnh7agRpq6TXrs1dI8yh8LjfeL9TRbQe9Bhgr1iM3RjSu_y_J0xCSe6lTQYjRZ9mjuYj8_4fM842VhVlzbbG6Ij94TWKyJqV9dNFfQwSfd9jozQ_MLnl4cjlo5kUDKgyCPQg5-ljKjH5MMsqK1l5yexkh3a0RP2v4rAkk1k_d6qAspDQsqsDdeyFx_UvpdATjbHnAxJZNzB0Aa1XIQ84v_Nvx9ZbI6Pkp"
                ),
                VendorEntity(
                    id = "v7",
                    name = "Dilli Durbar Feasts",
                    category = "Caterers",
                    rating = 4.8f,
                    description = "Authentic North Indian cuisines, specializing in Tandoori and Awadhi delicacies.",
                    priceRange = "₹6,000 - ₹9,500 / plate",
                    location = "Malleshwaram, Bengaluru",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBxnA-OOf6SxL01J6-OBFD1UdqswAlEg7Kfc8cqiqRVezjtM08FM1o-TeEGMpuPI7oJHq0fCIxkrOrPP-UQ0C3PJ4lZku9Waz3ZBgePqCMvxuy7FZiq-iduYrha9Lch9yjJt19l--JD9rTullx8fIPuH4IRg736yNln6T8CP6QLTmCkGl3dtSOJVMUKrA0ZvN1TB0qnZFQJS6qXu8NR-nPMvV-qE-y-6y3Eg-QT487S4st7FqDk87rz"
                )
            )
            dao.insertVendors(initialVendors)

            // Seed Events
            val initialEvents = listOf(
                EventEntity(
                    id = "e1",
                    name = "The Singhania Gala",
                    eventType = "Wedding",
                    primaryDate = "Oct 12, 2024",
                    startTime = "18:00",
                    city = "Jaipur, RJ",
                    guestCount = 450,
                    budgetEstimate = 4500000.0,
                    status = "Active",
                    categoryBadge = "Heritage Wedding",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDjGXAGX02A9xmQwx85N736fBaaufmh3cjfE8hjdErBAtDGZ5xAJxZyOpef7Bz5Yi7-JlIWzBOlUhv_R06isgsfB3ZwTfHDMoLCtIX_ORzoiAFJ_5ofHcZHUNqYzwfklpfK8LOjJq3D1oN5E2386UayrLTar2WRz9_s8VFe1WqoOCwO_IqHqSZFxtjR3GvO3Bw8AQ6t80s5onHz6ah1HDRwKOGvj-M4Yea0LFHcNPR1mM-tGyBnvI_z"
                ),
                EventEntity(
                    id = "e2",
                    name = "NexGen Tech Summit",
                    eventType = "Corporate",
                    primaryDate = "Nov 05, 2024",
                    startTime = "09:30",
                    city = "Bengaluru, KA",
                    guestCount = 1200,
                    budgetEstimate = 3200000.0,
                    status = "Active",
                    categoryBadge = "Corporate Launch",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCO567PrQnLGxK-3lSXhR7KBbYUYAbWmpWJouqaTAOaqoKguuM-d9ZD0Q10cKr_X3RNktaHLpso5a8VqAL_6bUCP9dPBBGc8N0_Ws090oVPn0OERdpahTLfw2S6IejkdiDDy2cZOni4aheP1Du6CYXyEjpStao6xpBbA9UpReXg94iCyN46oST4JWKScZuw7-_Q3BDMpRCAkZKjzZcgPcwv8HFU2QL6Fhem9hdyUbpRFytlNyRYUJxM"
                )
            )
            for (e in initialEvents) {
                dao.insertEvent(e)
            }

            // Seed Payments
            val initialPayments = listOf(
                PaymentEntity("p1", "Royal Decor", "₹45,000", "Paid"),
                PaymentEntity("p2", "Gourmet Spice", "₹1.2L", "Pending"),
                PaymentEntity("p3", "Flash Media", "₹85,000", "Overdue"),
                PaymentEntity("p4", "Heritage Stays", "₹2.4L", "Paid")
            )
            dao.insertPayments(initialPayments)
        }
    }
}
