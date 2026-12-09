package com.example.data.local

internal const val MUMBAI_VENDOR_LOCATION = "Mumbai, Maharashtra"

internal val mumbaiVendors = listOf(
    mumbaiVendor(
        "mumbai-foodlink", "Foodlink", "Caterers",
        "Event catering for weddings and corporate functions.",
        "https://www.foodlink.global/"
    ),
    mumbaiVendor(
        "mumbai-perfect-decor", "Perfect Décor", "Decorators",
        "Chembur-based floral installations and wedding venue styling.",
        "https://www.weddingplz.com/mumbai/decorators/perfect-decor-chembur"
    ),
    mumbaiVendor(
        "mumbai-jyoti-chheda", "Jyoti Chheda", "Mehendi",
        "Bridal mehendi and henna designs in Chembur.",
        "https://lbb.in/mumbai/jyoti-chheda-58feea/"
    ),
    mumbaiVendor(
        "mumbai-namrata-soni", "Namrata Soni", "Makeup Artists",
        "Bridal makeup and hair services for wedding functions.",
        "https://www.namratasoniacademy.com/faq"
    ),
    mumbaiVendor(
        "mumbai-the-wedding-story", "The Wedding Story", "Photographers",
        "Wedding photography and cinematic films from Andheri West.",
        "https://www.theweddingstory.com/contactpage"
    ),
    mumbaiVendor(
        "mumbai-dreamzkrraft", "DreamzKrraft", "Theme Decor",
        "Wedding planning, event design, and themed décor from Santacruz West.",
        "https://dreamzkraft.com/contact/"
    )
)

private fun mumbaiVendor(
    id: String,
    name: String,
    category: String,
    description: String,
    websiteUrl: String
) = VendorEntity(
    id = id,
    name = name,
    category = category,
    description = description,
    location = MUMBAI_VENDOR_LOCATION,
    priceRange = "Contact for pricing",
    rating = 0f,
    imageUrl = "",
    websiteUrl = websiteUrl
)
