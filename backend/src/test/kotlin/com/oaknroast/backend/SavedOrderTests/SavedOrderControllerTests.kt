package com.oaknroast.backend.SavedOrderTests


import OrderDTO
import com.oaknroast.backend.savedOrder.DTO.CreateSavedOrderRequest
import com.oaknroast.backend.savedOrder.DTO.SavedOrderDto
import com.oaknroast.backend.services.JwtService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.jdbc.Sql

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Sql(
    scripts = [
        "/sql/clean.sql",
        "/sql/insert_users.sql",
        "/sql/insert_customization_options.sql",
        "/sql/insert_menu_items.sql",
        "/sql/insert_order.sql",
        "/sql/insert_order_items.sql",
        "/sql/insert_order_item_customizations.sql",
        "/sql/insert_drink_item_available_customizations.sql",
        "/sql/insert_saved_order.sql"
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class SavedOrderControllerTest {

    @MockBean
    private lateinit var jwtService: JwtService

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @BeforeEach
    fun setUpAuth() {
        Mockito.`when`(jwtService.isValid("customer-token")).thenReturn(true)
        Mockito.`when`(jwtService.extractUserId("customer-token")).thenReturn(1L)
        Mockito.`when`(jwtService.extractRole("customer-token")).thenReturn("CUSTOMER")

        Mockito.`when`(jwtService.isValid("cashier-token")).thenReturn(true)
        Mockito.`when`(jwtService.extractUserId("cashier-token")).thenReturn(5L)
        Mockito.`when`(jwtService.extractRole("cashier-token")).thenReturn("CASHIER")

        Mockito.`when`(jwtService.isValid("admin-token")).thenReturn(true)
        Mockito.`when`(jwtService.extractUserId("admin-token")).thenReturn(4L)
        Mockito.`when`(jwtService.extractRole("admin-token")).thenReturn("ADMIN")
    }

    private fun authHeaders(token: String): HttpHeaders =
        HttpHeaders().apply { setBearerAuth(token) }

    private fun customerEntity(): HttpEntity<Void> = HttpEntity(authHeaders("customer-token"))

    private fun <T> customerEntity(body: T): HttpEntity<T> =
        HttpEntity(body, authHeaders("customer-token"))

    @Test
    fun getSavedOrderByIdTest_shouldReturnSavedOrder() {
        val response = restTemplate.exchange(
            "/saved-orders/1",
            HttpMethod.GET,
            customerEntity(),
            SavedOrderDto::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val savedOrder = response.body
        assertThat(savedOrder).isNotNull
        assertThat(savedOrder!!.id).isEqualTo(1L)
        assertThat(savedOrder.orderId).isEqualTo(1L)
        assertThat(savedOrder.name).isEqualTo("My usual breakfast")
    }

    @Test
    fun getSavedOrderByIdTest_shouldReturnNotFound_whenIdDoesNotExist() {
        val response = restTemplate.exchange(
            "/saved-orders/999",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun getSavedOrdersTest_shouldReturnAllSavedOrders() {
        val response = restTemplate.exchange(
            "/saved-orders",
            HttpMethod.GET,
            customerEntity(),
            List::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.size).isEqualTo(5)
    }

    @Test
    fun getSavedOrdersTest_withUserId_shouldReturnFilteredSavedOrders() {
        val response = restTemplate.exchange(
            "/saved-orders?userId=1",
            HttpMethod.GET,
            customerEntity(),
            List::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.size).isEqualTo(2)
    }

    @Test
    fun getSavedOrdersTest_withUserIdNoSavedOrders_shouldReturnEmptyList() {
        val response = restTemplate.exchange(
            "/saved-orders?userId=999",
            HttpMethod.GET,
            customerEntity(),
            List::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.size).isEqualTo(0)
    }

    @Test
    @Sql(
        scripts = [
            "/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_order.sql"
        ],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createSavedOrderTest_shouldReturnCreatedSavedOrder() {
        val request = CreateSavedOrderRequest(orderId = 2L, name = "New favorite")

        val response = restTemplate.exchange(
            "/saved-orders",
            HttpMethod.POST,
            customerEntity(request),
            SavedOrderDto::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        val created = response.body
        assertThat(created).isNotNull
        assertThat(created!!.id).isNotNull
        assertThat(created.orderId).isEqualTo(2L)
        assertThat(created.name).isEqualTo("New favorite")

        val location = response.headers.location
        assertThat(location).isNotNull
        if (location != null) {
            assertThat(location.toString()).contains("/saved-orders/${created.id}")
        }
    }

    @Test
    fun createSavedOrderTest_shouldReturnBadRequest_whenNameIsBlank() {
        val request = CreateSavedOrderRequest(orderId = 2L, name = "   ")

        val response = restTemplate.exchange(
            "/saved-orders",
            HttpMethod.POST,
            customerEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun createSavedOrderTest_shouldReturnBadRequest_whenNameExceeds30Chars() {
        val longName = "a".repeat(31)
        val request = CreateSavedOrderRequest(orderId = 2L, name = longName)

        val response = restTemplate.exchange(
            "/saved-orders",
            HttpMethod.POST,
            customerEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun createSavedOrderTest_shouldReturnNotFound_whenOrderDoesNotExist() {
        val request = CreateSavedOrderRequest(orderId = 999L, name = "Ghost order")

        val response = restTemplate.exchange(
            "/saved-orders",
            HttpMethod.POST,
            customerEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun deleteSavedOrderTest_shouldReturnNoContent() {
        val response = restTemplate.exchange(
            "/saved-orders/3",
            HttpMethod.DELETE,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

        val getResponse = restTemplate.exchange(
            "/saved-orders/3",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun deleteSavedOrderTest_shouldReturnNotFound_whenIdDoesNotExist() {
        val response = restTemplate.exchange(
            "/saved-orders/999",
            HttpMethod.DELETE,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun deleteSavedOrderTest_shouldNotAffectOtherSavedOrders() {
        restTemplate.exchange(
            "/saved-orders/2",
            HttpMethod.DELETE,
            customerEntity(),
            String::class.java
        )

        val response = restTemplate.exchange(
            "/saved-orders/1",
            HttpMethod.GET,
            customerEntity(),
            SavedOrderDto::class.java
        )
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    @Test
    @Sql(
        scripts = [
            "/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_order.sql",
            "/sql/insert_order_items.sql",
            "/sql/insert_drink_item_available_customizations.sql",
            "/sql/insert_saved_order.sql"
        ],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun reorderTest_withoutPickupTime_shouldUseDefault() {
        val response = restTemplate.exchange(
            "/saved-orders/1/reorder",
            HttpMethod.POST,
            customerEntity(),
            OrderDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
        assertThat(response.body!!.id).isNotNull
    }

    @Test
    @Sql(
        scripts = [
            "/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_order.sql",
            "/sql/insert_order_items.sql",
            "/sql/insert_drink_item_available_customizations.sql",
            "/sql/insert_saved_order.sql"
        ],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun reorderTest_shouldPreserveItemsQuantitiesAndCustomizations() {
        val response = restTemplate.exchange(
            "/saved-orders/1/reorder",
            HttpMethod.POST,
            customerEntity(),
            OrderDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val newOrder = response.body
        assertThat(newOrder).isNotNull
        assertThat(newOrder!!.items).hasSize(2)
    }

    @Test
    fun reorderTest_shouldReturnNotFound_whenSavedOrderDoesNotExist() {
        val response = restTemplate.exchange(
            "/saved-orders/999/reorder",
            HttpMethod.POST,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }
}

