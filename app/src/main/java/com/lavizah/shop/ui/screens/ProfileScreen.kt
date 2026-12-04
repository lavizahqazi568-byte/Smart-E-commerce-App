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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahWhite
import com.lavizah.shop.viewmodel.LavizahUiState

@Composable
fun ProfileScreen(
    uiState: LavizahUiState,
    onSignIn: (String, String, String, String, String) -> Unit,
    onSignOut: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAssistant: () -> Unit,
    onAdminLogin: (String) -> Boolean,
    onOpenAdminDashboard: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var adminPin by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LavizahSage),
                border = BorderStroke(1.dp, LavizahBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(LavizahRoseSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = LavizahRose,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (uiState.userProfile.isSignedIn) uiState.userProfile.name else "Lavizah Guest",
                            style = MaterialTheme.typography.titleLarge,
                            color = LavizahBlack
                        )
                        Text(
                            text = if (uiState.userProfile.isSignedIn) uiState.userProfile.email
                            else "Sign in to sync wishlist & orders",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavizahMutedText
                        )
                    }
                    if (uiState.userProfile.isSignedIn) {
                        OutlinedButton(onClick = onSignOut) {
                            Text("Sign Out", color = LavizahBlack)
                        }
                    } else {
                        Button(
                            onClick = { showEditDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack)
                        ) {
                            Text("Sign In")
                        }
                    }
                }
            }
        }

        item {
            ProfileMenuRow(
                icon = Icons.Default.LocalShipping,
                title = "Orders & Tracking",
                subtitle = "${uiState.orders.size} orders • Live Shopify status",
                onClick = onOpenOrders
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Default.Favorite,
                title = "Saved Wishlist",
                subtitle = "${uiState.wishlistIds.size} items saved",
                onClick = onOpenWishlist
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Default.SupportAgent,
                title = "AI Shopping Assistant & Support",
                subtitle = "Instant styling advice, delivery & returns help",
                onClick = onOpenAssistant
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Default.AdminPanelSettings,
                title = "Store Admin Portal",
                subtitle = if (uiState.userProfile.isAdmin) "Signed in as Admin • Tap to open dashboard"
                else "Protected analytics, orders & inventory management",
                accentRose = true,
                onClick = {
                    if (uiState.userProfile.isAdmin) onOpenAdminDashboard()
                    else showAdminDialog = true
                }
            )
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(uiState.userProfile.name) }
        var email by remember { mutableStateOf(uiState.userProfile.email) }
        var phone by remember { mutableStateOf(uiState.userProfile.phone) }
        var address by remember { mutableStateOf(uiState.userProfile.address) }
        var city by remember { mutableStateOf(uiState.userProfile.city) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Customer Account") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") })
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") })
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSignIn(name, email, phone, address, city)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavizahBlack)
                ) {
                    Text("Save & Sign In")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAdminDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            title = { Text("Admin Portal Login") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter store administrator PIN to access automated sales statistics and order controls. (Demo PIN: 1234)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavizahMutedText
                    )
                    OutlinedTextField(
                        value = adminPin,
                        onValueChange = { adminPin = it },
                        label = { Text("Admin PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onAdminLogin(adminPin)) {
                            adminPin = ""
                            showAdminDialog = false
                            onOpenAdminDashboard()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavizahRose)
                ) {
                    Text("Unlock Dashboard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentRose: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = LavizahWhite),
        border = BorderStroke(1.dp, LavizahBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (accentRose) LavizahRoseSoft else LavizahSage),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (accentRose) LavizahRose else LavizahPlum
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = LavizahBlack)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = LavizahMutedText)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = LavizahMutedText
            )
        }
    }
}
