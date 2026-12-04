package com.lavizah.shop.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lavizah.shop.model.Order
import com.lavizah.shop.model.OrderStatus
import com.lavizah.shop.ui.components.formatPkr
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahSuccess
import com.lavizah.shop.ui.theme.LavizahWhite

@Composable
fun OrdersScreen(
    orders: List<Order>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = LavizahBlack)
            }
            Text(
                text = "Order History & Tracking",
                style = MaterialTheme.typography.headlineSmall,
                color = LavizahBlack
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(orders, key = { it.id }) { order ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = LavizahSage),
                    border = BorderStroke(1.dp, LavizahBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${order.id}  •  ${order.shopifyOrderRef}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LavizahBlack
                                )
                                Text(
                                    text = "${order.createdAtLabel} • ${order.city}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LavizahMutedText
                                )
                            }
                            Surface(
                                color = LavizahRoseSoft,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = order.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LavizahRose,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        order.items.forEach { item ->
                            Text(
                                text = "${item.quantity}x ${item.product.name} (${item.selectedVariant})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavizahBlack
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = order.paymentMethod.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavizahPlum
                            )
                            Text(
                                text = formatPkr(order.totalPkr),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = LavizahRose
                            )
                        }
                        if (order.trackingNumber.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tracking: ${order.trackingNumber} (${order.courierName})",
                                style = MaterialTheme.typography.labelLarge,
                                color = LavizahPlum
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OrderTrackingTimeline(currentStatus = order.status)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingTimeline(currentStatus: OrderStatus) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OrderStatus.entries.forEach { step ->
            val completed = step.stepIndex <= currentStatus.stepIndex
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (completed) LavizahSuccess else LavizahBorder)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = step.label.split(" ").last(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (completed) LavizahBlack else LavizahMutedText
                )
            }
        }
    }
}
