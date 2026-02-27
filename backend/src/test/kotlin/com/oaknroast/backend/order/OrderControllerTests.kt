package com.oaknroast.backend.order

import OrderDTO
import com.oaknroast.backend.order.enums.OrderStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.jdbc.Sql
import java.time.LocalDateTime

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(
    scripts = [
        "/sql/insert_customization_options.sql",
        "/sql/insert_menu_items.sql",
        "/sql/insert_order.sql",
        "/sql/insert_order_items.sql",
        "/sql/insert_order_item_customizations.sql",
        "/sql/insert_drink_item_available_customizations.sql",
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS
)
class OrderControllerTests() {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @BeforeEach
    fun contextLoads() {
    }

    @Test
    fun shouldGetOrderTest() {
        val response: ResponseEntity<OrderDTO> = restTemplate.getForEntity("/orders/1", OrderDTO::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val order: OrderDTO? = response.body

        assertThat(order).isNotNull()
        assertThat(order?.id).isEqualTo(1L)
        assertThat(order?.totalAmount).isEqualByComparingTo("8.90")
        assertThat(order?.finalAmount).isEqualByComparingTo("8.90")
        assertThat(order?.orderStatus).isEqualTo(OrderStatus.COMPLETED)
        assertThat(order?.createdAt).isEqualTo(LocalDateTime.of(2025, 2, 26, 8, 15, 0))
        assertThat(order?.pickupTime).isEqualTo(LocalDateTime.of(2025, 2, 26, 8, 30, 0))


    }

    @Test
    fun shouldNotGetOrderTest() {
        val response = restTemplate.getForEntity("/orders/999", String::class.java)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }
}

