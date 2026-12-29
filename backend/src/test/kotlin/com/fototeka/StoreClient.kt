package com.fototeka

import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

data class ApiResult(val status: Int, val body: JsonNode)

/** One browser: it has its own cart token and, after sign-in, its own bearer token. */
class StoreClient(private val mockMvc: MockMvc) {
    private val json = JsonMapper()
    private val cartToken = UUID.randomUUID().toString()
    var bearer: String? = null

    fun get(path: String) = send(HttpMethod.GET, path)
    fun post(path: String, body: Any = emptyMap<String, Any>()) = send(HttpMethod.POST, path, body)
    fun put(path: String, body: Any) = send(HttpMethod.PUT, path, body)
    fun delete(path: String) = send(HttpMethod.DELETE, path)

    fun articleId(seoUrl: String): Long = get("/api/catalog/articles/$seoUrl").body["id"].asLong()

    fun articleStatus(seoUrl: String): String = get("/api/catalog/articles/$seoUrl").body["status"].asString()

    fun addToCart(seoUrl: String, isUpsell: Boolean = false, quantity: Int = 1) =
        post("/api/cart/items", mapOf("articleId" to articleId(seoUrl), "quantity" to quantity, "isUpsell" to isUpsell))

    fun checkout(paymentMethod: String, expectedTotal: Any = get("/api/cart").body["total"].decimalValue()) = post(
        "/api/orders",
        mapOf(
            "customerName" to "Test Customer", "customerEmail" to "customer@example.com", "phone" to "070 111 222",
            "address" to "Test street 1", "city" to "Skopje", "postalCode" to "1000",
            "paymentMethod" to paymentMethod, "expectedTotal" to expectedTotal,
        ),
    )

    fun signInAsManager(): StoreClient = apply {
        bearer = post("/api/auth/login", mapOf("email" to "manager@fototeka.test", "password" to "test-password"))
            .body["token"].asString()
    }

    fun register(email: String): StoreClient = apply {
        bearer = post(
            "/api/auth/register",
            mapOf("firstName" to "Test", "lastName" to "Customer", "email" to email, "password" to "test-password"),
        ).body["token"].asString()
    }

    private fun send(method: HttpMethod, path: String, body: Any? = null): ApiResult {
        val builder = request(method, path).header("X-Cart-Token", cartToken)
        bearer?.let { builder.header("Authorization", "Bearer $it") }
        body?.let { builder.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(it)) }
        val response = mockMvc.perform(builder).andReturn().response
        return ApiResult(response.status, json.readTree(response.contentAsString.ifEmpty { "{}" }))
    }
}
