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
    fun catalogFilterAndSearch_returnsMatchingCategoryAndQuery() {
        val vm = LavizahViewModel()
        vm.selectCategory(ProductCategory.JEWELLERY)
        val jewellery = vm.uiState.value.filteredProducts
        assertTrue(jewellery.isNotEmpty())
        assertTrue(jewellery.all { it.category == ProductCategory.JEWELLERY })

        vm.updateSearchQuery("Bracelet")
        val searchResults = vm.uiState.value.filteredProducts
        assertTrue(searchResults.any { it.name.contains("Bracelet", ignoreCase = true) })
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
        // Subtotal 3700 - 370 = 3330 >= 3000 so shipping is FREE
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
        val budgetReply = LavizahRepository.generateAssistantReply("Gifts under 2500", catalog)
        assertTrue(budgetReply.recommendedProducts.isNotEmpty())
        assertTrue(budgetReply.recommendedProducts.all { it.pricePkr <= 2500 })

        val humanReply = LavizahRepository.generateAssistantReply("I need a human agent for refund", catalog)
        assertTrue(humanReply.showHumanSupportAction)
    }

    @Test
    fun adminLoginAndOrderUpdate_enforcesPinAndUpdatesStatus() {
        val vm = LavizahViewModel()
        assertFalse(vm.loginAdmin("0000"))
        assertTrue(vm.loginAdmin("1234"))
        assertTrue(vm.uiState.value.userProfile.isAdmin)

        val firstOrderId = vm.uiState.value.orders.first().id
        vm.updateOrderStatus(firstOrderId, OrderStatus.DELIVERED)
        assertEquals(
            OrderStatus.DELIVERED,
            vm.uiState.value.orders.first { it.id == firstOrderId }.status
        )
    }
}
