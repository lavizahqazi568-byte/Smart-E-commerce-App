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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lavizah.shop.data.LavizahRepository
import com.lavizah.shop.model.Product
import com.lavizah.shop.model.ProductCategory
import com.lavizah.shop.ui.components.BrandAnnouncementBar
import com.lavizah.shop.ui.components.ProductCard
import com.lavizah.shop.ui.components.icon
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahPlumSoft
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahWhite
import com.lavizah.shop.viewmodel.LavizahUiState

@Composable
fun HomeScreen(
    uiState: LavizahUiState,
    onCategoryClick: (ProductCategory) -> Unit,
    onExploreCatalog: () -> Unit,
    onOpenAssistant: () -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    val featured = uiState.products.filter { it.isFeatured }.take(5)
    val featuredIds = featured.map { it.id }.toSet()

    val personalizedPool = LavizahRepository.getPersonalizedSuggestions(
        catalog = uiState.products,
        wishlistIds = uiState.wishlistIds,
        cartProductIds = uiState.cartItems.map { it.product.id }.toSet(),
        limit = uiState.products.size
    )
    val personalized = personalizedPool
        .filter { it.id !in featuredIds }
        .ifEmpty { personalizedPool }
        .take(5)
    val usedIds = featuredIds + personalized.map { it.id }.toSet()

    val newArrivals = uiState.products
        .filter { it.id !in usedIds }
        .sortedByDescending { if (it.isNewArrival) 1 else 0 }
        .take(5)
        .ifEmpty { uiState.products.filter { it.isNewArrival } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            BrandAnnouncementBar()
        }

        // Quick Search Bar Trigger
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clickable(onClick = onExploreCatalog),
                shape = RoundedCornerShape(12.dp),
                color = LavizahSage,
                border = BorderStroke(1.dp, LavizahBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = LavizahPlum,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Search jewellery, lip gloss, gifts, outfits...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavizahMutedText
                    )
                }
            }
        }

        // Editorial Hero Banner ("Where Cute Meets Royal")
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LavizahSage, LavizahRoseSoft, LavizahPlumSoft)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Surface(
                        color = LavizahWhite,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, LavizahRose.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "LAVIZAH.COM  •  NEW SEASON",
                            style = MaterialTheme.typography.labelSmall,
                            color = LavizahRose,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Where Cute\nMeets Royal",
                        style = MaterialTheme.typography.displaySmall,
                        color = LavizahBlack
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Curated anti-tarnish jewellery, peptide cosmetics, aesthetic gift hampers, outfits & Korean hair accessories.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavizahPlum
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onExploreCatalog,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LavizahBlack,
                                contentColor = LavizahWhite
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Shop Collection", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onOpenAssistant,
                            border = BorderStroke(1.dp, LavizahRose),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LavizahRose),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Stylist", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Shop by Category
        item {
            SectionHeader(
                title = "Shop by Category",
                actionText = "View All",
                onAction = onExploreCatalog
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ProductCategory.entries) { category ->
                    Surface(
                        modifier = Modifier
                            .width(126.dp)
                            .clickable { onCategoryClick(category) },
                        shape = RoundedCornerShape(14.dp),
                        color = LavizahSage,
                        border = BorderStroke(1.dp, LavizahBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(LavizahWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon(),
                                    contentDescription = category.displayName,
                                    tint = LavizahRose,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = category.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = LavizahBlack
                            )
                        }
                    }
                }
            }
        }

        // Featured Collections
        item {
            SectionHeader(
                title = "Featured Collections",
                actionText = "Explore",
                onAction = onExploreCatalog
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featured, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = product.id in uiState.wishlistIds,
                        onToggleWishlist = { onToggleWishlist(product.id) },
                        onClick = { onProductClick(product) },
                        modifier = Modifier.width(178.dp)
                    )
                }
            }
        }

        // Personalized Suggestions
        item {
            SectionHeader(
                title = "Picked For You",
                subtitle = "Based on your wishlist & royal style",
                actionText = "See More",
                onAction = onExploreCatalog
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(personalized, key = { "rec-${it.id}" }) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = product.id in uiState.wishlistIds,
                        onToggleWishlist = { onToggleWishlist(product.id) },
                        onClick = { onProductClick(product) },
                        modifier = Modifier.width(178.dp)
                    )
                }
            }
        }

        // New Arrivals
        item {
            SectionHeader(
                title = "New Arrivals",
                actionText = "All New",
                onAction = onExploreCatalog
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(newArrivals, key = { "new-${it.id}" }) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = product.id in uiState.wishlistIds,
                        onToggleWishlist = { onToggleWishlist(product.id) },
                        onClick = { onProductClick(product) },
                        modifier = Modifier.width(178.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = LavizahBlack
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavizahMutedText
                )
            }
        }
        Row(
            modifier = Modifier.clickable(onClick = onAction),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = LavizahRose
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = LavizahRose,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
