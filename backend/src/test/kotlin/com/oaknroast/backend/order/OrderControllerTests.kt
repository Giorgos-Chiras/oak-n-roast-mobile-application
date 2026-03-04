package com.oaknroast.backend.order

import OrderDTO
import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.enums.OrderStatus
import com.oaknroast.backend.order.model.OrderItem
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
import org.springframework.test.context.jdbc.SqlMergeMode
import java.math.BigDecimal
import java.time.LocalDateTime

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Sql(
    scripts = [
        "/sql/clean.sql",
        "/sql/insert_customization_options.sql",
        "/sql/insert_menu_items.sql",
        "/sql/insert_order.sql",
        "/sql/insert_order_items.sql",
        "/sql/insert_order_item_customizations.sql",
        "/sql/insert_drink_item_available_customizations.sql",
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class OrderControllerTests() {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @BeforeEach
    fun contextLoads() {
    }


    //ORDER TESTS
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


    //ORDER ITEM TESTS

    @Test
    fun getOrderItemTest_shouldReturnItem (){
        val response = restTemplate.getForEntity("/orders/items/1",
            OrderItemDTO::class.java)

        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val item = response.body
        assertThat(item?.id).isEqualTo(1L)
        assertThat(item!!.quantity).isEqualTo(1)
        assertThat(item.menuItemName).isEqualTo("Freddo Cappuccino")
        assertThat(item.orderID).isEqualTo(1L)
        assertThat(item.note).isEqualTo("Extra shot")
    }

    @Test
    fun getAllOrderItems_shouldReturnList() {
        val response = restTemplate.getForEntity("/orders/items", List::class.java)
        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        assertThat(response?.body?.size).isEqualTo(12)
    }

    @Test
    fun getAllOrderItemsOfAnOrder_shouldReturnList() {
        val response = restTemplate.getForEntity("/orders/items?orderID=1", List::class.java)
        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        assertThat(response?.body?.size).isEqualTo(2)
    }

    @Test
    fun getOrderItem_whenItDoesntExist_shouldReturnNotFound(){
        val response = restTemplate.getForEntity("/orders/items/999",
            String::class.java)

        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)

    }

    @Test
    fun getOrderItem_whenOrderDoesntExist_shouldReturnNotFound(){
        val response = restTemplate.getForEntity("/orders/items?orderID=999",
            String::class.java)

        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)

    }
    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_order.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createOrderItemTest_shouldCreateOrderItem(){
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            orderID = 1L,
            quantity = 2,
            customizations = listOf(),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            OrderItemDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)

        val item = response.body
        assertThat(item?.id).isNotNull
        assertThat(item?.quantity).isEqualTo(2)
        assertThat(item?.menuItemName).isEqualTo("Fresh Orange Juice")
        assertThat(item?.orderID).isEqualTo(1L)
        assertThat(item?.customizations).isEmpty()
        assertThat(item?.note).isEqualTo("Less Ice")

        val getItem = restTemplate.getForEntity("/orders/items/${item?.id}", OrderItemDTO::class.java)
        assertThat(getItem.statusCode).isEqualTo(HttpStatus.OK)
        var getBody = getItem.body
        assertThat(getBody?.id).isNotNull
        assertThat(getBody?.quantity).isEqualTo(2)
        assertThat(getBody?.menuItemName).isEqualTo("Fresh Orange Juice")
        assertThat(getBody?.orderID).isEqualTo(1L)
        assertThat(getBody?.customizations).isEmpty()
        assertThat(getBody?.note).isEqualTo("Less Ice")
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_order.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createOrderItemWithCustomizationsTest_shouldCreateOrderItem(){
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            orderID = 1L,
            quantity = 2,
            customizations = listOf(10L),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            OrderItemDTO::class.java
        )

        println(response.body)

        assertEquals(HttpStatus.CREATED, response.statusCode)

        val item = response.body
        assertThat(item?.id).isNotNull
        assertThat(item?.quantity).isEqualTo(2)
        assertThat(item?.menuItemName).isEqualTo("Fresh Orange Juice")
        assertThat(item?.orderID).isEqualTo(1L)
        assertThat(item?.note).isEqualTo("Less Ice")

        val getItem = restTemplate.getForEntity("/orders/items/${item?.id}", OrderItemDTO::class.java)
        assertThat(getItem.statusCode).isEqualTo(HttpStatus.OK)
        var getBody = getItem.body
        assertThat(getBody?.id).isNotNull
        assertThat(getBody?.quantity).isEqualTo(2)
        assertThat(getBody?.menuItemName).isEqualTo("Fresh Orange Juice")
        assertThat(getBody?.orderID).isEqualTo(1L)
        assertThat(getBody?.customizations).isEqualTo(listOf("Stevia"))
        assertThat(getBody?.note).isEqualTo("Less Ice")
    }


    @Test
    fun createOrderItemWithCustomizationsTest_whenCustomizationIsInactive_shouldBeBadRequest() {
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            orderID = 1L,
            quantity = 2,
            customizations = listOf(8L),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }




    @Test
    fun createOrderItemTest_whenMenuItemDoesntExist_shouldBeNotFound(){
        val createDTO = OrderItemCreateDTO(
            menuItemId = 99L,
            orderID = 1L,
            quantity = 2,
            customizations = listOf(),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun createOrderItemTest_whenOrderDoesntExist_shouldBeNotFound(){
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            orderID = 99L,
            quantity = 2,
            customizations = listOf(),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun createOrderItemTest_whenNegativeQuantity_shouldBeBadRequest(){
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            orderID = 1L,
            quantity =-10,
            customizations = listOf(),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }


    @Test
    fun createOrderItemTest_whenCustomisationsDoesntExist_shouldBeNotFound(){
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            orderID = 1L,
            quantity =1,
            customizations = listOf(99L),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    //TODO: Change Order Item DTO
    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_order.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createOrderItemTest_whenMenuItemHasCustomisations_shouldBeBadRequest(){
        //ONLY DRINK ITEMS ARE ALLOWED TO HAVE CUSTOMISATIONS
        val createDTO = OrderItemCreateDTO(
            menuItemId = 17L,
            orderID = 1L,
            quantity =1,
            customizations = listOf(1L),
            note = ""
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_order.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createOrderItemTest_whenItemHasInvalidCustomisations_shouldBeBadRequest(){
        //ONLY DRINK ITEMS ARE ALLOWED TO HAVE CUSTOMISATIONS
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            orderID = 1L,
            quantity = 1,
            customizations = listOf(1L),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

}

