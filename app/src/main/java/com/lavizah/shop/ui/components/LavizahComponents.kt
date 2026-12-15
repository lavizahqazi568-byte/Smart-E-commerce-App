package com.lavizah.shop.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lavizah.shop.model.Product
import com.lavizah.shop.model.ProductCategory
import com.lavizah.shop.model.StockStatus
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahInStock
import com.lavizah.shop.ui.theme.LavizahLowStock
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahOutOfStock
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahPlumSoft
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahWhite
import java.text.NumberFormat
import java.util.Locale

fun formatPkr(amount: Int): String {
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
    return "Rs. $formatted"
}

fun ProductCategory.icon(): ImageVector = when (this) {
    ProductCategory.JEWELLERY -> Icons.Default.Diamond
    ProductCategory.COSMETICS -> Icons.Default.FaceRetouchingNatural
    ProductCategory.GIFTS -> Icons.Default.CardGiftcard
    ProductCategory.OUTFITS -> Icons.Default.Checkroom
    ProductCategory.HAIR_ACCESSORIES -> Icons.Default.ContentCut
}

@Composable
fun ProductArtwork(
    product: Product,
    modifier: Modifier = Modifier,
    iconSize: Dp = 44.dp
) {
    val accent = Color(product.accentHex)
    val bgBrush = when (product.category) {
        ProductCategory.OUTFITS -> Brush.linearGradient(listOf(LavizahPlumSoft, LavizahSage))
        ProductCategory.JEWELLERY -> Brush.linearGradient(listOf(LavizahSage, LavizahPlumSoft))
        ProductCategory.COSMETICS -> Brush.linearGradient(listOf(LavizahRoseSoft, LavizahWhite))
        ProductCategory.GIFTS -> Brush.linearGradient(listOf(LavizahRoseSoft, LavizahSage))
        ProductCategory.HAIR_ACCESSORIES -> Brush.linearGradient(listOf(LavizahSage, LavizahRoseSoft))
    }

    Box(
        modifier = modifier
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        if (!product.imageUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(product.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    ArtworkFallbackIcon(product = product, accent = accent, iconSize = iconSize)
                },
                error = {
                    ArtworkFallbackIcon(product = product, accent = accent, iconSize = iconSize)

                }
            )
        } else {
            ArtworkFallbackIcon(product = product, accent = accent, iconSize = iconSize)
        }

        if (product.isNewArrival) {
            Surface(
                color = LavizahBlack,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = "NEW",
                    color = LavizahWhite,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        } else if (product.originalPricePkr != null) {
            Surface(
                color = LavizahRose,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                val pct = ((product.originalPricePkr - product.pricePkr) * 100) / product.originalPricePkr
                Text(
                    text = "-$pct%",
                    color = LavizahWhite,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun StockBadge(status: StockStatus, stockCount: Int) {
    val dotColor = when (status) {
        StockStatus.IN_STOCK -> LavizahInStock
        StockStatus.LOW_STOCK -> LavizahLowStock
        StockStatus.OUT_OF_STOCK -> LavizahOutOfStock
    }
    val text = when (status) {
        StockStatus.IN_STOCK -> "In Stock"
        StockStatus.LOW_STOCK -> "Only $stockCount left"
        StockStatus.OUT_OF_STOCK -> "Sold Out"
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = LavizahMutedText
        )
    }
}

@Composable
fun ProductCard(
    product: Product,
    isWishlisted: Boolean,
    onToggleWishlist: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = LavizahWhite),
        border = BorderStroke(1.dp, LavizahBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                ProductArtwork(
                    product = product,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(LavizahWhite.copy(alpha = 0.88f))
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isWishlisted) LavizahRose else LavizahBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.category.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = LavizahPlum
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = LavizahBlack
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatPkr(product.pricePkr),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = LavizahRose
                    )
                    if (product.originalPricePkr != null) {
                        Text(
                            text = formatPkr(product.originalPricePkr),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = LavizahMutedText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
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
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${product.rating}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LavizahBlack
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BrandAnnouncementBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(LavizahBlack)
            .padding(vertical = 7.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = LavizahRose,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "FREE SHIPPING OVER RS. 3,000  •  USE CODE: ROYAL10",
                color = LavizahWhite,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun ArtworkFallbackIcon(
    product: Product,
    accent: Color,
    iconSize: Dp
) {
    Box(
        modifier = Modifier
            .size(iconSize * 1.65f)
            .clip(CircleShape)
            .background(LavizahWhite.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = product.category.icon(),
            contentDescription = product.category.displayName,
            tint = accent,
            modifier = Modifier.size(iconSize)
        )
    }
}
