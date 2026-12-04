package com.lavizah.shop.model

enum class ProductCategory(val displayName: String, val subtitle: String) {
    OUTFITS("Outfits & Clothing", "Co-ords, maxi skirts, shirts & dresses"),
    JEWELLERY("Jewellery", "Bracelets, rings, earrings & pendants"),
    COSMETICS("Cosmetics", "Lip glosses, pocket blushes & glow"),
    GIFTS("Gifts", "Curated boxes, hampers & bouquets"),
    HAIR_ACCESSORIES("Hair Accessories", "Korean clips, claws & ribbons")
}

enum class StockStatus(val label: String) {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock")
}

enum class SortOption(val label: String) {
    POPULAR("Popular"),
    NEWEST("Newest"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

enum class OrderStatus(val label: String, val stepIndex: Int) {
    PLACED("Order Placed", 0),
    CONFIRMED("Confirmed", 1),
    PACKED("Packed", 2),
    SHIPPED("Shipped", 3),
    DELIVERED("Delivered", 4)
}

enum class PaymentMethod(val title: String, val subtitle: String) {
    COD("Cash on Delivery (COD)", "Pay in cash upon delivery across Pakistan"),
    CARD("Credit / Debit Card", "Secured via Shopify Payments / Visa & Mastercard"),
    WALLET("JazzCash / Easypaisa", "Instant mobile wallet checkout")
}

data class Product(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val pricePkr: Int,
    val originalPricePkr: Int? = null,
    val costPricePkr: Int = (pricePkr * 0.55).toInt(),
    val description: String,
    val variants: List<String>,
    val stockCount: Int,
    val rating: Double,
    val reviewCount: Int,
    val isFeatured: Boolean = false,
    val isNewArrival: Boolean = false,
    val isPopular: Boolean = false,
    val tags: List<String> = emptyList(),
    val imageUrl: String? = null,
    val accentHex: Long = 0xFF7B3FA0
) {
    val stockStatus: StockStatus
        get() = when {
            stockCount <= 0 -> StockStatus.OUT_OF_STOCK
            stockCount <= 5 -> StockStatus.LOW_STOCK
            else -> StockStatus.IN_STOCK
        }

    val profitPerUnitPkr: Int
        get() = (pricePkr - costPricePkr).coerceAtLeast(0)

    val marginPercent: Int
        get() = if (pricePkr > 0) ((profitPerUnitPkr * 100) / pricePkr) else 0
}

data class CartItem(
    val product: Product,
    val selectedVariant: String,
    val quantity: Int
) {
    val lineTotalPkr: Int get() = product.pricePkr * quantity
}

data class Order(
    val id: String,
    val customerName: String,
    val phone: String,
    val address: String,
    val city: String,
    val items: List<CartItem>,
    val subtotalPkr: Int,
    val discountPkr: Int,
    val shippingPkr: Int,
    val totalPkr: Int,
    val paymentMethod: PaymentMethod,
    val status: OrderStatus,
    val createdAtLabel: String,
    val shopifyOrderRef: String,
    val trackingNumber: String = "",
    val courierName: String = "TCS Express"
)

data class UserProfile(
    val name: String = "Amina Tariq",
    val email: String = "amina@lavizah.com",
    val phone: String = "+92 300 1234567",
    val address: String = "House 14, Street 7, F-7/2",
    val city: String = "Islamabad",
    val isSignedIn: Boolean = false,
    val isAdmin: Boolean = false
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val recommendedProducts: List<Product> = emptyList(),
    val showHumanSupportAction: Boolean = false,
    val timestamp: String = "Just now"
)

enum class AnalyticsPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class SalesPoint(
    val label: String,
    val revenuePkr: Int,
    val orderCount: Int
)

data class ProductBenefitInsight(
    val product: Product,
    val unitsSold: Int,
    val totalRevenuePkr: Int,
    val totalProfitPkr: Int,
    val benefitScore: Int,
    val recommendation: String
)

data class ShopifySyncInfo(
    val storeDomain: String = "lavizah.com",
    val isConnected: Boolean = true,
    val lastSyncedLabel: String = "Synced 2 mins ago",
    val syncedProductsCount: Int = 20
)
