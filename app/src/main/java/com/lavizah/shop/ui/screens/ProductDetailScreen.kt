package com.lavizah.shop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.lavizah.shop.data.LavizahRepository
import com.lavizah.shop.model.Product
import com.lavizah.shop.ui.components.ProductArtwork
import com.lavizah.shop.ui.components.ProductCard
import com.lavizah.shop.ui.components.StockBadge
import com.lavizah.shop.ui.components.formatPkr
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    catalog: List<Product>,
    wishlistIds: Set<String>,
    onBack: () -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (Product, String) -> Unit,
    onSelectRelated: (Product) -> Unit
) {
    var selectedVariant by remember(product.id) {
        mutableStateOf(product.variants.firstOrNull() ?: "Standard")
    }
    val relatedProducts = remember(product.id, catalog) {
        LavizahRepository.getRecommendationsForProduct(product, catalog)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = LavizahBlack)
            }
            Text(
                text = product.category.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = LavizahPlum
            )
            IconButton(onClick = { onToggleWishlist(product.id) }) {
                val wished = product.id in wishlistIds
                Icon(
                    imageVector = if (wished) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Wishlist",
                    tint = if (wished) LavizahRose else LavizahBlack
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                ProductArtwork(
                    product = product,
                    iconSize = 72.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            }

            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StockBadge(product.stockStatus, product.stockCount)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = LavizahRose,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${product.rating} (${product.reviewCount} reviews)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavizahBlack
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = LavizahBlack
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = formatPkr(product.pricePkr),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = LavizahRose
                        )
                        if (product.originalPricePkr != null) {
                            Text(
                                text = formatPkr(product.originalPricePkr),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = LavizahMutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Select Option / Variant",
                        style = MaterialTheme.typography.titleMedium,
                        color = LavizahBlack
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        product.variants.forEach { variant ->
                            FilterChip(
                                selected = selectedVariant == variant,
                                onClick = { selectedVariant = variant },
                                label = { Text(variant) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LavizahRoseSoft,
                                    selectedLabelColor = LavizahRose
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleMedium,
                        color = LavizahBlack
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = LavizahMutedText
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LavizahSage,
                        border = BorderStroke(1.dp, LavizahBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = LavizahPlum
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Cash on Delivery & Express Shipping",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LavizahBlack
                                )
                                Text(
                                    text = "2–4 working days across Pakistan. Free delivery above Rs. 3,000.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LavizahMutedText
                                )
                            }
                        }
                    }
                }
            }

            if (relatedProducts.isNotEmpty()) {
                item {
                    HorizontalDivider(color = LavizahBorder, modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "You May Also Like",
                        style = MaterialTheme.typography.headlineSmall,
                        color = LavizahBlack,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(relatedProducts, key = { "rel-${it.id}" }) { rec ->
                            ProductCard(
                                product = rec,
                                isWishlisted = rec.id in wishlistIds,
                                onToggleWishlist = { onToggleWishlist(rec.id) },
                                onClick = { onSelectRelated(rec) },
                                modifier = Modifier.width(172.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Add to Bag Bar
        Surface(
            shadowElevation = 6.dp,
            color = LavizahWhite,
            border = BorderStroke(1.dp, LavizahBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = { onAddToCart(product, selectedVariant) },
                    enabled = product.stockCount > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LavizahBlack,
                        contentColor = LavizahWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (product.stockCount > 0) "Add to Bag — ${formatPkr(product.pricePkr)}"
                        else "Out of Stock",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
