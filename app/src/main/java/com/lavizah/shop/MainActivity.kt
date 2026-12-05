package com.lavizah.shop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lavizah.shop.model.Product
import com.lavizah.shop.ui.screens.AdminDashboardScreen
import com.lavizah.shop.ui.screens.AiAssistantScreen
import com.lavizah.shop.ui.screens.CartAndCheckoutScreen
import com.lavizah.shop.ui.screens.CatalogScreen
import com.lavizah.shop.ui.screens.HomeScreen
import com.lavizah.shop.ui.screens.OrdersScreen
import com.lavizah.shop.ui.screens.ProductDetailScreen
import com.lavizah.shop.ui.screens.ProfileScreen
import com.lavizah.shop.ui.screens.WishlistScreen
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahTheme
import com.lavizah.shop.ui.theme.LavizahWhite
import com.lavizah.shop.viewmodel.LavizahViewModel

enum class MainTab(val label: String) {
    HOME("Home"),
    SHOP("Shop"),
    ASSISTANT("AI Stylist"),
    BAG("Bag"),
    PROFILE("Profile")
}

sealed interface AppOverlay {
    data class ProductDetail(val product: Product) : AppOverlay
    data object Wishlist : AppOverlay
    data object Orders : AppOverlay
    data object Admin : AppOverlay
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LavizahTheme {
                LavizahApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LavizahApp(viewModel: LavizahViewModel = viewModel()) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.initStorage(context)
    }
    val uiState by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var overlay by remember { mutableStateOf<AppOverlay?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = LavizahWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (overlay == null) {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = LavizahWhite
                    ),
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "LAVIZAH",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 3.sp
                                ),
                                color = LavizahBlack
                            )
                            Text(
                                text = "WHERE CUTE MEETS ROYAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = LavizahRose
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (overlay == null) {
                NavigationBar(containerColor = LavizahWhite) {
                    NavigationBarItem(
                        selected = currentTab == MainTab.HOME,
                        onClick = { currentTab = MainTab.HOME },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        colors = navColors()
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.SHOP,
                        onClick = { currentTab = MainTab.SHOP },
                        icon = { Icon(Icons.Default.GridView, contentDescription = "Shop") },
                        label = { Text("Shop") },
                        colors = navColors()
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.ASSISTANT,
                        onClick = { currentTab = MainTab.ASSISTANT },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Stylist") },
                        label = { Text("AI Stylist") },
                        colors = navColors()
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.BAG,
                        onClick = { currentTab = MainTab.BAG },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.cartCount > 0) {
                                        Badge(containerColor = LavizahRose) {
                                            Text("${uiState.cartCount}", color = LavizahWhite)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = "Bag")
                            }
                        },
                        label = { Text("Bag") },
                        colors = navColors()
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.PROFILE,
                        onClick = { currentTab = MainTab.PROFILE },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        colors = navColors()
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val activeOverlay = overlay) {
                is AppOverlay.ProductDetail -> {
                    val freshProduct = uiState.products.find { it.id == activeOverlay.product.id }
                        ?: activeOverlay.product
                    ProductDetailScreen(
                        product = freshProduct,
                        catalog = uiState.products,
                        wishlistIds = uiState.wishlistIds,
                        onBack = { overlay = null },
                        onToggleWishlist = viewModel::toggleWishlist,
                        onAddToCart = { prod, variant -> viewModel.addToCart(prod, variant) },
                        onSelectRelated = { rel -> overlay = AppOverlay.ProductDetail(rel) }
                    )
                }
                AppOverlay.Wishlist -> {
                    WishlistScreen(
                        uiState = uiState,
                        onProductClick = { prod -> overlay = AppOverlay.ProductDetail(prod) },
                        onToggleWishlist = viewModel::toggleWishlist,
                        onBrowseCatalog = {
                            overlay = null
                            currentTab = MainTab.SHOP
                        }
                    )
                }
                AppOverlay.Orders -> {
                    OrdersScreen(
                        orders = uiState.orders,
                        onBack = { overlay = null }
                    )
                }
                AppOverlay.Admin -> {
                    AdminDashboardScreen(
                        uiState = uiState,
                        onBack = { overlay = null },
                        onLogoutAdmin = viewModel::logoutAdmin,
                        onSelectPeriod = viewModel::selectAnalyticsPeriod,
                        onAssignTracking = viewModel::assignOrderTracking,
                        onRestockProduct = { id -> viewModel.restockProduct(id) },
                        onAddNewProduct = viewModel::addNewProduct,
                        onUpdateProduct = viewModel::updateProduct,
                        onDeleteProduct = viewModel::deleteProduct,
                        onSyncShopify = viewModel::syncShopifyNow,
                        onGenerateAiSummary = viewModel::generateAiExecutiveSummary,
                        onSaveOpenAiKey = viewModel::updateOpenAiApiKey
                    )
                }
                null -> {
                    when (currentTab) {
                        MainTab.HOME -> HomeScreen(
                            uiState = uiState,
                            onCategoryClick = { cat ->
                                viewModel.selectCategory(cat)
                                currentTab = MainTab.SHOP
                            },
                            onExploreCatalog = {
                                viewModel.selectCategory(null)
                                currentTab = MainTab.SHOP
                            },
                            onOpenAssistant = { currentTab = MainTab.ASSISTANT },
                            onProductClick = { prod -> overlay = AppOverlay.ProductDetail(prod) },
                            onToggleWishlist = viewModel::toggleWishlist
                        )
                        MainTab.SHOP -> CatalogScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectSort = viewModel::updateSortOption,
                            onToggleInStock = viewModel::toggleInStockOnly,
                            onProductClick = { prod -> overlay = AppOverlay.ProductDetail(prod) },
                            onToggleWishlist = viewModel::toggleWishlist
                        )
                        MainTab.ASSISTANT -> AiAssistantScreen(
                            messages = uiState.chatMessages,
                            isAiThinking = uiState.isAiThinking,
                            onSendMessage = viewModel::sendChatMessage,
                            onEscalateHuman = viewModel::escalateToHumanSupport,
                            onProductClick = { prod -> overlay = AppOverlay.ProductDetail(prod) }
                        )
                        MainTab.BAG -> CartAndCheckoutScreen(
                            uiState = uiState,
                            onUpdateQuantity = viewModel::updateCartQuantity,
                            onRemoveItem = viewModel::removeFromCart,
                            onApplyPromo = viewModel::applyPromoCode,
                            onPlaceOrder = viewModel::placeOrder,
                            onExploreCatalog = { currentTab = MainTab.SHOP },
                            onViewOrders = { overlay = AppOverlay.Orders }
                        )
                        MainTab.PROFILE -> ProfileScreen(
                            uiState = uiState,
                            onSignIn = viewModel::signInCustomer,
                            onSignOut = viewModel::signOutCustomer,
                            onOpenWishlist = { overlay = AppOverlay.Wishlist },
                            onOpenOrders = { overlay = AppOverlay.Orders },
                            onOpenAssistant = { currentTab = MainTab.ASSISTANT },
                            onAdminLogin = viewModel::loginAdmin,
                            onOpenAdminDashboard = { overlay = AppOverlay.Admin }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = LavizahRose,
    selectedTextColor = LavizahRose,
    indicatorColor = LavizahRoseSoft,
    unselectedIconColor = LavizahMutedText,
    unselectedTextColor = LavizahMutedText
)
