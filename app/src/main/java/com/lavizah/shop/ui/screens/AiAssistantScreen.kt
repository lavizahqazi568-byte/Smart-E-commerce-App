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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lavizah.shop.model.ChatMessage
import com.lavizah.shop.model.Product
import com.lavizah.shop.ui.components.ProductArtwork
import com.lavizah.shop.ui.components.formatPkr
import com.lavizah.shop.ui.theme.LavizahBlack
import com.lavizah.shop.ui.theme.LavizahBorder
import com.lavizah.shop.ui.theme.LavizahMutedText
import com.lavizah.shop.ui.theme.LavizahPlum
import com.lavizah.shop.ui.theme.LavizahRose
import com.lavizah.shop.ui.theme.LavizahRoseSoft
import com.lavizah.shop.ui.theme.LavizahSage
import com.lavizah.shop.ui.theme.LavizahWhite

@Composable
fun AiAssistantScreen(
    messages: List<ChatMessage>,
    isAiThinking: Boolean = false,
    onSendMessage: (String) -> Unit,
    onEscalateHuman: () -> Unit,
    onProductClick: (Product) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = listOf(
        "Gifts under Rs. 3000",
        "Jewellery for party",
        "Lip gloss & blush",
        "Delivery & COD info",
        "Return policy",
        "Talk to human support"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LavizahWhite)
    ) {
        // Header
        Surface(
            color = LavizahSage,
            border = BorderStroke(1.dp, LavizahBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LavizahRoseSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = LavizahRose
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Lavizah AI Stylist & Support",
                        style = MaterialTheme.typography.titleMedium,
                        color = LavizahBlack
                    )
                    Text(
                        text = "Grounded in live Lavizah catalog & store policies",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavizahPlum
                    )
                }
            }
        }

        // Chat List
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(
                    message = msg,
                    onProductClick = onProductClick,
                    onEscalateHuman = onEscalateHuman
                )
            }
            if (isAiThinking) {
                item {
                    Surface(
                        color = LavizahSage,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, LavizahBorder)
                    ) {
                        Text(
                            text = "Lavizah AI Stylist is thinking...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavizahPlum,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Quick Prompts
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = { onSendMessage(prompt) },
                    label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // Input Bar
        Surface(
            color = LavizahWhite,
            border = BorderStroke(1.dp, LavizahBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask for gift ideas, outfits, delivery...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LavizahRose,
                        unfocusedBorderColor = LavizahBorder,
                        focusedContainerColor = LavizahSage,
                        unfocusedContainerColor = LavizahSage
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendMessage(input)
                            input = ""
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(LavizahBlack)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = LavizahWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    onProductClick: (Product) -> Unit,
    onEscalateHuman: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (message.isFromUser) LavizahBlack else LavizahSage,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isFromUser) 16.dp else 4.dp,
                bottomEnd = if (message.isFromUser) 4.dp else 16.dp
            ),
            border = if (message.isFromUser) null else BorderStroke(1.dp, LavizahBorder),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (message.isFromUser) LavizahWhite else LavizahBlack,
                modifier = Modifier.padding(12.dp)
            )
        }

        if (message.recommendedProducts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(


                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(message.recommendedProducts, key = { "chat-${message.id}-${it.id}" }) { product ->
                    Card(
                        modifier = Modifier
                            .width(176.dp)
                            .clickable { onProductClick(product) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = LavizahWhite),
                        border = BorderStroke(1.dp, LavizahBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductArtwork(
                                product = product,
                                iconSize = 22.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 2,
                                    color = LavizahBlack
                                )
                                Text(
                                    text = formatPkr(product.pricePkr),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = LavizahRose
                                )
                            }
                        }
                    }
                }
            }
        }

        if (message.showHumanSupportAction) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onEscalateHuman,
                border = BorderStroke(1.dp, LavizahRose),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LavizahRose)
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Connect to Human Support")
            }
        }
    }
}
