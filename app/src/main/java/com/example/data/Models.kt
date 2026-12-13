package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class ProductCategory(val label: String, val artworkKey: String) {
    ALL("All", "category_all"),
    MOBILES("Mobiles", "phone_pro"),
    ELECTRONICS("Electronics", "headphones"),
    FASHION("Fashion", "sneakers"),
    HOME("Home", "espresso"),
    APPLIANCES("Appliances", "vacuum"),
    BEAUTY("Beauty", "serum"),
    SPORTS("Sports", "dumbbells");

    companion object {
        fun fromNameSafe(raw: String): ProductCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) }
                ?: ELECTRONICS
    }
}

enum class SortOption(val label: String) {
    POPULAR("Relevance"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    DISCOUNT("Top Discounts")
}

data class CatalogProduct(
    val id: String,
    val title: String,
    val brand: String,
    val category: ProductCategory,
    val priceInr: Long,
    val mrpInr: Long,
    val rating: Double,
    val reviewCount: Int,
    val sellerName: String,
    val assured: Boolean,
    val deliveryText: String,
    val description: String,
    val highlights: List<String>,
    val variants: List<String>,
    val artworkKey: String,
    val sellerListingId: String? = null,
    val stockCount: Int = 50,
    val active: Boolean = true,
    val bankOffer: String = "10% instant discount on Select Bank Cards"
) {
    val discountPercent: Int
        get() = if (mrpInr > priceInr && mrpInr > 0L) {
            (((mrpInr - priceInr) * 100L) / mrpInr).toInt().coerceIn(1, 95)
        } else 0
}

data class PromoCoupon(
    val code: String,
    val title: String,
    val minCartInr: Long,
    val discountInr: Long,
    val percentOff: Int = 0,
    val maxDiscountInr: Long = 0L
) {
    fun computeDiscount(subtotalInr: Long): Long {
        if (subtotalInr < minCartInr) return 0L
        return if (percentOff > 0) {
            val pct = (subtotalInr * percentOff) / 100L
            if (maxDiscountInr > 0L) minOf(pct, maxDiscountInr) else pct
        } else {
            minOf(discountInr, subtotalInr)
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val plusMember: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val title: String = "",
    val brand: String = "",
    val category: String = "",
    val variantLabel: String = "",
    val priceInr: Long = 0L,
    val mrpInr: Long = 0L,
    val quantity: Long = 1L,
    val sellerName: String = "",
    val artworkKey: String = "",
    @ServerTimestamp val addedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val discountPercent: Int
        get() = if (mrpInr > priceInr && mrpInr > 0L) {
            (((mrpInr - priceInr) * 100L) / mrpInr).toInt().coerceIn(1, 95)
        } else 0
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val title: String = "",
    val brand: String = "",
    val category: String = "",
    val priceInr: Long = 0L,
    val mrpInr: Long = 0L,
    val sellerName: String = "",
    val artworkKey: String = "",
    @ServerTimestamp val addedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeliveryAddress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val street: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val addressType: String = "HOME",
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun formattedSummary(): String = "$fullName • $street, $city, $state - $pincode ($phone)"
}

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val itemsSummary: String = "",
    val itemCount: Long = 1L,
    val subtotalInr: Long = 0L,
    val discountInr: Long = 0L,
    val totalPaidInr: Long = 0L,
    val paymentMethod: String = "UPI",
    val status: String = "CONFIRMED",
    val deliveryAddressText: String = "",
    val primaryArtworkKey: String = "phone_pro",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SellerListing(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val brand: String = "",
    val category: String = "",
    val description: String = "",
    val priceInr: Long = 0L,
    val mrpInr: Long = 0L,
    val stockCount: Long = 1L,
    val sellerName: String = "",
    val artworkKey: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCatalogProduct(): CatalogProduct {
        val cat = ProductCategory.fromNameSafe(category)
        return CatalogProduct(
            id = "seller_$id",
            title = title,
            brand = brand,
            category = cat,
            priceInr = priceInr,
            mrpInr = mrpInr,
            rating = 4.8,
            reviewCount = 12,
            sellerName = sellerName,
            assured = true,
            deliveryText = "Express 2-Day Delivery",
            description = description,
            highlights = listOf(
                "Listed directly by verified ShopKart seller",
                "Stock available: $stockCount units",
                "7-day easy replacement guarantee"
            ),
            variants = listOf("Standard"),
            artworkKey = artworkKey.ifBlank { cat.artworkKey },
            sellerListingId = id,
            stockCount = stockCount.toInt(),
            active = active
        )
    }
}

fun formatInr(amount: Long): String {
    val formatter = DecimalFormat("#,##,##0", DecimalFormatSymbols(Locale("en", "IN")))
    return "₹${formatter.format(amount)}"
}
