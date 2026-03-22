package com.oaknroast.backend.order

import OrderDTO
import com.oaknroast.backend.notification.service.NotificationService
import com.oaknroast.backend.order.DTO.OrderCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.enums.OrderStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyMap
import org.mockito.ArgumentMatchers.anyString
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.context.jdbc.SqlMergeMode
import java.time.Duration
import java.time.LocalDateTime
import org.mockito.kotlin.*
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.context.ActiveProfiles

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
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class OrderControllerTests() {

    @MockBean
    private lateinit var notificationService: NotificationService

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
        assertThat(order?.finalAmount).isEqualByComparingTo("8.90")
        assertThat(order?.orderStatus).isEqualTo("COMPLETED")
        assertThat(order?.userId).isEqualTo(1L)
        assertThat(order?.createdAt).isEqualTo(LocalDateTime.of(2025, 2, 26, 8, 15, 0))
        assertThat(order?.pickupTime).isEqualTo(LocalDateTime.of(2025, 2, 26, 8, 30, 0))


    }

    @Test
    fun shouldGetAllOrdersTest(){
        val response= restTemplate.getForEntity("/orders", List::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull()
        assertThat(response.body?.size).isEqualTo(5)
    }

    @Test
    fun shouldGetAllUserOrdersTest(){
        val response= restTemplate.getForEntity("/orders?userId=1", List::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull()
        assertThat(response.body?.size).isEqualTo(2)
    }

    @Test
    fun shouldReturnEmptyListWhenUserHasNoOrders() {
        val response = restTemplate.getForEntity("/orders?userId=999", List::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull()
        assertThat(response.body).isEmpty()
    }


    @Test
    fun shouldNotGetOrderTest() {
        val response = restTemplate.getForEntity("/orders/999", String::class.java)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun shouldCreateOrderTest() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 1L,
                    quantity = 2,
                    customizations = listOf(11L),
                    note = "Extra sweet"
                ),
                OrderItemCreateDTO(
                    menuItemId = 2L,
                    quantity = 1,
                    customizations = emptyList()
                )
            )
        )

        val response: ResponseEntity<OrderDTO> = restTemplate.postForEntity(
            "/orders",
            orderDTO,
            OrderDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)

        val createdOrder: OrderDTO? = response.body
        assertThat(createdOrder).isNotNull
        assertThat(createdOrder?.id).isNotNull
        assertThat(createdOrder?.items?.size).isEqualTo(2)

        val expectedTotal = "10.30"
        assertThat(createdOrder?.finalAmount).isEqualByComparingTo(expectedTotal)

        assertThat(createdOrder?.orderStatus).isEqualTo("PENDING")
        val expectedPickup = LocalDateTime.now().plusMinutes(20)
        val actualPickup = createdOrder?.pickupTime

        val diff = Duration.between(expectedPickup, actualPickup).abs()
        assertThat(diff.toMinutes()).isLessThanOrEqualTo(1)

    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun shouldCreateOrder_withMenuItems_Test() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 19L,
                    quantity = 2,
                    customizations = emptyList(),
                ),
                OrderItemCreateDTO(
                    menuItemId = 2L,
                    quantity = 1,
                    customizations = emptyList()
                )
            )
        )

        val response: ResponseEntity<OrderDTO> = restTemplate.postForEntity(
            "/orders",
            orderDTO,
            OrderDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)

        val createdOrder: OrderDTO? = response.body
        assertThat(createdOrder).isNotNull
        assertThat(createdOrder?.id).isNotNull
        assertThat(createdOrder?.items?.size).isEqualTo(2)

        var expectedTotal = "12.00"
        assertThat(createdOrder?.finalAmount).isEqualByComparingTo(expectedTotal)

        assertThat(createdOrder?.orderStatus).isEqualTo("PENDING")
        val expectedPickup = LocalDateTime.now().plusMinutes(20)
        val actualPickup = createdOrder?.pickupTime

        val diff = Duration.between(expectedPickup, actualPickup).abs()
        assertThat(diff.toMinutes()).isLessThanOrEqualTo(1)

    }

    @Test
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun orderPlacedShouldTriggerNotifications() {

        val orderCreateDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 19L,
                    quantity = 2,
                    customizations = emptyList(),
                ),
                OrderItemCreateDTO(
                    menuItemId = 2L,
                    quantity = 1,
                    customizations = emptyList()
                )
            )
        )

        val orderResponse = restTemplate.postForEntity(
            "/orders?userId=1",
            orderCreateDTO,
            String::class.java
        )

        assertThat(orderResponse.statusCode).isEqualTo(HttpStatus.CREATED)

        verify(notificationService, timeout(1000).times(1)).sendToStaff(
            title = any(),
            body = any(),
            data = any()
        )
    }

    @Test
    fun shouldReturn400WhenCreatingOrderWithNonExistentMenuItem() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 999L,
                    quantity = 1,
                    customizations = emptyList()
                )
            )
        )

        val response = restTemplate.postForEntity("/orders", orderDTO, String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldReturn400WhenCreatingOrderWithInactiveMenuItem() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 18L,
                    quantity = 1,
                    customizations = emptyList()
                )
            )
        )

        val response = restTemplate.postForEntity("/orders", orderDTO, String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun shouldReturn400WhenCreatingOrderWithNonExistenCustomization() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 1L,
                    quantity = 1,
                    customizations = listOf(999L)
                )
            )
        )

        val response = restTemplate.postForEntity("/orders", orderDTO, String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldReturn400WhenCreatingOrderWithInactiveCustomization() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 1L,
                    quantity = 1,
                    customizations = listOf(8L)
                )
            )
        )

        val response = restTemplate.postForEntity("/orders", orderDTO, String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun shouldReturn400WhenCreatingOrderWithWrongCustomization() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 1L,
                    quantity = 1,
                    customizations = listOf(5L)
                )
            )
        )

        val response = restTemplate.postForEntity("/orders", orderDTO, String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun shouldReturn400WhenCreatingOrderWithMenuItemWithCustomization() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(20),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 18L,
                    quantity = 1,
                    customizations = listOf(1L)
                )
            )
        )

        val response = restTemplate.postForEntity("/orders", orderDTO, String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    @Disabled
    fun shouldReturn400WhenPickupTimeTooFarInFuture() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(90),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 1L,
                    quantity = 1,
                    customizations = emptyList()
                )
            )
        )

        val response = restTemplate.postForEntity("/orders", orderDTO, String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    @Disabled
    fun shouldReturn400WhenPickupTimeLessThan10Minutes() {
        val orderDTO = OrderCreateDTO(
            pickupTime = LocalDateTime.now().plusMinutes(5),
            items = listOf(
                OrderItemCreateDTO(
                    menuItemId = 1L,
                    quantity = 1,
                    customizations = emptyList()
                )
            )
        )

        val response = restTemplate.postForEntity("/orders", orderDTO, String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun changeOrderStatusTest(){
        val orderId = 1L
        val newStatus = "COMPLETED"

        val response = restTemplate.exchange(
            "/orders/$orderId/$newStatus",
            HttpMethod.PUT,
            null,
            OrderDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val updatedOrder = response.body
        assertThat(updatedOrder).isNotNull
        assertThat(updatedOrder?.id).isEqualTo(orderId)
        assertThat(updatedOrder?.orderStatus).isEqualTo("COMPLETED")
    }

    @Test
    fun orderStatusChangedShouldTriggerNotifications() {
        val orderId = 1L
        val newStatus = "COMPLETED"

        val response = restTemplate.exchange(
            "/orders/$orderId/$newStatus",
            HttpMethod.PUT,
            null,
            OrderDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        verify(notificationService, timeout(1000).times(1)).sendToUser(
            eq(1L),
            anyString(),
            anyString(),
            anyMap()
        )

        verify(notificationService, timeout(1000).times(1)).sendToStaff(
            anyString(),
            anyString(),
            anyMap()
        )
    }

    @Test
    fun shouldReturn404WhenOrderNotFoundForStatusUpdate() {
        val orderId = 999L
        val newStatus = "COMPLETED"

        val response = restTemplate.exchange(
            "/orders/$orderId/$newStatus",
            HttpMethod.PUT,
            null,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldReturn400WhenInvalidOrderStatus() {
        val orderId = 1L
        val invalidStatus = "INVALID_STATUS"

        val response = restTemplate.exchange(
            "/orders/$orderId/$invalidStatus",
            HttpMethod.PUT,
            null,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }



    //ORDER ITEM TESTS

    @Test
    fun getOrderItemTest_shouldReturnItem() {
        val response = restTemplate.getForEntity(
            "/orders/items/1",
            OrderItemDTO::class.java
        )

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
    fun getOrderItem_whenItDoesntExist_shouldReturnNotFound() {
        val response = restTemplate.getForEntity(
            "/orders/items/999",
            String::class.java
        )

        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)

    }

    @Test
    fun getOrderItem_whenOrderDoesntExist_shouldReturnNotFound() {
        val response = restTemplate.getForEntity(
            "/orders/items?orderID=999",
            String::class.java
        )

        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)

    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_users.sql",

            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_order.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createOrderItemTest_shouldCreateOrderItem() {
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            quantity = 2,
            customizations = listOf(),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/admin/orders/items",
            createDTO,
            OrderItemDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)

        val item = response.body
        assertThat(item?.id).isNotNull
        assertThat(item?.quantity).isEqualTo(2)
        assertThat(item?.menuItemName).isEqualTo("Fresh Orange Juice")
        assertThat(item?.customizations).isEmpty()
        assertThat(item?.note).isEqualTo("Less Ice")

        val getItem = restTemplate.getForEntity("/orders/items/${item?.id}", OrderItemDTO::class.java)
        assertThat(getItem.statusCode).isEqualTo(HttpStatus.OK)
        var getBody = getItem.body
        assertThat(getBody?.id).isNotNull
        assertThat(getBody?.quantity).isEqualTo(2)
        assertThat(getBody?.menuItemName).isEqualTo("Fresh Orange Juice")
        assertThat(getBody?.customizations).isEmpty()
        assertThat(getBody?.note).isEqualTo("Less Ice")
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_order.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createOrderItemWithCustomizationsTest_shouldCreateOrderItem() {
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            quantity = 2,
            customizations = listOf(10L),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/admin/orders/items",
            createDTO,
            OrderItemDTO::class.java
        )

        println(response.body)

        assertEquals(HttpStatus.CREATED, response.statusCode)

        val item = response.body
        assertThat(item?.id).isNotNull
        assertThat(item?.quantity).isEqualTo(2)
        assertThat(item?.menuItemName).isEqualTo("Fresh Orange Juice")
        assertThat(item?.note).isEqualTo("Less Ice")

        val getItem = restTemplate.getForEntity("/orders/items/${item?.id}", OrderItemDTO::class.java)
        assertThat(getItem.statusCode).isEqualTo(HttpStatus.OK)
        var getBody = getItem.body
        assertThat(getBody?.id).isNotNull
        assertThat(getBody?.quantity).isEqualTo(2)
        assertThat(getBody?.menuItemName).isEqualTo("Fresh Orange Juice")
        assertThat(getBody?.orderID).isEqualTo(null)
        assertThat(getBody?.customizations).isEqualTo(listOf("Stevia"))
        assertThat(getBody?.note).isEqualTo("Less Ice")
    }


    @Test
    fun createOrderItemWithCustomizationsTest_whenCustomizationIsInactive_shouldBeBadRequest() {
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            quantity = 2,
            customizations = listOf(8L),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/admin/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }


    @Test
    fun createOrderItemTest_whenMenuItemDoesntExist_shouldBeNotFound() {
        val createDTO = OrderItemCreateDTO(
            menuItemId = 99L,
            quantity = 2,
            customizations = listOf(),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/admin/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }


    @Test
    fun createOrderItemTest_whenNegativeQuantity_shouldBeBadRequest() {
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            quantity = -10,
            customizations = listOf(),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/admin/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }


    @Test
    fun createOrderItemTest_whenCustomisationsDoesntExist_shouldBeNotFound() {
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            quantity = 1,
            customizations = listOf(99L),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/admin/orders/items",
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
            "/sql/insert_users.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_order.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createOrderItemTest_whenMenuItemHasCustomisations_shouldBeBadRequest() {
        //ONLY DRINK ITEMS ARE ALLOWED TO HAVE CUSTOMISATIONS
        val createDTO = OrderItemCreateDTO(
            menuItemId = 17L,
            quantity = 1,
            customizations = listOf(1L),
            note = ""
        )

        val response = restTemplate.postForEntity(
            "/admin/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_order.sql",
            "/sql/insert_drink_item_available_customizations.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createOrderItemTest_whenItemHasInvalidCustomisations_shouldBeBadRequest() {
        //ONLY DRINK ITEMS ARE ALLOWED TO HAVE CUSTOMISATIONS
        val createDTO = OrderItemCreateDTO(
            menuItemId = 1L,
            quantity = 1,
            customizations = listOf(1L),
            note = "Less Ice"
        )

        val response = restTemplate.postForEntity(
            "/admin/orders/items",
            createDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

}

