package com.lavizah.shop

import com.lavizah.shop.data.LavizahRepository
import com.lavizah.shop.model.OrderStatus
import com.lavizah.shop.model.PaymentMethod
import com.lavizah.shop.model.ProductCategory
import com.lavizah.shop.viewmodel.LavizahViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LavizahViewModelTest {

    @Test
    fun catalogFilterAndSearch_returnsMatchingOutfitsAndQuery() {
        val vm = LavizahViewModel()
        vm.selectCategory(ProductCategory.OUTFITS)
        val outfits = vm.uiState.value.filteredProducts
        assertTrue(outfits.size >= 8)
        assertTrue(outfits.all { it.category == ProductCategory.OUTFITS })

        vm.updateSearchQuery("Skirt")
        val searchResults = vm.uiState.value.filteredProducts
        assertTrue(searchResults.any { it.name.contains("Skirt", ignoreCase = true) })
    }

    @Test
    fun cartPromoAndCheckout_calculatesDiscountAndUpdatesStock() {
        val vm = LavizahViewModel()
        val bracelet = vm.uiState.value.products.first { it.id == "jwl-01" }
        val initialStock = bracelet.stockCount

        vm.addToCart(bracelet, bracelet.variants.first(), quantity = 2)
        assertEquals(2, vm.uiState.value.cartCount)
        assertEquals(bracelet.pricePkr * 2, vm.uiState.value.cartSubtotalPkr)

        vm.applyPromoCode("ROYAL10")
        assertTrue(vm.uiState.value.cartDiscountPkr > 0)
        assertEquals(0, vm.uiState.value.cartShippingPkr)

        val order = vm.placeOrder(
            customerName = "Lavizah Qazi",
            phone = "+92 300 1112233",
            address = "Street 5, Islamabad",
            city = "Islamabad",
            paymentMethod = PaymentMethod.COD
        )
        assertNotNull(order)
        assertEquals(0, vm.uiState.value.cartCount)
        val updatedStock = vm.uiState.value.products.first { it.id == "jwl-01" }.stockCount
        assertEquals(initialStock - 2, updatedStock)
    }

    @Test
    fun aiAssistant_recommendsWithinBudgetAndEscalatesHuman() {
        val catalog = LavizahRepository.getInitialCatalog()
        val budgetReply = LavizahRepository.generateAssistantReply("Outfits under 4500", catalog)
        assertTrue(budgetReply.recommendedProducts.isNotEmpty())
        assertTrue(budgetReply.recommendedProducts.all { it.pricePkr <= 4500 })

        val humanReply = LavizahRepository.generateAssistantReply("I need a human agent for refund", catalog)
        assertTrue(humanReply.showHumanSupportAction)
    }

    @Test
    fun adminCrudTrackingAndAiBenefitAnalysis_workEndToEnd() {
        val vm = LavizahViewModel()
        assertFalse(vm.loginAdmin("0000"))
        assertTrue(vm.loginAdmin("1234"))

        // Create product
        val beforeCount = vm.uiState.value.products.size
        vm.addNewProduct("Lavender Silk Kurta", ProductCategory.OUTFITS, 3800, 1800, 12, null, "Soft silk kurta")
        assertEquals(beforeCount + 1, vm.uiState.value.products.size)
        val created = vm.uiState.value.products.first { it.name == "Lavender Silk Kurta" }

        // Update product
        vm.updateProduct(created.id, "Lavender Silk Kurta Pro", ProductCategory.OUTFITS, 4200, 1900, 20, null, "Updated")
        val updated = vm.uiState.value.products.first { it.id == created.id }
        assertEquals(4200, updated.pricePkr)

        // Delete product
        vm.deleteProduct(created.id)
        assertEquals(beforeCount, vm.uiState.value.products.size)

        // Order status & tracking assignment
        val firstOrderId = vm.uiState.value.orders.first().id
        vm.assignOrderTracking(firstOrderId, "TCS-555123", "TCS Express", OrderStatus.DELIVERED)
        val trackedOrder = vm.uiState.value.orders.first { it.id == firstOrderId }
        assertEquals("TCS-555123", trackedOrder.trackingNumber)
        assertEquals(OrderStatus.DELIVERED, trackedOrder.status)

        // AI Benefit insights populated and sorted by profit descending
        val insights = vm.uiState.value.benefitInsights
        assertTrue(insights.isNotEmpty())
        assertTrue(insights.first().totalProfitPkr >= insights.last().totalProfitPkr)
    }

    @Test
    fun productRecommendations_excludeSourceProductAndRespectLimit() {
        val catalog = LavizahRepository.getInitialCatalog()
        val source = catalog.first()
        val recs = LavizahRepository.getRecommendationsForProduct(source, catalog, limit = 4)
        assertTrue(recs.size <= 4)
        assertFalse(recs.any { it.id == source.id })
    }
}
