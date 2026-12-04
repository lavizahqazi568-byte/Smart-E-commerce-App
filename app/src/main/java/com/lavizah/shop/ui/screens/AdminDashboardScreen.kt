package com.lavizah.shop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lavizah.shop.model.AnalyticsPeriod
import com.lavizah.shop.model.OrderStatus
import com.lavizah.shop.model.ProductCategory
import com.lavizah.shop.model.SalesPoint
import com.lavizah.shop.ui.components.formatPkr
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahInStock
import com.lavizah.shop.ui.theme.LavizahLowStock
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahWhite
import com.lavizah.shop.viewmodel.LavizahUiState

@Composable
fun AdminDashboardScreen(
    uiState: LavizahUiState,
    onBack: () -> Unit,
    onLogoutAdmin: () -> Unit,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onRestockProduct: (String) -> Unit,
    onAddNewProduct: (String, ProductCategory, Int, Int, String) -> Unit,
    onSyncShopify: () -> Unit
) {
    var showAddProductDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite)
    ) {
        // Admin Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = LavizahBlack)
                }
                Column {
                    Text("Lavizah Admin", style = MaterialTheme.typography.headlineSmall, color = LavizahBlack)
                    Text("Automated Store Statistics", style = MaterialTheme.typography.bodyMedium, color = LavizahPlum)
                }
            }
            TextButton(onClick = {
                onLogoutAdmin()
                onBack()
            }) {
                Text("Exit Admin", color = LavizahRose)
            }
        }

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
                    KpiCard("Low Stock Items", "${uiState.lowStockProducts.size}", Modifier.weight(1f), warning = uiState.lowStockProducts.isNotEmpty())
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

            // Low Stock Alerts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Inventory & Low-Stock Alerts", style = MaterialTheme.typography.titleLarge, color = LavizahBlack)
                    Button(
                        onClick = { showAddProductDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Product")
                    }
                }
            }

            items(uiState.lowStockProducts, key = { "low-${it.id}" }) { product ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = LavizahSage),
                    border = BorderStroke(1.dp, LavizahLowStock)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = LavizahLowStock)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(product.name, style = MaterialTheme.typography.titleMedium, color = LavizahBlack)
                                Text(
                                    text = "${product.stockCount} units left • ${product.category.displayName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LavizahMutedText
                                )
                            }
                        }
                        Button(
                            onClick = { onRestockProduct(product.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = LavizahPlum)
                        ) {
                            Text("+10 Stock")
                        }
                    }
                }
            }

            // Order Monitoring
            item {
                Text("Order Monitoring", style = MaterialTheme.typography.titleLarge, color = LavizahBlack)
            }

            items(uiState.orders, key = { "adm-${it.id}" }) { order ->
                var statusMenu by remember { mutableStateOf(false) }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = LavizahWhite),
                    border = BorderStroke(1.dp, LavizahBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${order.id} • ${order.customerName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = LavizahBlack
                            )
                            Text(
                                text = "${order.city} • ${formatPkr(order.totalPkr)} • ${order.paymentMethod.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavizahMutedText
                            )
                        }
                        Box {
                            OutlinedButton(onClick = { statusMenu = true }) {
                                Text(order.status.label, color = LavizahRose)
                            }
                            DropdownMenu(expanded = statusMenu, onDismissRequest = { statusMenu = false }) {
                                OrderStatus.entries.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st.label) },
                                        onClick = {
                                            onUpdateOrderStatus(order.id, st)
                                            statusMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddProductDialog) {
        var name by remember { mutableStateOf("") }
        var priceText by remember { mutableStateOf("1950") }
        var stockText by remember { mutableStateOf("15") }
        var desc by remember { mutableStateOf("") }
        var selectedCat by remember { mutableStateOf(ProductCategory.JEWELLERY) }

        AlertDialog(
            onDismissRequest = { showAddProductDialog = false },
            title = { Text("Publish New Product") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") })
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price (PKR)") })
                    OutlinedTextField(value = stockText, onValueChange = { stockText = it }, label = { Text("Initial Stock") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProductCategory.entries.take(3).forEach { cat ->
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
                            onAddNewProduct(
                                name,
                                selectedCat,
                                priceText.toIntOrNull() ?: 1500,
                                stockText.toIntOrNull() ?: 10,
                                desc
                            )
                            showAddProductDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack)
                ) {
                    Text("Publish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProductDialog = false }) { Text("Cancel") }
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
