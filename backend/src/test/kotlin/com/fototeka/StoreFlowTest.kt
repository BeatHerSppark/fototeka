package com.fototeka

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.MockMvc
import java.time.Duration
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Every test uses its own camera, because each one exists only once. */
@IntegrationTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StoreFlowTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val clock: TestClock,
    private val jdbcClient: JdbcClient,
) {
    private lateinit var client: StoreClient

    @BeforeEach
    fun newBrowser() {
        client = StoreClient(mockMvc)
    }

    // Catalog

    @Test
    fun `search matches word prefixes and filters`() {
        val results = client.get("/api/catalog/articles?search=can ix&category=digital-cameras").body["items"]
        assertEquals(listOf("Canon IXUS 190"), results.toList().map { it["title"].asString() })
        assertEquals(200, client.get("/api/catalog/articles?search=%26 | ' :*").status)
        val cheapFirst = client.get("/api/catalog/articles?condition=GOOD&sort=PRICE_ASC&maxPrice=5500").body["items"]
        assertTrue(cheapFirst.size() > 0 && cheapFirst.all { it["conditionGrade"].asString() == "GOOD" })
    }

    // Reservation (process 2)

    @Test
    fun `a camera in one cart is unavailable to others until 15 minutes pass`() {
        assertEquals(200, client.addToCart("kiev-4a").status)
        assertEquals("RESERVED", client.articleStatus("kiev-4a"))

        val other = StoreClient(mockMvc)
        assertEquals(409, other.addToCart("kiev-4a").status)

        clock.advance(Duration.ofMinutes(16))
        assertEquals(200, other.addToCart("kiev-4a").status)
        assertEquals(0, client.get("/api/cart").body["items"].size())
    }

    @Test
    fun `simultaneous customers cannot reserve the same camera`() {
        val id = client.articleId("konica-pop")
        val browsers = List(8) { StoreClient(mockMvc) }
        val statuses = Executors.newFixedThreadPool(8).use { pool ->
            pool.invokeAll(browsers.map { Callable { it.post("/api/cart/items", mapOf("articleId" to id)).status } }).map { it.get() }
        }
        assertEquals(1, statuses.count { it == 200 }, "statuses: $statuses")
        assertEquals(7, statuses.count { it == 409 }, "statuses: $statuses")
    }

    @Test
    fun `removing a camera releases it`() {
        client.addToCart("zenit-e-olympic-edition")
        client.delete("/api/cart/items/${client.articleId("zenit-e-olympic-edition")}")
        assertEquals("IN_STOCK", client.articleStatus("zenit-e-olympic-edition"))
    }

    // Recommendations (process 1)

    @Test
    fun `accepted recommendation is discounted only while its camera is in the cart`() {
        client.addToCart("canon-ixus-190")
        val recommendations = client.get("/api/cart/recommendations").body
        assertEquals(3, recommendations.size())
        assertEquals("Fototeka NB-11L battery", recommendations[0]["accessory"]["title"].asString())
        assertEquals(765, recommendations[0]["discountedPrice"].asInt())

        val cart = client.addToCart("fototeka-nb-11l-battery", isUpsell = true).body
        assertEquals(9000 + 765 + 150, cart["total"].asInt())
        assertEquals(2, client.get("/api/cart/recommendations").body.size())

        val withoutCamera = client.delete("/api/cart/items/${client.articleId("canon-ixus-190")}").body
        assertEquals(900 + 150, withoutCamera["total"].asInt())
    }

    @Test
    fun `an accessory that is not recommended gets no discount`() {
        client.addToCart("canon-legria-hf-r206")
        val cart = client.addToCart("kodak-portra-400-120", isUpsell = true).body
        assertEquals(10000 + 1200 + 150, cart["total"].asInt())
    }

    // Checkout

    @Test
    fun `guest pays on delivery and the order goes through its whole life`() {
        client.addToCart("nikon-coolpix-s60")
        client.addToCart("fototeka-sd-card-32-gb", isUpsell = true)
        val order = client.checkout("COD").body
        val id = order["id"].asLong()
        assertEquals("CONFIRMED", order["status"].asString())
        assertEquals("PENDING", order["payment"]["status"].asString())
        assertEquals("SOLD", client.articleStatus("nikon-coolpix-s60"))
        assertEquals(0, client.get("/api/cart").body["items"].size())

        assertEquals(200, client.post("/api/orders/lookup", mapOf("orderId" to id, "email" to "Customer@example.com")).status)
        assertEquals(404, client.post("/api/orders/lookup", mapOf("orderId" to id, "email" to "other@example.com")).status)

        val manager = StoreClient(mockMvc).signInAsManager()
        assertEquals(409, manager.put("/api/admin/orders/$id/shipment", mapOf("status" to "DELIVERED")).status)
        listOf("PACKED", "SHIPPED").forEach { manager.put("/api/admin/orders/$id/shipment", mapOf("status" to it)) }
        val delivered = manager.put("/api/admin/orders/$id/shipment", mapOf("status" to "DELIVERED")).body
        assertEquals("DELIVERED", delivered["status"].asString())
        assertEquals("PAID", delivered["payment"]["status"].asString())
        assertNotNull(delivered["payment"]["invoiceNo"].asString())
    }

    @Test
    fun `declined card can be retried and approved`() {
        client.addToCart("olympus-e-420")
        val order = client.checkout("CARD").body
        assertEquals("NEW", order["status"].asString())
        assertEquals("RESERVED", client.articleStatus("olympus-e-420"))

        val reference = order["payment"]["reference"].asString()
        assertEquals("FAILED", client.post("/api/payments/$reference/complete", mapOf("approved" to false)).body["status"].asString())
        val retry = client.post("/api/payments/$reference/retry").body["reference"].asString()
        assertEquals("PAID", client.post("/api/payments/$retry/complete", mapOf("approved" to true)).body["status"].asString())
        assertEquals(409, client.post("/api/payments/$retry/complete", mapOf("approved" to true)).status)
        assertEquals("SOLD", client.articleStatus("olympus-e-420"))
    }

    @Test
    fun `payment approved after the reservation expired fails and sells nothing`() {
        client.addToCart("sony-dcr-pc8e")
        val reference = client.checkout("CARD").body["payment"]["reference"].asString()
        clock.advance(Duration.ofMinutes(16))
        StoreClient(mockMvc).get("/api/cart")
        assertEquals("FAILED", client.post("/api/payments/$reference/complete", mapOf("approved" to true)).body["status"].asString())
        assertEquals("IN_STOCK", client.articleStatus("sony-dcr-pc8e"))
    }

    @Test
    fun `returned order puts everything back in stock`() {
        val stockBefore = client.get("/api/catalog/articles/kodak-gold-200-35-mm-36-exp").body["quantity"].asInt()
        client.addToCart("praktica-nova-1")
        client.addToCart("kodak-gold-200-35-mm-36-exp", isUpsell = true, quantity = 2)
        val id = client.checkout("COD").body["id"].asLong()
        val manager = StoreClient(mockMvc).signInAsManager()
        listOf("PACKED", "SHIPPED", "FAILED", "RETURNED").forEach {
            assertEquals(200, manager.put("/api/admin/orders/$id/shipment", mapOf("status" to it)).status)
        }
        assertEquals("IN_STOCK", client.articleStatus("praktica-nova-1"))
        assertEquals(stockBefore, client.get("/api/catalog/articles/kodak-gold-200-35-mm-36-exp").body["quantity"].asInt())
    }

    @Test
    fun `checkout refuses a total the customer did not see and an empty cart`() {
        assertEquals(409, client.checkout("COD", expectedTotal = 0).status)
        client.addToCart("olympus-mju-1040")
        assertEquals(409, client.checkout("COD", expectedTotal = 1).status)
    }

    // Accounts

    @Test
    fun `guest cart follows the customer into the account, and orders stay private`() {
        client.addToCart("belomo-agat-18k")
        client.register("merge@example.com")
        assertEquals(1, client.post("/api/cart/merge").body["items"].size())
        val id = client.checkout("COD").body["id"].asLong()
        assertEquals(1, client.get("/api/orders").body.size())
        assertEquals("Skopje", client.get("/api/orders/last-address").body["city"].asString())
        assertEquals(404, StoreClient(mockMvc).register("stranger@example.com").get("/api/orders/$id").status)
        assertEquals(401, StoreClient(mockMvc).get("/api/orders/$id").status)
    }

    @Test
    fun `admin is closed to customers and guests`() {
        assertEquals(401, client.get("/api/admin/reports").status)
        assertEquals(403, client.register("curious@example.com").get("/api/admin/reports").status)
        assertEquals(401, StoreClient(mockMvc).post("/api/auth/login", mapOf("email" to "manager@fototeka.test", "password" to "wrong")).status)
    }

    @Test
    fun `manager publishes a camera, computes recommendations and reads the reports`() {
        val manager = client.signInAsManager()
        val device = mapOf(
            "categorySlug" to "digital-cameras", "brand" to "Canon", "model" to "IXUS 190", "description" to "Second one",
            "conditionGrade" to "GOOD", "price" to 8000,
        )
        assertEquals("canon-ixus-190-2", manager.post("/api/admin/articles", device).body["seoUrl"].asString())
        assertEquals(400, manager.post("/api/admin/articles", device + ("salePrice" to 9000)).status)

        val rules = manager.post("/api/admin/recommendations/compute").body
        assertTrue(rules.any { it["type"].asString() == "BOUGHT_TOGETHER" })

        val reports = manager.get("/api/admin/reports").body
        val demoOrders = jdbcClient.sql("SELECT count(*) FROM sales.orders WHERE source = 'DEMO'").query(Int::class.java).single()
        assertEquals(41, demoOrders)
        assertTrue(reports["monthlySales"].sumOf { it["orders"].asInt() } >= demoOrders)
        assertTrue(reports["sameDayShipping"]["onTime"].asInt() in 1..reports["sameDayShipping"]["total"].asInt())
        assertTrue(reports["accessoryStock"].size() > 0)
    }
}
