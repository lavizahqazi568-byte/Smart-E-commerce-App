package com.lavizah.shop.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lavizah.shop.data.LavizahRepository
import com.lavizah.shop.data.LavizahStorage
import com.lavizah.shop.data.OpenAiService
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
import com.lavizah.shop.model.ShopifySyncInfo
import com.lavizah.shop.model.SortOption
import com.lavizah.shop.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class LavizahUiState(
    val products: List<Product> = emptyList(),
    val selectedCategory: ProductCategory? = null,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.POPULAR,
    val inStockOnly: Boolean = false,
    val wishlistIds: Set<String> = setOf("out-01", "jwl-01"),
    val cartItems: List<CartItem> = emptyList(),
    val promoCode: String = "",
    val appliedDiscountRate: Double = 0.0,
    val orders: List<Order> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val selectedAnalyticsPeriod: AnalyticsPeriod = AnalyticsPeriod.DAILY,
    val salesPoints: List<SalesPoint> = emptyList(),
    val benefitInsights: List<ProductBenefitInsight> = emptyList(),
    val shopifySyncInfo: ShopifySyncInfo = ShopifySyncInfo(),
    val isAiThinking: Boolean = false,
    val aiExecutiveSummary: String? = null,
    val isGeneratingExecutiveSummary: Boolean = false,
    val hasOpenAiKey: Boolean = false,
    val snackbarMessage: String? = null

) {
    val filteredProducts: List<Product>
        get() {
            val base = products.filter { p ->
                val matchesCat = selectedCategory == null || p.category == selectedCategory
                val q = searchQuery.trim().lowercase()
                val matchesQuery = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.description.lowercase().contains(q) ||
                    p.category.displayName.lowercase().contains(q) ||
                    p.tags.any { it.lowercase().contains(q) }
                val matchesStock = !inStockOnly || p.stockCount > 0
                matchesCat && matchesQuery && matchesStock
            }
            return when (sortOption) {
                SortOption.POPULAR -> base.sortedByDescending { (if (it.isPopular) 100 else 0) + it.reviewCount }
                SortOption.NEWEST -> base.sortedByDescending { if (it.isNewArrival) 1 else 0 }
                SortOption.PRICE_LOW_HIGH -> base.sortedBy { it.pricePkr }
                SortOption.PRICE_HIGH_LOW -> base.sortedByDescending { it.pricePkr }
            }
        }

    val wishlistProducts: List<Product>
        get() = products.filter { it.id in wishlistIds }

    val cartCount: Int
        get() = cartItems.sumOf { it.quantity }

    val cartSubtotalPkr: Int
        get() = cartItems.sumOf { it.lineTotalPkr }

    val cartDiscountPkr: Int
        get() = (cartSubtotalPkr * appliedDiscountRate).toInt()

    val cartShippingPkr: Int
        get() = if (cartSubtotalPkr == 0 || (cartSubtotalPkr - cartDiscountPkr) >= 3000) 0 else 200

    val cartTotalPkr: Int
        get() = (cartSubtotalPkr - cartDiscountPkr + cartShippingPkr).coerceAtLeast(0)

    val totalRevenuePkr: Int
        get() = orders.sumOf { it.totalPkr }

    val lowStockProducts: List<Product>
        get() = products.filter { it.stockCount <= 5 }
}

class LavizahViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LavizahUiState())
    val uiState: StateFlow<LavizahUiState> = _uiState.asStateFlow()
    private var appContext: Context? = null

    init {
        val catalog = LavizahRepository.getInitialCatalog()
        val orders = LavizahRepository.getInitialOrders(catalog)
        val initialChat = listOf(
            ChatMessage(
                id = "welcome-1",
                text = "Salam & Welcome to Lavizah — Where Cute Meets Royal! Ask me for outfits, skirts, co-ords, gifts under a budget, or delivery & return info.",
                isFromUser = false,
                recommendedProducts = catalog.filter { it.isFeatured }.take(2)
            )
        )
        _uiState.value = LavizahUiState(
            products = catalog,
            orders = orders,
            chatMessages = initialChat,
            salesPoints = LavizahRepository.getSalesAnalytics(AnalyticsPeriod.DAILY, orders),
            benefitInsights = LavizahRepository.analyzeProductBenefits(catalog, orders),
            shopifySyncInfo = ShopifySyncInfo(syncedProductsCount = catalog.size)
        )
    }

    fun initStorage(context: Context) {
        if (appContext != null) return
        val appCtx = context.applicationContext
        appContext = appCtx
        val defaultById = LavizahRepository.getInitialCatalog().associateBy { it.id }
        val savedProducts = LavizahStorage.loadProducts(appCtx)?.map { p ->
            val cleanedUrl = p.imageUrl?.takeUnless { it.contains("images.unsplash.com", ignoreCase = true) }
            if (cleanedUrl.isNullOrBlank()) p.copy(imageUrl = defaultById[p.id]?.imageUrl)
            else p.copy(imageUrl = cleanedUrl)
        }
        val catalog = savedProducts ?: _uiState.value.products
        if (savedProducts != null) {
            LavizahStorage.saveProducts(appCtx, catalog)
        }
        val savedOrders = LavizahStorage.loadOrders(appCtx, catalog) ?: _uiState.value.orders
        val savedWishlist = LavizahStorage.loadWishlist(appCtx) ?: _uiState.value.wishlistIds
        val runtimeKey = LavizahStorage.loadOpenAiKey(appCtx)
        val hasKey = OpenAiService.resolveApiKey(runtimeKey) != null

        _uiState.update { state ->
            state.copy(
                products = catalog,
                orders = savedOrders,
                wishlistIds = savedWishlist,
                salesPoints = LavizahRepository.getSalesAnalytics(state.selectedAnalyticsPeriod, savedOrders),
                benefitInsights = LavizahRepository.analyzeProductBenefits(catalog, savedOrders),
                shopifySyncInfo = state.shopifySyncInfo.copy(syncedProductsCount = catalog.size),
                hasOpenAiKey = hasKey
            )
        }
    }

    private fun persistState() {
        val ctx = appContext ?: return
        val s = _uiState.value
        LavizahStorage.saveProducts(ctx, s.products)
        LavizahStorage.saveOrders(ctx, s.orders)
        LavizahStorage.saveWishlist(ctx, s.wishlistIds)
    }

    fun selectCategory(category: ProductCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateSortOption(option: SortOption) {
        _uiState.update { it.copy(sortOption = option) }
    }

    fun toggleInStockOnly() {
        _uiState.update { it.copy(inStockOnly = !it.inStockOnly) }
    }

    fun toggleWishlist(productId: String) {
        _uiState.update { state ->
            val updated = if (productId in state.wishlistIds) {
                state.wishlistIds - productId
            } else {
                state.wishlistIds + productId
            }
            val msg = if (productId in updated) "Saved to Wishlist" else "Removed from Wishlist"
            state.copy(wishlistIds = updated, snackbarMessage = msg)
        }
        persistState()
    }

    fun addToCart(product: Product, variant: String, quantity: Int = 1) {
        if (product.stockCount <= 0) {
            _uiState.update { it.copy(snackbarMessage = "Sorry, this item is currently out of stock.") }
            return
        }
        _uiState.update { state ->
            val existingIndex = state.cartItems.indexOfFirst {
                it.product.id == product.id && it.selectedVariant == variant
            }
            val updatedCart = if (existingIndex >= 0) {
                state.cartItems.mapIndexed { idx, item ->
                    if (idx == existingIndex) {
                        item.copy(quantity = (item.quantity + quantity).coerceAtMost(product.stockCount))
                    } else item
                }
            } else {
                state.cartItems + CartItem(product, variant, quantity.coerceAtMost(product.stockCount))
            }
            state.copy(
                cartItems = updatedCart,
                snackbarMessage = "Added ${product.name} to bag"
            )
        }
    }

    fun updateCartQuantity(productId: String, variant: String, delta: Int) {
        _uiState.update { state ->
            val updated = state.cartItems.mapNotNull { item ->
                if (item.product.id == productId && item.selectedVariant == variant) {
                    val newQty = item.quantity + delta
                    if (newQty <= 0) null else item.copy(quantity = newQty.coerceAtMost(item.product.stockCount))
                } else item
            }
            state.copy(cartItems = updated)
        }
    }

    fun removeFromCart(productId: String, variant: String) {
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.filterNot {
                    it.product.id == productId && it.selectedVariant == variant
                }
            )
        }
    }

    fun applyPromoCode(code: String) {
        val clean = code.trim().uppercase()
        when (clean) {
            "ROYAL10" -> _uiState.update {
                it.copy(
                    promoCode = clean,
                    appliedDiscountRate = 0.10,
                    snackbarMessage = "ROYAL10 applied: 10% off!"
                )
            }
            "LAVIZAH15" -> _uiState.update {
                it.copy(
                    promoCode = clean,
                    appliedDiscountRate = 0.15,
                    snackbarMessage = "LAVIZAH15 applied: 15% off!"
                )
            }
            "" -> _uiState.update {
                it.copy(promoCode = "", appliedDiscountRate = 0.0)
            }
            else -> _uiState.update {
                it.copy(snackbarMessage = "Invalid promo code. Try ROYAL10 or LAVIZAH15.")
            }
        }
    }

    fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        city: String,
        paymentMethod: PaymentMethod
    ): Order? {
        val state = _uiState.value
        if (state.cartItems.isEmpty()) return null

        val orderNumber = 1043 + state.orders.size
        val newOrder = Order(
            id = "LVZ-$orderNumber",
            customerName = customerName.trim(),
            phone = phone.trim(),
            address = address.trim(),
            city = city.trim(),
            items = state.cartItems,
            subtotalPkr = state.cartSubtotalPkr,
            discountPkr = state.cartDiscountPkr,
            shippingPkr = state.cartShippingPkr,
            totalPkr = state.cartTotalPkr,
            paymentMethod = paymentMethod,
            status = OrderStatus.PLACED,
            createdAtLabel = "Just now",
            shopifyOrderRef = "#SHP-${8843 + state.orders.size}"
        )

        val updatedProducts = state.products.map { p ->
            val orderedQty = state.cartItems.filter { it.product.id == p.id }.sumOf { it.quantity }
            if (orderedQty > 0) p.copy(stockCount = (p.stockCount - orderedQty).coerceAtLeast(0))
            else p
        }

        val updatedOrders = listOf(newOrder) + state.orders
        _uiState.update {
            it.copy(
                products = updatedProducts,
                orders = updatedOrders,
                cartItems = emptyList(),
                promoCode = "",
                appliedDiscountRate = 0.0,
                salesPoints = LavizahRepository.getSalesAnalytics(it.selectedAnalyticsPeriod, updatedOrders),
                benefitInsights = LavizahRepository.analyzeProductBenefits(updatedProducts, updatedOrders),
                snackbarMessage = "Order ${newOrder.id} placed successfully!"
            )
        }
        persistState()
        return newOrder
    }

    fun sendChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = trimmed,
            isFromUser = true
        )
        val catalogSnapshot = _uiState.value.products
        val runtimeKey = appContext?.let { LavizahStorage.loadOpenAiKey(it) }
        val apiKey = OpenAiService.resolveApiKey(runtimeKey)

        if (apiKey == null) {
            val reply = LavizahRepository.generateAssistantReply(trimmed, catalogSnapshot)
            _uiState.update { it.copy(chatMessages = it.chatMessages + userMsg + reply) }
            return
        }

        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                isAiThinking = true
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            val openAiResult = OpenAiService.askShoppingAssistant(apiKey, trimmed, catalogSnapshot)
            val reply = if (openAiResult != null) {
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    text = openAiResult.first,
                    isFromUser = false,
                    recommendedProducts = openAiResult.second
                )
            } else {
                LavizahRepository.generateAssistantReply(trimmed, catalogSnapshot)
            }
            _uiState.update {
                it.copy(
                    chatMessages = it.chatMessages + reply,
                    isAiThinking = false
                )
            }
        }
    }

    fun generateAiExecutiveSummary() {
        val stateSnapshot = _uiState.value
        val runtimeKey = appContext?.let { LavizahStorage.loadOpenAiKey(it) }
        val apiKey = OpenAiService.resolveApiKey(runtimeKey)
        if (apiKey == null) {
            _uiState.update { it.copy(snackbarMessage = "OpenAI API key not configured") }
            return
        }
        _uiState.update { it.copy(isGeneratingExecutiveSummary = true) }
        viewModelScope.launch(Dispatchers.IO) {
            val summary = OpenAiService.askAdminProfitAnalysis(
                apiKey = apiKey,
                insights = stateSnapshot.benefitInsights,
                orders = stateSnapshot.orders
            )
            _uiState.update {
                it.copy(
                    aiExecutiveSummary = summary ?: "Unable to reach OpenAI right now. Check internet connection.",
                    isGeneratingExecutiveSummary = false
                )
            }
        }
    }

    fun updateOpenAiApiKey(key: String) {
        val ctx = appContext ?: return
        LavizahStorage.saveOpenAiKey(ctx, key)
        val hasKey = OpenAiService.resolveApiKey(LavizahStorage.loadOpenAiKey(ctx)) != null
        _uiState.update {
            it.copy(
                hasOpenAiKey = hasKey,
                snackbarMessage = if (key.isBlank()) "Cleared custom OpenAI key" else "OpenAI key saved securely"
            )
        }
    }

    fun escalateToHumanSupport() {
        val supportMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = "Support Ticket #LVZ-SUP-209 created. A Lavizah care specialist will reach out via WhatsApp/Email within 30 minutes.",
            isFromUser = false
        )
        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + supportMsg,
                snackbarMessage = "Human support request submitted"
            )
        }
    }

    fun signInCustomer(name: String, email: String, phone: String, address: String, city: String) {
        _uiState.update {
            it.copy(
                userProfile = it.userProfile.copy(
                    name = name.ifBlank { it.userProfile.name },
                    email = email.ifBlank { it.userProfile.email },
                    phone = phone.ifBlank { it.userProfile.phone },
                    address = address.ifBlank { it.userProfile.address },
                    city = city.ifBlank { it.userProfile.city },
                    isSignedIn = true
                ),
                snackbarMessage = "Welcome to Lavizah, ${name.ifBlank { it.userProfile.name }}!"
            )
        }
    }

    fun signOutCustomer() {
        _uiState.update {
            it.copy(
                userProfile = it.userProfile.copy(isSignedIn = false, isAdmin = false),
                snackbarMessage = "Signed out"
            )
        }
    }

    fun loginAdmin(pin: String): Boolean {
        return if (pin == "1234" || pin.equals("lavizah", ignoreCase = true)) {
            _uiState.update {
                it.copy(
                    userProfile = it.userProfile.copy(isAdmin = true, isSignedIn = true),
                    snackbarMessage = "Admin access granted"
                )
            }
            true
        } else {
            _uiState.update { it.copy(snackbarMessage = "Invalid Admin PIN (Demo PIN: 1234)") }
            false
        }
    }

    fun logoutAdmin() {
        _uiState.update {
            it.copy(
                userProfile = it.userProfile.copy(isAdmin = false),
                snackbarMessage = "Exited Admin Dashboard"
            )
        }
    }

    fun selectAnalyticsPeriod(period: AnalyticsPeriod) {
        _uiState.update { state ->
            state.copy(
                selectedAnalyticsPeriod = period,
                salesPoints = LavizahRepository.getSalesAnalytics(period, state.orders)
            )
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        _uiState.update { state ->
            val updatedOrders = state.orders.map {
                if (it.id == orderId) it.copy(status = newStatus) else it
            }
            state.copy(
                orders = updatedOrders,
                snackbarMessage = "Order $orderId marked ${newStatus.label}"
            )
        }
        persistState()
    }

    fun assignOrderTracking(
        orderId: String,
        trackingNumber: String,
        courierName: String,
        newStatus: OrderStatus
    ) {
        _uiState.update { state ->
            val updatedOrders = state.orders.map {
                if (it.id == orderId) {
                    it.copy(
                        trackingNumber = trackingNumber.trim(),
                        courierName = courierName.trim().ifBlank { it.courierName },
                        status = newStatus
                    )
                } else it
            }
            state.copy(
                orders = updatedOrders,
                snackbarMessage = "Updated $orderId tracking & status"
            )
        }
        persistState()
    }

    fun restockProduct(productId: String, addUnits: Int = 10) {
        _uiState.update { state ->
            val updated = state.products.map {
                if (it.id == productId) it.copy(stockCount = it.stockCount + addUnits) else it
            }
            state.copy(
                products = updated,
                benefitInsights = LavizahRepository.analyzeProductBenefits(updated, state.orders),
                snackbarMessage = "Restocked +$addUnits units"
            )
        }
        persistState()
    }

    fun addNewProduct(
        name: String,
        category: ProductCategory,
        pricePkr: Int,
        costPricePkr: Int,
        stockCount: Int,
        imageUrl: String?,
        description: String
    ) {
        val newProduct = Product(
            id = "cus-${UUID.randomUUID().toString().take(5)}",
            name = name.trim(),
            category = category,
            pricePkr = pricePkr,
            costPricePkr = costPricePkr.coerceIn(0, pricePkr),
            description = description.ifBlank { "Curated Lavizah ${category.displayName.lowercase()} piece." },
            variants = if (category == ProductCategory.OUTFITS) listOf("S", "M", "L") else listOf("Standard"),
            stockCount = stockCount,
            rating = 5.0,
            reviewCount = 1,
            isNewArrival = true,
            tags = listOf(category.displayName.lowercase(), "new"),
            imageUrl = imageUrl?.trim()?.takeIf { it.isNotBlank() }
        )
        _uiState.update { state ->
            val updated = listOf(newProduct) + state.products
            state.copy(
                products = updated,
                benefitInsights = LavizahRepository.analyzeProductBenefits(updated, state.orders),
                shopifySyncInfo = state.shopifySyncInfo.copy(
                    syncedProductsCount = updated.size,
                    lastSyncedLabel = "Synced just now"
                ),
                snackbarMessage = "Published ${newProduct.name}"
            )
        }
        persistState()
    }

    fun updateProduct(
        productId: String,
        name: String,
        category: ProductCategory,
        pricePkr: Int,
        costPricePkr: Int,
        stockCount: Int,
        imageUrl: String?,
        description: String
    ) {
        _uiState.update { state ->
            val updated = state.products.map { p ->
                if (p.id == productId) {
                    p.copy(
                        name = name.trim(),
                        category = category,
                        pricePkr = pricePkr,
                        costPricePkr = costPricePkr.coerceIn(0, pricePkr),
                        stockCount = stockCount,
                        imageUrl = imageUrl?.trim()?.takeIf { it.isNotBlank() },
                        description = description.ifBlank { p.description }
                    )
                } else p
            }
            state.copy(
                products = updated,
                benefitInsights = LavizahRepository.analyzeProductBenefits(updated, state.orders),
                snackbarMessage = "Updated ${name.trim()}"
            )
        }
        persistState()
    }

    fun deleteProduct(productId: String) {
        _uiState.update { state ->
            val updated = state.products.filterNot { it.id == productId }
            state.copy(
                products = updated,
                wishlistIds = state.wishlistIds - productId,
                cartItems = state.cartItems.filterNot { it.product.id == productId },
                benefitInsights = LavizahRepository.analyzeProductBenefits(updated, state.orders),
                shopifySyncInfo = state.shopifySyncInfo.copy(syncedProductsCount = updated.size),
                snackbarMessage = "Product deleted"
            )
        }
        persistState()
    }

    fun syncShopifyNow() {
        viewModelScope.launch(Dispatchers.IO) {
            val live = LavizahRepository.fetchLiveShopifyProducts()
            _uiState.update { state ->
                if (live != null) {
                    val merged = (live + state.products).distinctBy { it.name.lowercase() }
                    state.copy(
                        products = merged,
                        benefitInsights = LavizahRepository.analyzeProductBenefits(merged, state.orders),
                        shopifySyncInfo = state.shopifySyncInfo.copy(
                            isConnected = true,
                            lastSyncedLabel = "Live synced (${live.size} from lavizah.com)",
                            syncedProductsCount = merged.size
                        ),
                        snackbarMessage = "Fetched ${live.size} live products from lavizah.com"
                    )
                } else {
                    state.copy(
                        shopifySyncInfo = state.shopifySyncInfo.copy(
                            isConnected = true,
                            lastSyncedLabel = "Synced just now (cached)",
                            syncedProductsCount = state.products.size
                        ),
                        snackbarMessage = "Store synchronized (cached catalog)"
                    )
                }
            }
            persistState()
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
