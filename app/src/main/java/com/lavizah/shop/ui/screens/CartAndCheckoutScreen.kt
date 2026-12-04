package com.lavizah.shop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lavizah.shop.model.Order
import com.lavizah.shop.model.PaymentMethod
import com.lavizah.shop.ui.components.ProductArtwork
import com.lavizah.shop.ui.components.formatPkr
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahError
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahSuccess
import com.lavizah.shop.ui.theme.LavizahWhite
import com.lavizah.shop.viewmodel.LavizahUiState

@Composable
fun CartAndCheckoutScreen(
    uiState: LavizahUiState,
    onUpdateQuantity: (String, String, Int) -> Unit,
    onRemoveItem: (String, String) -> Unit,
    onApplyPromo: (String) -> Unit,
    onPlaceOrder: (String, String, String, String, PaymentMethod) -> Order?,
    onExploreCatalog: () -> Unit,
    onViewOrders: () -> Unit
) {
    var showCheckoutForm by remember { mutableStateOf(false) }
    var confirmedOrder by remember { mutableStateOf<Order?>(null) }
    var promoInput by remember(uiState.promoCode) { mutableStateOf(uiState.promoCode) }

    var name by remember(uiState.userProfile.name) { mutableStateOf(uiState.userProfile.name) }
    var phone by remember(uiState.userProfile.phone) { mutableStateOf(uiState.userProfile.phone) }
    var address by remember(uiState.userProfile.address) { mutableStateOf(uiState.userProfile.address) }
    var city by remember(uiState.userProfile.city) { mutableStateOf(uiState.userProfile.city) }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.COD) }
    var validationError by remember { mutableStateOf<String?>(null) }

    if (confirmedOrder != null) {
        val order = confirmedOrder!!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LavizahWhite)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LavizahSage),
                border = BorderStroke(1.dp, LavizahBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = LavizahSuccess,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Thank You, ${order.customerName}!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = LavizahBlack
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Order ${order.id} (${order.shopifyOrderRef}) confirmed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavizahPlum
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Total: ${formatPkr(order.totalPkr)} • ${order.paymentMethod.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = LavizahRose
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            confirmedOrder = null
                            showCheckoutForm = false
                            onViewOrders()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Track Order")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            confirmedOrder = null
                            showCheckoutForm = false
                            onExploreCatalog()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continue Shopping", color = LavizahBlack)
                    }
                }
            }
        }
        return
    }

    if (uiState.cartItems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LavizahWhite)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = null,
                    tint = LavizahPlum,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Your shopping bag is empty",
                    style = MaterialTheme.typography.titleLarge,
                    color = LavizahBlack
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Add jewellery, cosmetics, gifts, or outfits to get started.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavizahMutedText
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onExploreCatalog,
                    colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack)
                ) {
                    Text("Shop Now")
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showCheckoutForm) "Secure Checkout" else "Shopping Bag (${uiState.cartCount})",
                style = MaterialTheme.typography.headlineMedium,
                color = LavizahBlack
            )
            if (showCheckoutForm) {
                OutlinedButton(onClick = { showCheckoutForm = false }) {
                    Text("Back to Bag", color = LavizahBlack)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!showCheckoutForm) {
                items(uiState.cartItems, key = { "${it.product.id}-${it.selectedVariant}" }) { item ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = LavizahWhite),
                        border = BorderStroke(1.dp, LavizahBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductArtwork(
                                product = item.product,
                                iconSize = 28.dp,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LavizahBlack
                                )
                                Text(
                                    text = item.selectedVariant,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LavizahPlum
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatPkr(item.lineTotalPkr),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = LavizahRose
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                IconButton(
                                    onClick = { onRemoveItem(item.product.id, item.selectedVariant) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Remove",
                                        tint = LavizahMutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onUpdateQuantity(item.product.id, item.selectedVariant, -1) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                    Text("${item.quantity}", style = MaterialTheme.typography.titleMedium)
                                    IconButton(
                                        onClick = { onUpdateQuantity(item.product.id, item.selectedVariant, 1) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Promo Code Box
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = promoInput,
                            onValueChange = { promoInput = it },
                            label = { Text("Promo code (try ROYAL10)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onApplyPromo(promoInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = LavizahPlum),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text("Apply")
                        }
                    }
                }
            } else {
                // Checkout Delivery & Payment Form
                item {
                    Text(
                        text = "Delivery Details",
                        style = MaterialTheme.typography.titleLarge,
                        color = LavizahBlack
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Street Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Payment Method",
                        style = MaterialTheme.typography.titleLarge,
                        color = LavizahBlack
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PaymentMethod.entries.forEach { method ->
                        val selected = selectedPayment == method
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { selectedPayment = method },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) LavizahRoseSoft else LavizahSage,
                            border = BorderStroke(1.dp, if (selected) LavizahRose else LavizahBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { selectedPayment = method },
                                    colors = RadioButtonDefaults.colors(selectedColor = LavizahRose)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(method.title, style = MaterialTheme.typography.titleMedium, color = LavizahBlack)
                                    Text(method.subtitle, style = MaterialTheme.typography.bodyMedium, color = LavizahMutedText)
                                }
                            }
                        }
                    }
                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(validationError!!, color = LavizahError, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Order Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = LavizahSage),
                    border = BorderStroke(1.dp, LavizahBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SummaryRow("Subtotal", formatPkr(uiState.cartSubtotalPkr))
                        if (uiState.cartDiscountPkr > 0) {
                            SummaryRow("Discount (${uiState.promoCode})", "-${formatPkr(uiState.cartDiscountPkr)}", highlight = true)
                        }
                        SummaryRow(
                            "Shipping",
                            if (uiState.cartShippingPkr == 0) "FREE" else formatPkr(uiState.cartShippingPkr)
                        )
                        HorizontalDivider(color = LavizahBorder, modifier = Modifier.padding(vertical = 8.dp))
                        SummaryRow("Total", formatPkr(uiState.cartTotalPkr), bold = true)
                    }
                }
            }
        }

        // Bottom CTA
        Surface(
            shadowElevation = 6.dp,
            color = LavizahWhite,
            border = BorderStroke(1.dp, LavizahBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        if (!showCheckoutForm) {
                            showCheckoutForm = true
                        } else {
                            if (name.isBlank() || phone.length < 7 || address.isBlank() || city.isBlank()) {
                                validationError = "Please complete all delivery fields before placing your order."
                            } else {
                                validationError = null
                                confirmedOrder = onPlaceOrder(name, phone, address, city, selectedPayment)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (showCheckoutForm) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = if (showCheckoutForm) "Confirm Order — ${formatPkr(uiState.cartTotalPkr)}"
                        else "Proceed to Checkout — ${formatPkr(uiState.cartTotalPkr)}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    bold: Boolean = false,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = LavizahBlack
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.bodyMedium,
            color = when {
                highlight -> LavizahSuccess
                bold -> LavizahRose
                else -> LavizahBlack
            }
        )
    }
}
