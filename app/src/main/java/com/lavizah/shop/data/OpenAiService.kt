package com.lavizah.shop.data

import com.lavizah.shop.BuildConfig
import com.lavizah.shop.model.Order
import com.lavizah.shop.model.Product
import com.lavizah.shop.model.ProductBenefitInsight
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * OpenAI Chat Completions client for Lavizah's AI Shopping Stylist and Admin Profit Analyst.
 * Reads the API key from BuildConfig (sourced from gitignored local.properties) or runtime admin settings.
 */
object OpenAiService {

    private const val ENDPOINT = "https://api.openai.com/v1/chat/completions"
    private const val MODEL = "gpt-4o-mini"

    fun resolveApiKey(runtimeKey: String?): String? {
        val candidate = runtimeKey?.takeIf { it.isNotBlank() }
            ?: BuildConfig.OPENAI_API_KEY.takeIf { it.isNotBlank() }
        return candidate?.trim()
    }

    fun askShoppingAssistant(
        apiKey: String,
        userQuery: String,
        catalog: List<Product>
    ): Pair<String, List<Product>>? {
        val inStockCatalog = catalog.filter { it.stockCount > 0 }
        val catalogContext = inStockCatalog.take(20).joinToString("\n") { p ->
            "- [${p.id}] ${p.name} | Category: ${p.category.displayName} | Price: Rs. ${p.pricePkr} | Variants: ${p.variants.joinToString(", ")}"
        }

        val systemPrompt = """
            You are Lavizah's AI Shopping Stylist & Support Assistant ("Where Cute Meets Royal", lavizah.com).
            Store policies:
            - Nationwide delivery across Pakistan in 2-4 working days.
            - Standard shipping Rs. 200; FREE shipping above Rs. 3,000.
            - Payment methods: Cash on Delivery (COD), Card, JazzCash/Easypaisa.
            - 7-day easy exchange on unused outfits/accessories with tags; custom sizing available on outfits.
            - Never invent products or prices outside this catalog.

            In-stock catalog:
            $catalogContext

            Respond concisely and warmly. At the end of your reply, if recommending products, include a line:
            RECOMMEND_IDS: id1, id2
        """.trimIndent()

        val rawReply = callChatCompletions(apiKey, systemPrompt, userQuery) ?: return null
        val recLine = rawReply.lines().firstOrNull { it.startsWith("RECOMMEND_IDS:") }
        val recIds = recLine?.removePrefix("RECOMMEND_IDS:")
            ?.split(",")
            ?.map { it.trim() }
            ?.toSet()
            ?: emptySet()

        val cleanText = rawReply.lines()
            .filterNot { it.startsWith("RECOMMEND_IDS:") }
            .joinToString("\n")
            .trim()

        val matchedProducts = inStockCatalog.filter { it.id in recIds }.take(3)
        return cleanText to matchedProducts
    }

    fun askAdminProfitAnalysis(
        apiKey: String,
        insights: List<ProductBenefitInsight>,
        orders: List<Order>
    ): String? {
        val totalRev = orders.sumOf { it.totalPkr }
        val topProductsSummary = insights.take(8).joinToString("\n") { ins ->
            "- ${ins.product.name} (${ins.product.category.displayName}): Price Rs.${ins.product.pricePkr}, Cost Rs.${ins.product.costPricePkr}, Margin ${ins.product.marginPercent}%, Sold ${ins.unitsSold}, Est. Profit Rs.${ins.totalProfitPkr}, Stock ${ins.product.stockCount}"
        }

        val systemPrompt = """
            You are an e-commerce retail analyst for Lavizah (lavizah.com).
            Analyze the store's product profitability and give 3 concise, actionable bullet points:
            1) Which products/clothing items generate the highest benefit & profit.
            2) Which high-benefit items need immediate restocking.
            3) One bundle or pricing tip to boost revenue.
        """.trimIndent()

        val userPrompt = """
            Current Orders: ${orders.size} | Total Order Revenue: Rs. $totalRev
            Top Products Breakdown:
            $topProductsSummary
        """.trimIndent()

        return callChatCompletions(apiKey, systemPrompt, userPrompt)
    }

    private fun callChatCompletions(
        apiKey: String,
        systemPrompt: String,
        userPrompt: String
    ): String? {
        return try {
            val payload = JSONObject().apply {
                put("model", MODEL)
                put("temperature", 0.5)
                put("max_tokens", 350)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userPrompt)
                    })
                })
            }

            val conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $apiKey")
            }

            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) return null

            val responseBody = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(responseBody)
            json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        } catch (_: Exception) {
            null
        }
    }
}
