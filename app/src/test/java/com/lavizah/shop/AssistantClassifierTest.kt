package com.lavizah.shop

import com.lavizah.shop.data.AssistantClassifier
import com.lavizah.shop.data.AssistantIntent
import com.lavizah.shop.data.LavizahRepository
import com.lavizah.shop.model.ProductCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantClassifierTest {
    @Test
    fun routesUnseenShopQueries() {
        val cases = mapOf(
            AssistantIntent.HUMAN to listOf("Can a representative help?", "My necklace arrived broken"),
            AssistantIntent.DELIVERY to listOf("Is postage free?", "Could I use Easypaisa?"),
            AssistantIntent.RETURNS to listOf("Can we swap sizes?", "What are the measurements?"),
            AssistantIntent.OUTFITS to listOf("Any trousers for dinner?", "A blazer for work"),
            AssistantIntent.JEWELLERY to listOf("I like silver studs", "Do you sell bangles?"),
            AssistantIntent.COSMETICS to listOf("A tint for my cheeks", "Looking for a lipstick"),
            AssistantIntent.GIFTS to listOf("Something for her birthday", "Suggest an anniversary hamper"),
            AssistantIntent.HAIR_ACCESSORIES to listOf("Got anything for a ponytail?", "Matching floral hairpins")
        )
        for ((intent, queries) in cases) {
            for (query in queries) assertEquals(query, intent, AssistantClassifier.predict(query))
        }
        assertNull(AssistantClassifier.predict("xyzzy"))
    }

    @Test
    fun recommendationsUseSuppliedStockAndFormattedBudget() {
        val catalog = LavizahRepository.getInitialCatalog()
        val available = catalog.first { it.category == ProductCategory.JEWELLERY }
            .copy(id = "live", pricePkr = 2000, stockCount = 1)
        val inventory = listOf(available, available.copy(id = "sold", stockCount = 0),
            available.copy(id = "expensive", pricePkr = 2001))
        val reply = LavizahRepository.generateAssistantReply("Bangles below Rs. 2,000", inventory)
        assertEquals(listOf(available), reply.recommendedProducts)
        assertTrue(LavizahRepository.generateAssistantReply("Contact a representative", inventory)
            .showHumanSupportAction)
    }
}
