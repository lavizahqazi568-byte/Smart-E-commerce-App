package com.lavizah.shop.data

import com.lavizah.shop.model.AnalyticsPeriod
import com.lavizah.shop.model.CartItem
import com.lavizah.shop.model.ChatMessage
import com.lavizah.shop.model.Order
import com.lavizah.shop.model.OrderStatus
import com.lavizah.shop.model.PaymentMethod
import com.lavizah.shop.model.Product
import com.lavizah.shop.model.ProductBenefitInsight
import com.lavizah.shop.model.ProductCategory
import com.lavizah.shop.model.SalesPoint
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Central commerce repository for Lavizah.
 * Supports live Shopify storefront fetching (lavizah.com/products.json),
 * clothing-focused catalog defaults, AI shopping assistance, and AI profit analysis.
 */
object LavizahRepository {

    fun getInitialCatalog(): List<Product> = listOf(
        // OUTFITS & CLOTHING (Major Focus from lavizah.com)
        Product(
            id = "out-01",
            name = "Lilac Peplum Top & Ombre Chiffon Skirt Outfit",
            category = ProductCategory.OUTFITS,
            pricePkr = 4650,
            originalPricePkr = 5400,
            costPricePkr = 2350,
            description = "Signature Lavizah lavender-lilac peplum top paired with a flowing ombre chiffon maxi skirt. Custom sizing available.",
            variants = listOf("Lilac - S", "Lilac - M", "Lilac - L", "Custom Size"),
            stockCount = 12,
            rating = 4.9,
            reviewCount = 92,
            isFeatured = true,
            isNewArrival = true,
            isPopular = true,
            tags = listOf("lilac", "peplum", "skirt", "outfit", "clothing", "royal"),
            imageUrl = "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF7B3FA0
        ),
        Product(
            id = "out-02",
            name = "Cropped Blazer & Pleated Skirt Co-Ord Set",
            category = ProductCategory.OUTFITS,
            pricePkr = 5200,
            originalPricePkr = 5950,
            costPricePkr = 2600,
            description = "Structured cropped blazer with matching inner top and crisp pleated skirt for an effortless royal-chic silhouette.",
            variants = listOf("Lavender Mist - S", "Lavender Mist - M", "Charcoal - M", "Ivory - L"),
            stockCount = 9,
            rating = 4.9,
            reviewCount = 78,
            isFeatured = true,
            isPopular = true,
            tags = listOf("blazer", "skirt", "coord", "outfit", "clothing", "formal"),
            imageUrl = "https://images.unsplash.com/photo-1539008835657-9e8e9680c956?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF6A3E75
        ),
        Product(
            id = "out-03",
            name = "4-Tiered Maxi Skirt & White Bow Top Co-Ord",
            category = ProductCategory.OUTFITS,
            pricePkr = 4250,
            originalPricePkr = 4900,
            costPricePkr = 2100,
            description = "Flowy 4-tiered modest maxi skirt paired with a dainty bow-tie blouse for campus, brunch, and festive gatherings.",
            variants = listOf("Lilac & White - S", "Lilac & White - M", "Sage & White - M"),
            stockCount = 14,
            rating = 4.8,
            reviewCount = 64,
            isFeatured = true,
            isNewArrival = true,
            tags = listOf("tiered", "skirt", "bow", "top", "coord", "clothing"),
            imageUrl = "https://images.unsplash.com/photo-1496747611176-843222e1e57c?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFFB57EDC
        ),
        Product(
            id = "out-04",
            name = "Amara Pleated Satin Maxi Skirt",
            category = ProductCategory.OUTFITS,
            pricePkr = 3450,
            originalPricePkr = 4100,
            costPricePkr = 1650,
            description = "Luminous high-waisted pleated satin maxi skirt with an elastic comfort waistband and fluid royal drape.",
            variants = listOf("Royal Plum - S", "Royal Plum - M", "Lavender - M", "Jet Black - L"),
            stockCount = 11,
            rating = 4.8,
            reviewCount = 81,
            isFeatured = true,
            isPopular = true,
            tags = listOf("skirt", "maxi", "satin", "outfit", "clothing", "modest"),
            imageUrl = "https://images.unsplash.com/photo-1583496661160-fb5886a0aaaa?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF7B3FA0
        ),
        Product(
            id = "out-05",
            name = "Sage & Ivory Modest Two-Piece Maxi Set",
            category = ProductCategory.OUTFITS,
            pricePkr = 4800,
            costPricePkr = 2400,
            description = "Breathable modest two-piece maxi dress set with tailored cuff sleeves and relaxed draped silhouette.",
            variants = listOf("Sage Ivory - S", "Sage Ivory - M", "Lavender Ivory - L"),
            stockCount = 7,
            rating = 4.8,
            reviewCount = 49,
            isNewArrival = true,
            tags = listOf("maxi", "dress", "modest", "two-piece", "clothing"),
            imageUrl = "https://images.unsplash.com/photo-1566174053879-31528523f8ae?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF6A3E75
        ),
        Product(
            id = "out-06",
            name = "Luxury Black Maxi Dress with Sequin Jacket",
            category = ProductCategory.OUTFITS,
            pricePkr = 5900,
            originalPricePkr = 6600,
            costPricePkr = 2900,
            description = "Evening-ready black maxi dress layered with a shimmering sequin jacket for weddings and formal dinners.",
            variants = listOf("Black / Silver - S", "Black / Silver - M", "Black / Silver - L"),
            stockCount = 4,
            rating = 5.0,
            reviewCount = 55,
            isFeatured = true,
            isPopular = true,
            tags = listOf("maxi", "dress", "sequin", "party", "clothing", "evening"),
            imageUrl = "https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF5A287A
        ),
        Product(
            id = "out-07",
            name = "Lavender Bow-Neck Chiffon Maxi Dress",
            category = ProductCategory.OUTFITS,
            pricePkr = 4100,
            costPricePkr = 1950,
            description = "Graceful bow-neck long dress in soft chiffon with lined bodice and dreamy flared hem.",
            variants = listOf("Soft Lavender - S", "Soft Lavender - M", "Royal Lilac - L"),
            stockCount = 10,
            rating = 4.7,
            reviewCount = 43,
            isNewArrival = true,
            tags = listOf("dress", "maxi", "bow", "lavender", "clothing"),
            imageUrl = "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFFB57EDC
        ),
        Product(
            id = "out-08",
            name = "Celeste Poplin Button-Down Shirt",
            category = ProductCategory.OUTFITS,
            pricePkr = 2750,
            costPricePkr = 1300,
            description = "Crisp tailored cotton-poplin shirt with subtle pearl buttons and relaxed puff sleeves for everyday chic styling.",
            variants = listOf("Crisp White - S", "Crisp White - M", "Soft Lilac - M", "Soft Lilac - L"),
            stockCount = 16,
            rating = 4.7,
            reviewCount = 58,
            isPopular = true,
            tags = listOf("shirt", "top", "button-down", "outfit", "clothing"),
            imageUrl = "https://images.unsplash.com/photo-1598033129183-c4f50c736f10?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF7B3FA0
        ),
        Product(
            id = "out-09",
            name = "Umbrella Skirt with Elastic Waist Belt",
            category = ProductCategory.OUTFITS,
            pricePkr = 3200,
            costPricePkr = 1500,
            description = "Full-flare umbrella skirt with sculpted elastic waist belt for effortless twirl and all-day comfort.",
            variants = listOf("Deep Plum - S/M", "Lilac Grey - S/M", "Classic Black - L"),
            stockCount = 13,
            rating = 4.8,
            reviewCount = 37,
            tags = listOf("skirt", "umbrella", "outfit", "clothing"),
            accentHex = 0xFF6A3E75
        ),
        Product(
            id = "out-10",
            name = "Zoya Velvet Royal Co-Ord Set",
            category = ProductCategory.OUTFITS,
            pricePkr = 5400,
            originalPricePkr = 6200,
            costPricePkr = 2650,
            description = "Two-piece royal co-ord featuring a relaxed tunic shirt and wide-leg trousers in plush silk-velvet blend.",
            variants = listOf("Royal Purple - S", "Royal Purple - M", "Royal Purple - L"),
            stockCount = 3,
            rating = 4.9,
            reviewCount = 44,
            isFeatured = true,
            tags = listOf("coord", "velvet", "outfit", "clothing", "winter"),
            accentHex = 0xFF5A287A
        ),

        // JEWELLERY
        Product(
            id = "jwl-01",
            name = "Royal Clover Stainless Bracelet",
            category = ProductCategory.JEWELLERY,
            pricePkr = 1850,
            originalPricePkr = 2300,
            costPricePkr = 780,
            description = "Anti-tarnish 18k gold-plated stainless steel clover bracelet. Waterproof, hypoallergenic, and designed for everyday royal elegance.",
            variants = listOf("Gold / Pearl", "Lilac Enamel / Gold", "Silver / Crystal"),
            stockCount = 18,
            rating = 4.9,
            reviewCount = 86,
            isFeatured = true,
            isPopular = true,
            tags = listOf("anti-tarnish", "bracelet", "royal", "gift"),
            imageUrl = "https://images.unsplash.com/photo-1611591437281-460bfbe1220a?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF7B3FA0
        ),
        Product(
            id = "jwl-02",
            name = "YSL-Inspired Pendant & Stud Set",
            category = ProductCategory.JEWELLERY,
            pricePkr = 2450,
            originalPricePkr = 2950,
            costPricePkr = 1050,
            description = "Sleek monogram-inspired pendant necklace paired with matching dainty stud earrings in a velvet Lavizah keepsake pouch.",
            variants = listOf("Gold", "Silver"),
            stockCount = 4,
            rating = 4.8,
            reviewCount = 52,
            isNewArrival = true,
            tags = listOf("necklace", "pendant", "party", "gift"),
            accentHex = 0xFF6A3E75
        ),
        Product(
            id = "jwl-03",
            name = "Seoul Pearl Drop Stud Earrings",
            category = ProductCategory.JEWELLERY,
            pricePkr = 1150,
            costPricePkr = 460,
            description = "Minimalist Korean-style freshwater pearl drop studs that elevate both casual shirts and festive outfits.",
            variants = listOf("Ivory Pearl", "Lavender Pearl"),
            stockCount = 22,
            rating = 4.7,
            reviewCount = 41,
            tags = listOf("korean", "earrings", "pearl", "cute"),
            accentHex = 0xFFB57EDC
        ),

        // COSMETICS
        Product(
            id = "cos-01",
            name = "Velvet Peptide Lip Gloss",
            category = ProductCategory.COSMETICS,
            pricePkr = 1450,
            originalPricePkr = 1750,
            costPricePkr = 620,
            description = "High-shine restorative lip treatment with shea butter and peptides for a cushiony, non-sticky glass finish.",
            variants = listOf("Lilac Glaze", "Plum Berry", "Toast Caramel", "Clear Dew"),
            stockCount = 19,
            rating = 4.9,
            reviewCount = 124,
            isPopular = true,
            tags = listOf("lip gloss", "makeup", "cute", "trending"),
            imageUrl = "https://images.unsplash.com/photo-1586495777744-4413f21062fa?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF7B3FA0
        ),
        Product(
            id = "cos-02",
            name = "Dewy Pocket Cream Blush",
            category = ProductCategory.COSMETICS,
            pricePkr = 1650,
            costPricePkr = 740,
            description = "Buildable, pocket-sized satin cream blush that melts seamlessly onto cheeks and lips for a natural glow.",
            variants = listOf("Lilac Flush", "Plum Berry", "Peach Sorbet"),
            stockCount = 11,
            rating = 4.8,
            reviewCount = 73,
            tags = listOf("blush", "makeup", "cheek", "pocket"),
            accentHex = 0xFFB57EDC
        ),

        // GIFTS
        Product(
            id = "gft-01",
            name = "Lavizah Lavender Royal Gift Box",
            category = ProductCategory.GIFTS,
            pricePkr = 3950,
            originalPricePkr = 4600,
            costPricePkr = 1850,
            description = "Curated luxury hamper featuring a gold clover bracelet, peptide lip gloss, lilac hair claw, scented candle, and handwritten card.",
            variants = listOf("Lavender Edition", "Royal Plum Edition"),
            stockCount = 8,
            rating = 5.0,
            reviewCount = 94,
            isFeatured = true,
            isPopular = true,
            tags = listOf("gift", "hamper", "birthday", "best friend", "box"),
            imageUrl = "https://images.unsplash.com/photo-1549465220-1a8b9238cd48?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFF7B3FA0
        ),
        Product(
            id = "gft-02",
            name = "Self-Care Princess Mini Basket",
            category = ProductCategory.GIFTS,
            pricePkr = 2950,
            costPricePkr = 1400,
            description = "Cute woven basket packed with a satin scrunchie, sheet mask, pocket blush, and mini mirror.",
            variants = listOf("Lilac Ribbon", "Cream Ivory"),
            stockCount = 2,
            rating = 4.9,
            reviewCount = 31,
            tags = listOf("gift", "basket", "self care", "cute"),
            accentHex = 0xFF6A3E75
        ),

        // HAIR ACCESSORIES
        Product(
            id = "har-01",
            name = "Korean Matte Floral Claw Clip Set",
            category = ProductCategory.HAIR_ACCESSORIES,
            pricePkr = 890,
            originalPricePkr = 1150,
            costPricePkr = 320,
            description = "Set of 3 strong-grip matte acrylic flower & bow hair claws designed for thick and fine hair alike.",
            variants = listOf("Lilac & Cream", "Plum & Ivory", "Classic Noir"),
            stockCount = 28,
            rating = 4.9,
            reviewCount = 112,
            isPopular = true,
            tags = listOf("hair clip", "claw", "korean", "cute", "accessory"),
            imageUrl = "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?auto=format&fit=crop&w=600&q=80",
            accentHex = 0xFFB57EDC
        ),
        Product(
            id = "har-02",
            name = "Silk Satin Bow Barrette",
            category = ProductCategory.HAIR_ACCESSORIES,
            pricePkr = 650,
            costPricePkr = 240,
            description = "Oversized double-layer mulberry satin bow clip that adds an instant royal finish to any hairstyle.",
            variants = listOf("Royal Lavender", "Ivory Cream", "Deep Plum"),
            stockCount = 18,
            rating = 4.8,
            reviewCount = 63,
            tags = listOf("bow", "ribbon", "cute", "hair"),
            accentHex = 0xFF7B3FA0
        )
    )

    /**
     * Attempts to fetch live products & image URLs directly from https://lavizah.com/products.json.
     * Returns null gracefully if rate-limited or offline so cached catalog remains intact.
     */
    fun fetchLiveShopifyProducts(limit: Int = 30): List<Product>? {
        return try {
            val url = URL("https://lavizah.com/products.json?limit=$limit")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "LavizahAndroidApp/1.0")
            }
            if (conn.responseCode != 200) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val arr = json.optJSONArray("products") ?: return null
            val result = mutableListOf<Product>()

            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val title = obj.optString("title").trim()
                if (title.isEmpty()) continue
                val type = obj.optString("product_type", "").lowercase()
                val bodyHtml = obj.optString("body_html", "")
                    .replace(Regex("<[^>]*>"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                val variantsArr = obj.optJSONArray("variants")
                val firstVariant = variantsArr?.optJSONObject(0)
                val priceDouble = firstVariant?.optString("price", "2500")?.toDoubleOrNull() ?: 2500.0
                val pricePkr = priceDouble.toInt().coerceAtLeast(100)
                val variantNames = mutableListOf<String>()
                if (variantsArr != null) {
                    for (v in 0 until variantsArr.length().coerceAtMost(5)) {
                        val vTitle = variantsArr.getJSONObject(v).optString("title", "Standard")
                        if (vTitle.isNotBlank()) variantNames.add(vTitle)
                    }
                }
                val imagesArr = obj.optJSONArray("images")
                val imageUrl = imagesArr?.optJSONObject(0)?.optString("src")?.takeIf { it.isNotBlank() }

                val category = when {
                    "outfit" in type || "skirt" in title.lowercase() || "shirt" in title.lowercase() ||
                        "dress" in title.lowercase() || "coord" in title.lowercase() || "co-ord" in title.lowercase() ||
                        "hoodie" in title.lowercase() || "suit" in title.lowercase() -> ProductCategory.OUTFITS
                    "jewel" in type || "ring" in title.lowercase() || "bracelet" in title.lowercase() ||
                        "earring" in title.lowercase() || "pendant" in title.lowercase() -> ProductCategory.JEWELLERY
                    "cosmetic" in type || "lip" in title.lowercase() || "blush" in title.lowercase() ||
                        "makeup" in type -> ProductCategory.COSMETICS
                    "gift" in type || "box" in title.lowercase() || "bouquet" in title.lowercase() ||
                        "hamper" in title.lowercase() -> ProductCategory.GIFTS
                    "hair" in type || "clip" in title.lowercase() || "claw" in title.lowercase() ||
                        "bow" in title.lowercase() -> ProductCategory.HAIR_ACCESSORIES
                    else -> ProductCategory.OUTFITS
                }

                result.add(
                    Product(
                        id = "shp-${obj.optLong("id")}",
                        name = title,
                        category = category,
                        pricePkr = pricePkr,
                        costPricePkr = (pricePkr * 0.52).toInt(),
                        description = bodyHtml.ifBlank { "Curated Lavizah ${category.displayName.lowercase()} piece." },
                        variants = variantNames.ifEmpty { listOf("Standard") },
                        stockCount = 12,
                        rating = 4.8,
                        reviewCount = 24 + i * 3,
                        isFeatured = i < 6,
                        isNewArrival = i < 4,
                        isPopular = category == ProductCategory.OUTFITS || i % 2 == 0,
                        tags = listOf(category.displayName.lowercase(), "lavizah"),
                        imageUrl = imageUrl
                    )
                )
            }
            result.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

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
                    byId["out-01"]?.let { CartItem(it, "Lilac - M", 1) },
                    byId["cos-01"]?.let { CartItem(it, "Lilac Glaze", 1) }
                ),
                subtotalPkr = 6100,
                discountPkr = 610,
                shippingPkr = 0,
                totalPkr = 5490,
                paymentMethod = PaymentMethod.COD,
                status = OrderStatus.SHIPPED,
                createdAtLabel = "Yesterday, 4:15 PM",
                shopifyOrderRef = "#SHP-8842",
                trackingNumber = "TCS-7748291",
                courierName = "TCS Express"
            ),
            Order(
                id = "LVZ-1041",
                customerName = "Zainab Raza",
                phone = "+92 321 9876543",
                address = "Flat 4B, Clifton Block 5",
                city = "Karachi",
                items = listOfNotNull(
                    byId["out-02"]?.let { CartItem(it, "Lavender Mist - S", 1) },
                    byId["gft-01"]?.let { CartItem(it, "Lavender Edition", 1) }
                ),
                subtotalPkr = 9150,
                discountPkr = 0,
                shippingPkr = 0,
                totalPkr = 9150,
                paymentMethod = PaymentMethod.CARD,
                status = OrderStatus.CONFIRMED,
                createdAtLabel = "Today, 11:20 AM",
                shopifyOrderRef = "#SHP-8841",
                trackingNumber = "LPD-339104",
                courierName = "Leopards Courier"
            ),
            Order(
                id = "LVZ-1039",
                customerName = "Hira Malik",
                phone = "+92 333 4567890",
                address = "22-C Gulberg III",
                city = "Lahore",
                items = listOfNotNull(
                    byId["out-04"]?.let { CartItem(it, "Royal Plum - M", 2) },
                    byId["jwl-01"]?.let { CartItem(it, "Lilac Enamel / Gold", 1) }
                ),
                subtotalPkr = 8750,
                discountPkr = 0,
                shippingPkr = 0,
                totalPkr = 8750,
                paymentMethod = PaymentMethod.WALLET,
                status = OrderStatus.DELIVERED,
                createdAtLabel = "3 days ago",
                shopifyOrderRef = "#SHP-8839",
                trackingNumber = "TRX-992014",
                courierName = "Trax"
            )
        )
    }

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
     * AI Profit & Benefit Analysis for Admin Dashboard:
     * Ranks products by total profit, margin %, and order velocity.
     */
    fun analyzeProductBenefits(
        catalog: List<Product>,
        orders: List<Order>
    ): List<ProductBenefitInsight> {
        val soldByProductId = mutableMapOf<String, Int>()
        orders.forEach { order ->
            order.items.forEach { item ->
                soldByProductId[item.product.id] = (soldByProductId[item.product.id] ?: 0) + item.quantity
            }
        }

        return catalog.map { product ->
            val actualSold = soldByProductId[product.id] ?: 0
            val estimatedBaseline = (product.reviewCount / 12).coerceAtLeast(1)
            val unitsSold = actualSold + estimatedBaseline
            val revenue = unitsSold * product.pricePkr
            val profit = unitsSold * product.profitPerUnitPkr
            val score = ((product.marginPercent * 0.4) + (unitsSold * 4.5) + (product.rating * 5)).toInt()

            val recommendation = when {
                product.stockCount <= 5 && unitsSold >= 5 ->
                    "High-profit hero item (${product.marginPercent}% margin) running low — restock immediately."
                product.marginPercent >= 55 ->
                    "Top margin earner (+${product.marginPercent}%). Feature in home banner & bundles."
                product.category == ProductCategory.OUTFITS ->
                    "Strong clothing demand; pair with matching jewellery for higher basket value."
                else ->
                    "Steady performer; consider cross-selling in AI Stylist."
            }

            ProductBenefitInsight(
                product = product,
                unitsSold = unitsSold,
                totalRevenuePkr = revenue,
                totalProfitPkr = profit,
                benefitScore = score,
                recommendation = recommendation
            )
        }.sortedByDescending { it.totalProfitPkr }
    }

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
                text = "I can connect you directly with Lavizah Human Support for order-specific or account requests. Tap below to open a support ticket.",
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
                text = "We offer a 7-day easy exchange policy on unused outfits and accessories with original tags. Custom sizing is also available on most Lavizah outfits.",
                isFromUser = false
            )
        }

        val matchedCategory = when {
            "outfit" in q || "skirt" in q || "shirt" in q || "dress" in q || "coord" in q || "cloth" in q || "blazer" in q ->
                ProductCategory.OUTFITS
            "jewel" in q || "bracelet" in q || "ring" in q || "earring" in q || "necklace" in q ->
                ProductCategory.JEWELLERY
            "cosmetic" in q || "makeup" in q || "lip" in q || "gloss" in q || "blush" in q ->
                ProductCategory.COSMETICS
            "gift" in q || "hamper" in q || "birthday" in q || "bouquet" in q || "friend" in q ->
                ProductCategory.GIFTS
            "hair" in q || "clip" in q || "claw" in q || "bow" in q ->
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
                text = "I couldn't find an exact in-stock match for that in our current catalog. Try browsing Outfits & Clothing, Jewellery, Cosmetics, Gifts, or Hair Accessories!",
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
                SalesPoint("Mon", 14400, 4),
                SalesPoint("Tue", 21900, 6),
                SalesPoint("Wed", 17200, 5),
                SalesPoint("Thu", 26600, 8),
                SalesPoint("Fri", 34800, 11),
                SalesPoint("Sat", 29400, 9),
                SalesPoint("Today", liveTotal.coerceAtLeast(16500), orders.size)
            )
            AnalyticsPeriod.WEEKLY -> listOf(
                SalesPoint("W1", 84500, 24),
                SalesPoint("W2", 98100, 31),
                SalesPoint("W3", 91400, 28),
                SalesPoint("W4", (115000 + liveTotal), 34 + orders.size)
            )
            AnalyticsPeriod.MONTHLY -> listOf(
                SalesPoint("Aug", 255000, 82),
                SalesPoint("Sep", 308000, 96),
                SalesPoint("Oct", 352000, 112),
                SalesPoint("Nov", 399000, 129),
                SalesPoint("Dec", 422000 + liveTotal, 136 + orders.size)
            )
        }
    }
}
