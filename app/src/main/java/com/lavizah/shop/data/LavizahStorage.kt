package com.lavizah.shop.data

import android.content.Context
import android.net.Uri
import com.lavizah.shop.model.CartItem
import com.lavizah.shop.model.Order
import com.lavizah.shop.model.OrderStatus
import com.lavizah.shop.model.PaymentMethod
import com.lavizah.shop.model.Product
import com.lavizah.shop.model.ProductCategory
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Local persistent storage using SharedPreferences + internal filesDir for product images.
 * Ensures admin-added products, images, and order tracking survive app restarts and refreshes.
 */
object LavizahStorage {

    private const val PREFS_NAME = "lavizah_store_prefs"
    private const val KEY_PRODUCTS = "products_json"
    private const val KEY_ORDERS = "orders_json"
    private const val KEY_WISHLIST = "wishlist_json"
    private const val KEY_OPENAI_KEY = "openai_api_key"

    fun saveProducts(context: Context, products: List<Product>) {
        val arr = JSONArray()
        products.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("category", p.category.name)
                put("pricePkr", p.pricePkr)
                if (p.originalPricePkr != null) put("originalPricePkr", p.originalPricePkr)
                put("costPricePkr", p.costPricePkr)
                put("description", p.description)
                put("variants", JSONArray(p.variants))
                put("stockCount", p.stockCount)
                put("rating", p.rating)
                put("reviewCount", p.reviewCount)
                put("isFeatured", p.isFeatured)
                put("isNewArrival", p.isNewArrival)
                put("isPopular", p.isPopular)
                put("tags", JSONArray(p.tags))
                if (p.imageUrl != null) put("imageUrl", p.imageUrl)
                put("accentHex", p.accentHex)
            })
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PRODUCTS, arr.toString())
            .apply()
    }

    fun loadProducts(context: Context): List<Product>? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PRODUCTS, null) ?: return null
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<Product>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val variantsArr = o.optJSONArray("variants")
                val variants = mutableListOf<String>()
                if (variantsArr != null) {
                    for (v in 0 until variantsArr.length()) variants.add(variantsArr.getString(v))
                }
                val tagsArr = o.optJSONArray("tags")
                val tags = mutableListOf<String>()
                if (tagsArr != null) {
                    for (t in 0 until tagsArr.length()) tags.add(tagsArr.getString(t))
                }
                list.add(
                    Product(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        category = ProductCategory.valueOf(o.getString("category")),
                        pricePkr = o.getInt("pricePkr"),
                        originalPricePkr = if (o.has("originalPricePkr")) o.getInt("originalPricePkr") else null,
                        costPricePkr = o.optInt("costPricePkr", (o.getInt("pricePkr") * 0.55).toInt()),
                        description = o.getString("description"),
                        variants = variants.ifEmpty { listOf("Standard") },
                        stockCount = o.getInt("stockCount"),
                        rating = o.optDouble("rating", 4.8),
                        reviewCount = o.optInt("reviewCount", 1),
                        isFeatured = o.optBoolean("isFeatured", false),
                        isNewArrival = o.optBoolean("isNewArrival", false),
                        isPopular = o.optBoolean("isPopular", false),
                        tags = tags,
                        imageUrl = if (o.has("imageUrl")) o.getString("imageUrl") else null,
                        accentHex = o.optLong("accentHex", 0xFF7B3FA0)
                    )
                )
            }
            list.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    fun saveOrders(context: Context, orders: List<Order>) {
        val arr = JSONArray()
        orders.forEach { order ->
            val itemsArr = JSONArray()
            order.items.forEach { item ->
                itemsArr.put(JSONObject().apply {
                    put("productId", item.product.id)
                    put("productName", item.product.name)
                    put("productCategory", item.product.category.name)
                    put("productPrice", item.product.pricePkr)
                    put("selectedVariant", item.selectedVariant)
                    put("quantity", item.quantity)
                })
            }
            arr.put(JSONObject().apply {
                put("id", order.id)
                put("customerName", order.customerName)
                put("phone", order.phone)
                put("address", order.address)
                put("city", order.city)
                put("items", itemsArr)
                put("subtotalPkr", order.subtotalPkr)
                put("discountPkr", order.discountPkr)
                put("shippingPkr", order.shippingPkr)
                put("totalPkr", order.totalPkr)
                put("paymentMethod", order.paymentMethod.name)
                put("status", order.status.name)
                put("createdAtLabel", order.createdAtLabel)
                put("shopifyOrderRef", order.shopifyOrderRef)
                put("trackingNumber", order.trackingNumber)
                put("courierName", order.courierName)
            })
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ORDERS, arr.toString())
            .apply()
    }

    fun loadOrders(context: Context, catalog: List<Product>): List<Order>? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ORDERS, null) ?: return null
        val byId = catalog.associateBy { it.id }
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<Order>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val itemsArr = o.getJSONArray("items")
                val cartItems = mutableListOf<CartItem>()
                for (j in 0 until itemsArr.length()) {
                    val it = itemsArr.getJSONObject(j)
                    val pid = it.getString("productId")
                    val product = byId[pid] ?: Product(
                        id = pid,
                        name = it.getString("productName"),
                        category = ProductCategory.valueOf(it.getString("productCategory")),
                        pricePkr = it.getInt("productPrice"),
                        description = "",
                        variants = listOf(it.getString("selectedVariant")),
                        stockCount = 10,
                        rating = 4.8,
                        reviewCount = 1
                    )
                    cartItems.add(
                        CartItem(
                            product = product,
                            selectedVariant = it.getString("selectedVariant"),
                            quantity = it.getInt("quantity")
                        )
                    )
                }
                list.add(
                    Order(
                        id = o.getString("id"),
                        customerName = o.getString("customerName"),
                        phone = o.getString("phone"),
                        address = o.getString("address"),
                        city = o.getString("city"),
                        items = cartItems,
                        subtotalPkr = o.getInt("subtotalPkr"),
                        discountPkr = o.getInt("discountPkr"),
                        shippingPkr = o.getInt("shippingPkr"),
                        totalPkr = o.getInt("totalPkr"),
                        paymentMethod = PaymentMethod.valueOf(o.getString("paymentMethod")),
                        status = OrderStatus.valueOf(o.getString("status")),
                        createdAtLabel = o.getString("createdAtLabel"),
                        shopifyOrderRef = o.getString("shopifyOrderRef"),
                        trackingNumber = o.optString("trackingNumber", ""),
                        courierName = o.optString("courierName", "TCS Express")
                    )
                )
            }
            list.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    fun saveWishlist(context: Context, wishlistIds: Set<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_WISHLIST, wishlistIds)
            .apply()
    }

    fun loadWishlist(context: Context): Set<String>? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_WISHLIST, null)
    }

    fun saveOpenAiKey(context: Context, key: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_OPENAI_KEY, key.trim())
            .apply()
    }

    fun loadOpenAiKey(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_OPENAI_KEY, null)
            ?.takeIf { it.isNotBlank() }
    }

    /**
     * Copies a picked gallery image URI into app internal storage so it persists permanently across restarts.
     */
    fun copyImageToInternalStorage(context: Context, sourceUri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "product_images").apply { mkdirs() }
            val destFile = File(dir, "prod_${UUID.randomUUID().toString().take(8)}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(destFile).toString()
        } catch (_: Exception) {
            null
        }
    }
}
