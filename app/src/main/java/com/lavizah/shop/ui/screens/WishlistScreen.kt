package com.lavizah.shop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lavizah.shop.model.Product
import com.lavizah.shop.ui.components.ProductCard
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahWhite
import com.lavizah.shop.viewmodel.LavizahUiState

@Composable
fun WishlistScreen(
    uiState: LavizahUiState,
    onProductClick: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onBrowseCatalog: () -> Unit
) {
    val wishlist = uiState.wishlistProducts

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = "Your Wishlist",
                style = MaterialTheme.typography.headlineMedium,
                color = LavizahBlack
            )
            Text(
                text = "${wishlist.size} saved royal favourites",
                style = MaterialTheme.typography.bodyMedium,
                color = LavizahMutedText
            )
        }

        if (wishlist.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = LavizahRose,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your wishlist is empty",
                        style = MaterialTheme.typography.titleLarge,
                        color = LavizahBlack
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap the heart icon on any product to save it for later.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavizahMutedText
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onBrowseCatalog,
                        colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack)
                    ) {
                        Text("Explore Lavizah")
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(wishlist, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = true,
                        onToggleWishlist = { onToggleWishlist(product.id) },
                        onClick = { onProductClick(product) }
                    )
                }
            }
        }
    }
}
