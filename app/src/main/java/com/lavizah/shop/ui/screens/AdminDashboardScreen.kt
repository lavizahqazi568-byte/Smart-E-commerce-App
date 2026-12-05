package com.lavizah.shop.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.lavizah.shop.data.LavizahStorage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lavizah.shop.model.AnalyticsPeriod
import com.lavizah.shop.model.Order
import com.lavizah.shop.model.OrderStatus
import com.lavizah.shop.model.Product
import com.lavizah.shop.model.ProductCategory
import com.lavizah.shop.model.SalesPoint
import com.lavizah.shop.ui.components.ProductArtwork
import com.lavizah.shop.ui.components.formatPkr
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahLowStock
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahSuccess
import com.lavizah.shop.ui.theme.LavizahWhite
import com.lavizah.shop.viewmodel.LavizahUiState

@Composable
fun AdminDashboardScreen(
    uiState: LavizahUiState,
    onBack: () -> Unit,
    onLogoutAdmin: () -> Unit,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    onAssignTracking: (String, String, String, OrderStatus) -> Unit,
    onRestockProduct: (String) -> Unit,
    onAddNewProduct: (String, ProductCategory, Int, Int, Int, String?, String) -> Unit,
    onUpdateProduct: (String, String, ProductCategory, Int, Int, Int, String?, String) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSyncShopify: () -> Unit,
    onGenerateAiSummary: () -> Unit,
    onSaveOpenAiKey: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showProductDialog by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var trackingOrder by remember { mutableStateOf<Order?>(null) }
    var orderStatusFilter by remember { mutableStateOf<OrderStatus?>(null) }
    var productSearch by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite)
    ) {
        // Admin Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = LavizahBlack)
                }
                Column {
                    Text("Lavizah Admin", style = MaterialTheme.typography.headlineSmall, color = LavizahBlack)
                    Text("CRUD, Orders & AI Profit Insights", style = MaterialTheme.typography.bodyMedium, color = LavizahPlum)
                }
            }
            TextButton(onClick = {
                onLogoutAdmin()
                onBack()
            }) {
                Text("Exit Admin", color = LavizahRose)
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = LavizahWhite,
            contentColor = LavizahRose
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("AI & Stats") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Products") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Orders") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Shopify Sync Card
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = LavizahSage),
                            border = BorderStroke(1.dp, LavizahBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Shopify Store: ${uiState.shopifySyncInfo.storeDomain}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LavizahBlack
                                    )
                                    Text(
                                        text = "${uiState.shopifySyncInfo.syncedProductsCount} products • ${uiState.shopifySyncInfo.lastSyncedLabel}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LavizahMutedText
                                    )
                                }
                                OutlinedButton(onClick = onSyncShopify) {
                                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sync")
                                }
                            }
                        }
                    }

                    // KPI Grid
                    item {
                        val avgOrder = if (uiState.orders.isNotEmpty()) uiState.totalRevenuePkr / uiState.orders.size else 0
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiCard("Total Revenue", formatPkr(uiState.totalRevenuePkr), Modifier.weight(1f), highlight = true)
                            KpiCard("Orders", "${uiState.orders.size}", Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiCard("Avg Order Value", formatPkr(avgOrder), Modifier.weight(1f))
                            KpiCard("Low Stock Alerts", "${uiState.lowStockProducts.size}", Modifier.weight(1f), warning = uiState.lowStockProducts.isNotEmpty())
                        }
                    }

                    // Sales Analytics Chart
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = LavizahWhite),
                            border = BorderStroke(1.dp, LavizahBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Sales Analytics", style = MaterialTheme.typography.titleLarge, color = LavizahBlack)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AnalyticsPeriod.entries.forEach { period ->
                                            FilterChip(
                                                selected = uiState.selectedAnalyticsPeriod == period,
                                                onClick = { onSelectPeriod(period) },
                                                label = { Text(period.label, style = MaterialTheme.typography.labelSmall) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = LavizahRoseSoft,
                                                    selectedLabelColor = LavizahRose
                                                )
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                SalesBarChart(points = uiState.salesPoints)
                            }
                        }
                    }

                    // AI Profit & Benefit Analysis
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LavizahRose)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "AI Profit & Benefit Analysis",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = LavizahBlack
                                        )
                                        Text(
                                            text = "Ranked by net profit, margin %, and clothing demand",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = LavizahMutedText
                                        )
                                    }
                                }
                                TextButton(onClick = { showApiKeyDialog = true }) {
                                    Text(if (uiState.hasOpenAiKey) "AI Key ✓" else "Set AI Key", color = LavizahPlum)
                                }
                            }

                            Button(
                                onClick = onGenerateAiSummary,
                                enabled = !uiState.isGeneratingExecutiveSummary,
                                colors = ButtonDefaults.buttonColors(containerColor = LavizahRose),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (uiState.isGeneratingExecutiveSummary) "Analyzing with OpenAI..."
                                    else "Ask OpenAI: Which Products Give More Benefit?"
                                )
                            }

                            if (!uiState.aiExecutiveSummary.isNullOrBlank()) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = LavizahRoseSoft),
                                    border = BorderStroke(1.dp, LavizahRose.copy(alpha = 0.35f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("OpenAI Executive Profit Summary", style = MaterialTheme.typography.titleMedium, color = LavizahRose)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(uiState.aiExecutiveSummary, style = MaterialTheme.typography.bodyMedium, color = LavizahBlack)
                                    }
                                }
                            }
                        }
                    }

                    items(uiState.benefitInsights.take(6), key = { "ai-${it.product.id}" }) { insight ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = LavizahSage),
                            border = BorderStroke(1.dp, LavizahBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = insight.product.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LavizahBlack,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = LavizahRoseSoft,
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text(
                                            text = "+${insight.product.marginPercent}% margin",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LavizahRose,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Est. Profit: ${formatPkr(insight.totalProfitPkr)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LavizahSuccess
                                    )
                                    Text(
                                        text = "${insight.unitsSold} units • Rev ${formatPkr(insight.totalRevenuePkr)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LavizahMutedText
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "AI Tip: ${insight.recommendation}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LavizahPlum
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                // Products CRUD Tab
                val filtered = uiState.products.filter {
                    productSearch.isBlank() || it.name.contains(productSearch, ignoreCase = true)
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = productSearch,
                                onValueChange = { productSearch = it },
                                placeholder = { Text("Filter products...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    editingProduct = null
                                    showProductDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    }

                    items(filtered, key = { "crud-${it.id}" }) { product ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = LavizahWhite),
                            border = BorderStroke(
                                1.dp,
                                if (product.stockCount <= 5) LavizahLowStock else LavizahBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductArtwork(
                                    product = product,
                                    iconSize = 22.dp,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.name, style = MaterialTheme.typography.titleMedium, color = LavizahBlack)
                                    Text(
                                        text = "${formatPkr(product.pricePkr)} • Cost ${formatPkr(product.costPricePkr)} • Stock: ${product.stockCount}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LavizahMutedText
                                    )
                                    if (product.stockCount <= 5) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = LavizahLowStock, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Low Stock", style = MaterialTheme.typography.labelSmall, color = LavizahLowStock)
                                        }
                                    }
                                }
                                if (product.stockCount <= 5) {
                                    TextButton(onClick = { onRestockProduct(product.id) }) {
                                        Text("+10", color = LavizahPlum)
                                    }
                                }
                                IconButton(onClick = {
                                    editingProduct = product
                                    showProductDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = LavizahPlum)
                                }
                                IconButton(onClick = { onDeleteProduct(product.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = LavizahRose)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Orders & Tracking Tab
                val filteredOrders = uiState.orders.filter {
                    orderStatusFilter == null || it.status == orderStatusFilter
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = orderStatusFilter == null,
                                    onClick = { orderStatusFilter = null },
                                    label = { Text("All (${uiState.orders.size})") }
                                )
                            }
                            items(OrderStatus.entries) { status ->
                                FilterChip(
                                    selected = orderStatusFilter == status,
                                    onClick = { orderStatusFilter = if (orderStatusFilter == status) null else status },
                                    label = { Text(status.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LavizahRoseSoft,
                                        selectedLabelColor = LavizahRose
                                    )
                                )
                            }
                        }
                    }

                    items(filteredOrders, key = { "adm-ord-${it.id}" }) { order ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = LavizahSage),
                            border = BorderStroke(1.dp, LavizahBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${order.id} • ${order.customerName}", style = MaterialTheme.typography.titleMedium, color = LavizahBlack)
                                        Text("${order.city} • ${formatPkr(order.totalPkr)} • ${order.paymentMethod.name}", style = MaterialTheme.typography.bodyMedium, color = LavizahMutedText)
                                        if (order.trackingNumber.isNotBlank()) {
                                            Text(
                                                text = "Tracking: ${order.trackingNumber} (${order.courierName})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = LavizahPlum
                                            )
                                        }
                                    }
                                    OutlinedButton(onClick = { trackingOrder = order }) {
                                        Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(order.status.label, color = LavizahRose)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProductDialog) {
        val context = LocalContext.current
        val existing = editingProduct
        var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
        var priceText by remember(existing) { mutableStateOf((existing?.pricePkr ?: 3450).toString()) }
        var costText by remember(existing) { mutableStateOf((existing?.costPricePkr ?: 1700).toString()) }
        var stockText by remember(existing) { mutableStateOf((existing?.stockCount ?: 15).toString()) }
        var imageUrl by remember(existing) { mutableStateOf(existing?.imageUrl ?: "") }
        var desc by remember(existing) { mutableStateOf(existing?.description ?: "") }
        var selectedCat by remember(existing) { mutableStateOf(existing?.category ?: ProductCategory.OUTFITS) }

        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            if (uri != null) {
                val savedUri = LavizahStorage.copyImageToInternalStorage(context, uri)
                if (savedUri != null) {
                    imageUrl = savedUri
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showProductDialog = false },
            title = { Text(if (existing == null) "Add New Product" else "Edit Product") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    if (imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                    OutlinedButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pick Product Image from Gallery", color = LavizahRose)
                    }
                    OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Or Paste Image URL") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text("Price (PKR)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = costText,
                            onValueChange = { costText = it },
                            label = { Text("Cost (PKR)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(value = stockText, onValueChange = { stockText = it }, label = { Text("Stock Qty") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ProductCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCat == cat,
                                onClick = { selectedCat = cat },
                                label = { Text(cat.displayName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            val price = priceText.toIntOrNull() ?: 2500
                            val cost = costText.toIntOrNull() ?: (price / 2)
                            val stock = stockText.toIntOrNull() ?: 10
                            if (existing == null) {
                                onAddNewProduct(name, selectedCat, price, cost, stock, imageUrl, desc)
                            } else {
                                onUpdateProduct(existing.id, name, selectedCat, price, cost, stock, imageUrl, desc)
                            }
                            showProductDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack)
                ) {
                    Text(if (existing == null) "Publish" else "Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProductDialog = false }) { Text("Cancel") }
            }
        )
    }

    trackingOrder?.let { order ->
        var trackingInput by remember(order.id) { mutableStateOf(order.trackingNumber) }
        var courierInput by remember(order.id) { mutableStateOf(order.courierName) }
        var statusInput by remember(order.id) { mutableStateOf(order.status) }

        AlertDialog(
            onDismissRequest = { trackingOrder = null },
            title = { Text("Manage ${order.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = trackingInput,
                        onValueChange = { trackingInput = it },
                        label = { Text("Tracking Number (e.g. TCS-882910)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = courierInput,
                        onValueChange = { courierInput = it },
                        label = { Text("Courier (TCS, Leopards, Trax)") },
                        singleLine = true
                    )
                    Text("Order Status", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(OrderStatus.entries) { st ->
                            FilterChip(
                                selected = statusInput == st,
                                onClick = { statusInput = st },
                                label = { Text(st.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAssignTracking(order.id, trackingInput, courierInput, statusInput)
                        trackingOrder = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavizahRose)
                ) {
                    Text("Save & Notify")
                }
            },
            dismissButton = {
                TextButton(onClick = { trackingOrder = null }) { Text("Cancel") }
            }
        )
    }

    if (showApiKeyDialog) {
        var keyInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showApiKeyDialog = false },
            title = { Text("OpenAI API Key Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (uiState.hasOpenAiKey) "An OpenAI key is active (from build config or local settings). Enter a new key to override it:"
                        else "Paste your OpenAI API key to enable live GPT-4o-mini responses:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavizahMutedText
                    )
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("sk-...") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveOpenAiKey(keyInput)
                        showApiKeyDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack)
                ) {
                    Text("Save Key")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApiKeyDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    warning: Boolean = false
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) LavizahRoseSoft else LavizahSage
        ),
        border = BorderStroke(1.dp, if (warning) LavizahLowStock else LavizahBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = LavizahMutedText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if (highlight) LavizahRose else LavizahBlack
            )
        }
    }
}

@Composable
private fun SalesBarChart(points: List<SalesPoint>) {
    val maxRev = (points.maxOfOrNull { it.revenuePkr } ?: 1).coerceAtLeast(1)
    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(horizontal = 4.dp)
        ) {
            val count = points.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = slotWidth * 0.48f
            points.forEachIndexed { idx, pt ->
                val ratio = pt.revenuePkr.toFloat() / maxRev.toFloat()
                val barHeight = (size.height * 0.9f) * ratio
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight
                drawRoundRect(
                    color = if (idx == points.lastIndex) LavizahRose else LavizahPlum,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(pt.label, style = MaterialTheme.typography.labelSmall, color = LavizahBlack)
                    Text("${pt.orderCount} ord", style = MaterialTheme.typography.labelSmall, color = LavizahMutedText)
                }
            }
        }
    }
}
