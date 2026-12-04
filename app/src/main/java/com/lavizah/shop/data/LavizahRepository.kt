package com.lavizah.shop.data

import com.lavizah.shop.model.AnalyticsPeriod
import com.lavizah.shop.model.CartItem
import com.lavizah.shop.model.ChatMessage
import com.lavizah.shop.model.Order
import com.lavizah.shop.model.OrderStatus
import com.lavizah.shop.model.PaymentMethod
import com.lavizah.shop.model.Product
import com.lavizah.shop.model.ProductCategory
import com.lavizah.shop.model.SalesPoint
import java.util.UUID

/**
 * Central commerce repository for Lavizah.
 * Structured to bridge the Shopify Storefront/Backend API (lavizah.com)
 * with local catalog caching, personalized recommendations, and AI assistant grounding.
 */
object LavizahRepository {

    fun getInitialCatalog(): List<Product> = listOf(
        // JEWELLERY
        Product(
            id = "jwl-01",
            name = "Royal Clover Stainless Bracelet",
            category = ProductCategory.JEWELLERY,
            pricePkr = 1850,
            originalPricePkr = 2300,
            description = "Anti-tarnish 18k gold-plated stainless steel clover bracelet. Waterproof, hypoallergenic, and designed for everyday royal elegance.",
            variants = listOf("Gold / Pearl", "Rose Gold / Onyx", "Silver / Crystal"),
            stockCount = 14,
            rating = 4.9,
            reviewCount = 86,
            isFeatured = true,
            isPopular = true,
            tags = listOf("anti-tarnish", "bracelet", "royal", "gift", "everyday"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "jwl-02",
            name = "YSL-Inspired Pendant & Stud Set",
            category = ProductCategory.JEWELLERY,
            pricePkr = 2450,
            originalPricePkr = 2950,
            description = "Sleek monogram-inspired pendant necklace paired with matching dainty stud earrings in a velvet Lavizah keepsake pouch.",
            variants = listOf("Gold", "Silver"),
            stockCount = 4,
            rating = 4.8,
            reviewCount = 52,
            isFeatured = true,
            isNewArrival = true,
            tags = listOf("necklace", "pendant", "party", "gift", "luxury"),
            accentHex = 0xFF7E4A6E
        ),
        Product(
            id = "jwl-03",
            name = "Seoul Pearl Drop Stud Earrings",
            category = ProductCategory.JEWELLERY,
            pricePkr = 1150,
            description = "Minimalist Korean-style freshwater pearl drop studs that elevate both casual shirts and festive outfits.",
            variants = listOf("Ivory Pearl", "Blush Pearl"),
            stockCount = 22,
            rating = 4.7,
            reviewCount = 41,
            isNewArrival = true,
            tags = listOf("korean", "earrings", "pearl", "cute", "minimal"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "jwl-04",
            name = "Noor Meenakari Royal Jhumkas",
            category = ProductCategory.JEWELLERY,
            pricePkr = 1950,
            originalPricePkr = 2400,
            description = "Hand-finished traditional jhumkas with delicate pearl ghungroo drops and rose-enamel detailing.",
            variants = listOf("Crimson Rose", "Plum Gold"),
            stockCount = 3,
            rating = 4.9,
            reviewCount = 67,
            isPopular = true,
            tags = listOf("jhumka", "traditional", "festive", "earrings", "royal"),
            accentHex = 0xFF7E4A6E
        ),

        // COSMETICS
        Product(
            id = "cos-01",
            name = "Velvet Peptide Lip Gloss",
            category = ProductCategory.COSMETICS,
            pricePkr = 1450,
            originalPricePkr = 1750,
            description = "High-shine restorative lip treatment with shea butter and peptides for a cushiony, non-sticky glass finish.",
            variants = listOf("Ribbon Pink", "Raspberry Jelly", "Toast Caramel", "Clear Glaze"),
            stockCount = 19,
            rating = 4.9,
            reviewCount = 124,
            isFeatured = true,
            isPopular = true,
            tags = listOf("lip gloss", "makeup", "cute", "trending", "everyday"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "cos-02",
            name = "Dewy Pocket Cream Blush",
            category = ProductCategory.COSMETICS,
            pricePkr = 1650,
            description = "Buildable, pocket-sized satin cream blush that melts seamlessly onto cheeks and lips for a natural flushed glow.",
            variants = listOf("Petal Rose", "Plum Berry", "Peach Sorbet"),
            stockCount = 11,
            rating = 4.8,
            reviewCount = 73,
            isNewArrival = true,
            isPopular = true,
            tags = listOf("blush", "makeup", "cheek", "pocket", "cute"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "cos-03",
            name = "Royal Shimmer Body & Hair Mist",
            category = ProductCategory.COSMETICS,
            pricePkr = 2200,
            originalPricePkr = 2600,
            description = "Soft floral-vanilla mist infused with micro-fine rose gold shimmer for luminous skin and long-lasting fragrance.",
            variants = listOf("Rose Vanilla 100ml", "Velvet Plum 100ml"),
            stockCount = 5,
            rating = 4.7,
            reviewCount = 39,
            isFeatured = true,
            tags = listOf("perfume", "mist", "fragrance", "gift", "royal"),
            accentHex = 0xFF7E4A6E
        ),

        // GIFTS
        Product(
            id = "gft-01",
            name = "Lavizah Royal Aesthetic Gift Box",
            category = ProductCategory.GIFTS,
            pricePkr = 3950,
            originalPricePkr = 4600,
            description = "Curated luxury hamper featuring a gold clover bracelet, peptide lip gloss, pearl hair claw, scented tealight, and handwritten note card.",
            variants = listOf("Blush Pink Edition", "Royal Plum Edition"),
            stockCount = 8,
            rating = 5.0,
            reviewCount = 94,
            isFeatured = true,
            isPopular = true,
            tags = listOf("gift", "hamper", "birthday", "best friend", "box"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "gft-02",
            name = "Forever Rose & Diamond Pen Bouquet",
            category = ProductCategory.GIFTS,
            pricePkr = 2350,
            description = "Aesthetic mini silk-rose bouquet paired with Lavizah's signature crystal diamond ink pen and satin ribbon wrap.",
            variants = listOf("Crimson Rose", "Cream Ivory"),
            stockCount = 10,
            rating = 4.8,
            reviewCount = 47,
            isNewArrival = true,
            tags = listOf("bouquet", "gift", "stationery", "cute", "birthday"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "gft-03",
            name = "Self-Care Princess Mini Basket",
            category = ProductCategory.GIFTS,
            pricePkr = 2950,
            description = "Cute woven basket packed with a satin scrunchie, sheet mask, pocket blush, and mini mirror.",
            variants = listOf("Pink Ribbon", "Sage Cream"),
            stockCount = 0,
            rating = 4.9,
            reviewCount = 31,
            tags = listOf("gift", "basket", "self care", "cute"),
            accentHex = 0xFF7E4A6E
        ),

        // OUTFITS
        Product(
            id = "out-01",
            name = "Amara Pleated Satin Maxi Skirt",
            category = ProductCategory.OUTFITS,
            pricePkr = 3450,
            originalPricePkr = 4100,
            description = "Flowy high-waisted pleated satin maxi skirt with an elastic comfort waistband and luminous drape.",
            variants = listOf("Plum Wine - S", "Plum Wine - M", "Sage Ivory - S", "Sage Ivory - M", "Jet Black - L"),
            stockCount = 9,
            rating = 4.8,
            reviewCount = 58,
            isFeatured = true,
            isPopular = true,
            tags = listOf("skirt", "maxi", "outfit", "royal", "modest"),
            accentHex = 0xFF7E4A6E
        ),
        Product(
            id = "out-02",
            name = "Celeste Poplin Button-Down Shirt",
            category = ProductCategory.OUTFITS,
            pricePkr = 2750,
            description = "Crisp tailored cotton-poplin shirt with subtle pearl buttons and relaxed puff sleeves for effortless chic styling.",
            variants = listOf("Crisp White - S", "Crisp White - M", "Blush Pink - M", "Blush Pink - L"),
            stockCount = 15,
            rating = 4.7,
            reviewCount = 44,
            isNewArrival = true,
            tags = listOf("shirt", "top", "outfit", "casual", "chic"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "out-03",
            name = "Zoya Velvet Co-ord Set",
            category = ProductCategory.OUTFITS,
            pricePkr = 5200,
            originalPricePkr = 5900,
            description = "Two-piece royal co-ord featuring a relaxed tunic shirt and wide-leg trousers in breathable silk-blend crepe.",
            variants = listOf("Royal Rose - S", "Royal Rose - M", "Royal Rose - L"),
            stockCount = 4,
            rating = 4.9,
            reviewCount = 36,
            isFeatured = true,
            tags = listOf("coord", "dress", "outfit", "party", "royal"),
            accentHex = 0xFF7E4A6E
        ),

        // HAIR ACCESSORIES
        Product(
            id = "har-01",
            name = "Korean Matte Floral Claw Clip Set",
            category = ProductCategory.HAIR_ACCESSORIES,
            pricePkr = 890,
            originalPricePkr = 1150,
            description = "Set of 3 strong-grip matte acrylic flower & bow hair claws designed for thick and fine hair alike.",
            variants = listOf("Rose & Cream", "Plum & Sage", "Classic Noir"),
            stockCount = 28,
            rating = 4.9,
            reviewCount = 112,
            isFeatured = true,
            isPopular = true,
            tags = listOf("hair clip", "claw", "korean", "cute", "accessory"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "har-02",
            name = "Silk Satin Bow Barrette",
            category = ProductCategory.HAIR_ACCESSORIES,
            pricePkr = 650,
            description = "Oversized double-layer mulberry satin bow clip that adds an instant coquette royal finish to any hairstyle.",
            variants = listOf("Crimson Rose", "Ivory Cream", "Royal Plum"),
            stockCount = 18,
            rating = 4.8,
            reviewCount = 63,
            isNewArrival = true,
            tags = listOf("bow", "ribbon", "cute", "coquette", "hair"),
            accentHex = 0xFFDA004D
        ),
        Product(
            id = "har-03",
            name = "Pearl Padded Velvet Headband",
            category = ProductCategory.HAIR_ACCESSORIES,
            pricePkr = 1100,
            description = "Cushioned royal velvet headband hand-embellished with faux pearls for comfortable all-day wear.",
            variants = listOf("Plum Velvet", "Black Velvet"),
            stockCount = 2,
            rating = 4.7,
            reviewCount = 29,
            tags = listOf("headband", "pearl", "royal", "hair"),
            accentHex = 0xFF7E4A6E
        )
    )

    fun getInitialOrders(catalog: List<Product>): List<Order> {
        val byId = catalog.associateBy { it.id }
        return listOf(
            Order(
                id = "LVZ-1042",
                customerName = "Amina Tariq",
                phone = "+92 300 1234567",
                address = "House 14, Street 7, F-7/2",
                city = "Islamabad",
                items = listOfNotNull(
                    byId["jwl-01"]?.let { CartItem(it, "Gold / Pearl", 1) },
                    byId["cos-01"]?.let { CartItem(it, "Ribbon Pink", 1) }
                ),
                subtotalPkr = 3300,
                discountPkr = 330,
                shippingPkr = 0,
                totalPkr = 2970,
                paymentMethod = PaymentMethod.COD,
                status = OrderStatus.SHIPPED,
                createdAtLabel = "Yesterday, 4:15 PM",
                shopifyOrderRef = "#SHP-8842"
            ),
            Order(
                id = "LVZ-1041",
                customerName = "Zainab Raza",
                phone = "+92 321 9876543",
                address = "Flat 4B, Clifton Block 5",
                city = "Karachi",
                items = listOfNotNull(
                    byId["gft-01"]?.let { CartItem(it, "Blush Pink Edition", 1) }
                ),
                subtotalPkr = 3950,
                discountPkr = 0,
                shippingPkr = 0,
                totalPkr = 3950,
                paymentMethod = PaymentMethod.CARD,
                status = OrderStatus.CONFIRMED,
                createdAtLabel = "Today, 11:20 AM",
                shopifyOrderRef = "#SHP-8841"
            ),
            Order(
                id = "LVZ-1039",
                customerName = "Hira Malik",
                phone = "+92 333 4567890",
                address = "22-C Gulberg III",
                city = "Lahore",
                items = listOfNotNull(
                    byId["out-01"]?.let { CartItem(it, "Plum Wine - M", 1) },
                    byId["har-01"]?.let { CartItem(it, "Rose & Cream", 2) }
                ),
                subtotalPkr = 5230,
                discountPkr = 0,
                shippingPkr = 0,
                totalPkr = 5230,
                paymentMethod = PaymentMethod.WALLET,
                status = OrderStatus.DELIVERED,
                createdAtLabel = "3 days ago",
                shopifyOrderRef = "#SHP-8839"
            )
        )
    }

    /**
     * Personalized product suggestions based on category, shared tags, and wishlist/cart signals.
     */
    fun getRecommendationsForProduct(
        product: Product,
        catalog: List<Product>,
        limit: Int = 4
    ): List<Product> {
        return catalog
            .filter { it.id != product.id && it.stockCount > 0 }
            .sortedByDescending { candidate ->
                var score = 0
                if (candidate.category == product.category) score += 5
                score += candidate.tags.intersect(product.tags.toSet()).size * 3
                if (candidate.isPopular) score += 2
                score
            }
            .take(limit)
    }

    fun getPersonalizedSuggestions(
        catalog: List<Product>,
        wishlistIds: Set<String>,
        cartProductIds: Set<String>,
        limit: Int = 6
    ): List<Product> {
        val preferredCategories = catalog
            .filter { it.id in wishlistIds || it.id in cartProductIds }
            .map { it.category }
            .toSet()

        return if (preferredCategories.isEmpty()) {
            catalog.filter { it.isPopular || it.isFeatured }.take(limit)
        } else {
            catalog
                .filter { it.id !in cartProductIds && it.stockCount > 0 }
                .sortedByDescending { p ->
                    (if (p.category in preferredCategories) 10 else 0) +
                        (if (p.isPopular) 3 else 0) +
                        (if (p.isFeatured) 2 else 0)
                }
                .take(limit)
        }
    }

    /**
     * Grounded AI Shopping Assistant & Support response generator.
     * Uses only verified catalog items and approved Lavizah store policies.
     */
    fun generateAssistantReply(
        query: String,
        catalog: List<Product>
    ): ChatMessage {
        val q = query.lowercase()
        val maxBudget = Regex("""(?:under|below|less than|budget|rs\.?|pkr)\s*(\d{3,5})""")
            .find(q)?.groupValues?.getOrNull(1)?.toIntOrNull()

        val wantsHuman = listOf("human", "agent", "person", "refund", "cancel order", "complaint", "damaged")
            .any { it in q }

        if (wantsHuman) {
            return ChatMessage(
                id = UUID.randomUUID().toString(),
                text = "I can connect you directly with Lavizah Human Support for order-specific or account requests. Tap below to open a support ticket or WhatsApp our care team (Mon–Sat, 10 AM – 8 PM PKT).",
                isFromUser = false,
                showHumanSupportAction = true
            )
        }

        if ("delivery" in q || "shipping" in q || "cod" in q || "cash on delivery" in q) {
            return ChatMessage(
                id = UUID.randomUUID().toString(),
                text = "Lavizah delivers nationwide across Pakistan in 2–4 working days! Standard shipping is Rs. 200, and orders above Rs. 3,000 qualify for FREE shipping. Cash on Delivery (COD), Card, and JazzCash/Easypaisa are supported.",
                isFromUser = false
            )
        }

        if ("return" in q || "exchange" in q || "size" in q) {
            return ChatMessage(
                id = UUID.randomUUID().toString(),
                text = "We offer a 7-day easy exchange policy on unused outfits and accessories with original tags. Cosmetics & earrings are final sale for hygiene reasons unless received damaged.",
                isFromUser = false
            )
        }

        val matchedCategory = when {
            "jewel" in q || "bracelet" in q || "ring" in q || "earring" in q || "jhumka" in q || "necklace" in q ->
                ProductCategory.JEWELLERY
            "cosmetic" in q || "makeup" in q || "lip" in q || "gloss" in q || "blush" in q || "perfume" in q || "mist" in q ->
                ProductCategory.COSMETICS
            "gift" in q || "hamper" in q || "birthday" in q || "bouquet" in q || "friend" in q ->
                ProductCategory.GIFTS
            "outfit" in q || "skirt" in q || "shirt" in q || "dress" in q || "coord" in q ->
                ProductCategory.OUTFITS
            "hair" in q || "clip" in q || "claw" in q || "bow" in q || "headband" in q ->
                ProductCategory.HAIR_ACCESSORIES
            else -> null
        }

        val keywords = q.split(Regex("""\s+""")).filter { it.length >= 3 }
        val candidates = catalog
            .filter { it.stockCount > 0 }
            .filter { maxBudget == null || it.pricePkr <= maxBudget }
            .filter { matchedCategory == null || it.category == matchedCategory }
            .sortedByDescending { product ->
                val textBlob = "${product.name} ${product.description} ${product.tags.joinToString(" ")}".lowercase()
                keywords.count { it in textBlob } * 4 + (if (product.isPopular) 2 else 0)
            }
            .take(3)

        if (candidates.isEmpty()) {
            return ChatMessage(
                id = UUID.randomUUID().toString(),
                text = "I couldn't find an exact in-stock match for that in our current catalog. Try browsing our Jewellery, Cosmetics, Gifts, Outfits, or Hair Accessories — or tap below if you'd like human assistance!",
                isFromUser = false,
                showHumanSupportAction = true
            )
        }

        val budgetNote = maxBudget?.let { " under Rs. $it" } ?: ""
        val catNote = matchedCategory?.displayName?.let { " in $it" } ?: ""
        return ChatMessage(
            id = UUID.randomUUID().toString(),
            text = "Here are my top in-stock Lavizah picks$catNote$budgetNote! Tap any item below to view variants and add to your bag:",
            isFromUser = false,
            recommendedProducts = candidates
        )
    }

    fun getSalesAnalytics(period: AnalyticsPeriod, orders: List<Order>): List<SalesPoint> {
        val liveTotal = orders.sumOf { it.totalPkr }
        return when (period) {
            AnalyticsPeriod.DAILY -> listOf(
                SalesPoint("Mon", 12400, 4),
                SalesPoint("Tue", 18900, 6),
                SalesPoint("Wed", 15200, 5),
                SalesPoint("Thu", 24600, 8),
                SalesPoint("Fri", 31800, 11),
                SalesPoint("Sat", 28400, 9),
                SalesPoint("Today", liveTotal.coerceAtLeast(14500), orders.size)
            )
            AnalyticsPeriod.WEEKLY -> listOf(
                SalesPoint("W1", 74500, 24),
                SalesPoint("W2", 92100, 31),
                SalesPoint("W3", 86400, 28),
                SalesPoint("W4", (105000 + liveTotal), 34 + orders.size)
            )
            AnalyticsPeriod.MONTHLY -> listOf(
                SalesPoint("Aug", 245000, 82),
                SalesPoint("Sep", 298000, 96),
                SalesPoint("Oct", 342000, 112),
                SalesPoint("Nov", 389000, 129),
                SalesPoint("Dec", 412000 + liveTotal, 136 + orders.size)
            )
        }
    }
}
