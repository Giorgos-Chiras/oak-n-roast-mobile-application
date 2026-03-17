package com.oaknroast.backend.MenuItem

import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.DTO.MenuItemUpdateDTO
import com.oaknroast.backend.menu.repository.MenuItemRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.context.jdbc.SqlMergeMode
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import java.math.BigDecimal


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
class MenuItemControllerTests {


    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    //GET TESTS
    @Test
    fun testDataInserted() {
        val count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM menu_items WHERE id = 1", Int::class.java)
        if (count != null) {
            assertThat(count).isEqualTo(1)

        }
        val row = jdbcTemplate.queryForMap("SELECT * FROM menu_items WHERE id = 1")
        assertThat(row["dtype"]).isEqualTo("DRINK_ITEM")
        assertThat(row["name"]).isEqualTo("Fresh Orange Juice")
        assertThat(row["description"]).isEqualTo("Freshly squeezed Cypriot oranges")
        assertThat(row["category"]).isEqualTo("COLD_BEVERAGE")
    }


    @Test
    fun shouldGetMenuItemById() {
        val response = restTemplate.getForEntity("/menu-items/18", MenuItemDTO::class.java)
        assertEquals(HttpStatus.OK, response.statusCode)

        val item = response.body

        assertThat(item!!).isNotNull


        assertThat(item.type).isEqualTo("MENU_ITEM")
        assertThat(item.basePrice).isEqualByComparingTo("2.80")
        assertThat(item.category).isEqualTo("PASTRY")
        assertThat(item.description).isEqualTo("Spinach and feta pie")
        assertThat(item.name).isEqualTo("Spanakopita")

    }

    @Test
    fun shouldGetDrinkItem() {
        val response = restTemplate.getForEntity("/menu-items/1", MenuItemDTO::class.java)
        assertEquals(HttpStatus.OK, response.statusCode)

        val item = response.body

        assertThat(item!!.id).isEqualTo(1L)
        assertThat(item.type).isEqualTo("DRINK_ITEM")
        assertThat(item.basePrice).isEqualByComparingTo("3.50")
        assertThat(item.category).isEqualTo("COLD_BEVERAGE")
        assertThat(item.description).isEqualTo("Freshly squeezed Cypriot oranges")
        assertThat(item.name).isEqualTo("Fresh Orange Juice")

        assertThat(item.customization.size).isEqualTo(2)
        assertThat(item.customization).contains("SUGAR")
        assertThat(item.customization).contains("OTHER_SWEETENERS")

    }

    @Test
    fun shouldGetAllMenuItems() {
        val response=restTemplate.getForEntity("/admin/menu-items", List::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response).isNotNull()

        assertThat(response.body.size).isEqualTo(23)
    }

    @Test
    fun shouldNotGetItemsInvalidCategory() {
        val response=restTemplate.getForEntity("/admin/menu-items?category=random", String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)

    }

    @Test
    fun shouldGetAllColdCoffeeMenuItems() {
        val response=restTemplate.getForEntity("/admin/menu-items?category=cold_coffee", MutableList::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response).isNotNull()

        assertThat(response.body.size).isEqualTo(4)
    }


    @Test
    fun shouldNotGetMenuItem() {
        val response = restTemplate.getForEntity("/menu-items/999", String::class.java)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun shouldGetAllActiveMenuItems() {
        val response = restTemplate.getForEntity("/menu-items/active", Array<MenuItemDTO>::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val items = response.body!!
        assertThat(items).isNotEmpty

        assertThat(items.all { it.activeStatus }).isTrue()

         assertThat(items.size).isEqualTo(20)
    }

    @Test
    fun shouldGetActiveMenuItemsByCategory() {
        val category = "COLD_BEVERAGE"
        val response = restTemplate.getForEntity("/menu-items/active?category=$category", Array<MenuItemDTO>::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val items = response.body!!
        assertThat(items).isNotEmpty

        assertThat(items.all { it.activeStatus }).isTrue()
        assertThat(items.all { it.category.equals(category, ignoreCase = true) }).isTrue()
    }

    //CREATE TESTS
    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )

    fun createDrinkItemTest() {


        val createDTO = MenuItemCreateDTO(
            name = "Test Cappuccino",
            description = "Test Description",
            basePrice = BigDecimal("4.20"),
            category = "HOT_BEVERAGE",
            type = "DRINK_ITEM",
            customization = listOf("SUGAR", "OTHER_SWEETENERS", "SYRUP")
        )

        val headers = HttpHeaders()
        headers.contentType = MediaType.MULTIPART_FORM_DATA

        val bodyMap = LinkedMultiValueMap<String, Any>()

        val menuItemHeaders = HttpHeaders()
        menuItemHeaders.contentType = MediaType.APPLICATION_JSON

        val menuItemPart = HttpEntity(createDTO, menuItemHeaders)

        bodyMap.add("menuItem", menuItemPart)

        val requestEntity = HttpEntity(bodyMap, headers)

        val response = restTemplate.postForEntity(
            "/admin/menu-items",
            requestEntity,
            MenuItemDTO::class.java
        )


        assertEquals(HttpStatus.CREATED, response.statusCode)

        val body = response.body

        assertThat(body).isNotNull
        assertThat(body!!.id).isEqualTo(1L)
        assertThat(body.name).isEqualTo("Test Cappuccino")
        assertThat(body.description).isEqualTo("Test Description")
        assertThat(body.basePrice).isEqualByComparingTo("4.20")
        assertThat(body.category).isEqualTo("HOT_BEVERAGE")
        assertThat(body.type).isEqualTo("DRINK_ITEM")

        assertThat(body.customization.size).isEqualTo(3)
        assertThat(body.customization).contains("SUGAR")
        assertThat(body.customization).contains("OTHER_SWEETENERS")
        assertThat(body.customization).contains("SYRUP")

    }


    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createStandardMenuItemTest() {
        val standardItemDTO = MenuItemCreateDTO(
            name = "Butter Croissant",
            description = "Flaky French butter pastry",
            basePrice = BigDecimal("2.50"),
            category = "PASTRY",
            type = "MENU_ITEM",
            customization = emptyList()
        )

        val response = restTemplate.postForEntity(
            "/admin/menu-items",
            createMultipartRequest(standardItemDTO),
            MenuItemDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        val body = response.body!!

        assertThat(body.id).isNotNull()
        assertThat(body.name).isEqualTo("Butter Croissant")
        assertThat(body.type).isEqualTo("MENU_ITEM")
        assertThat(body.customization).isEmpty()

        val row = jdbcTemplate.queryForMap("SELECT * FROM menu_items WHERE name = 'Butter Croissant'")
        assertThat(row["dtype"]).isEqualTo("MENU_ITEM")

        val joinTableCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM drink_item_available_customizations WHERE drink_item_id = ?",
            Int::class.java,
            body.id
        )
        assertThat(joinTableCount).isEqualTo(0)
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun shouldReturnBadRequestForInvalidData() {
        val negativePriceDTO = MenuItemCreateDTO(
            name = "Free Coffee",
            description = "Should fail",
            basePrice = BigDecimal("-1.00"),
            category = "HOT_COFFEE",
            type = "DRINK_ITEM",
            customization = emptyList()
        )
        val resp1 = restTemplate.postForEntity("/admin/menu-items", createMultipartRequest(negativePriceDTO), String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp1.statusCode)

        val invalidCategoryDTO = MenuItemCreateDTO(
            name = "Category",
            description = "Should fail",
            basePrice = BigDecimal("1.00"),
            category = "RANDOM",
            type = "DRINK_ITEM",
            customization = emptyList()
        )
        val resp3 = restTemplate.postForEntity("/admin/menu-items", createMultipartRequest(invalidCategoryDTO), String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp3.statusCode)

        val randomType = MenuItemCreateDTO(
            name = "Freddo",
            description = "Should fail",
            basePrice = BigDecimal("1.00"),
            category = "COLD_COFFEE",
            type = "FREDDO_ESPRESSO",
            customization = emptyList()
        )
        val resp4 = restTemplate.postForEntity("/admin/menu-items", createMultipartRequest(randomType), String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp4.statusCode)

        val illegalCustomizationDTO = MenuItemCreateDTO(
            name = "Croissant with Sugar",
            description = "Pastry shouldn't have sugar options",
            basePrice = BigDecimal("2.50"),
            category = "PASTRY",
            type = "MENU_ITEM",
            customization = listOf("SUGAR")
        )
        val resp5 = restTemplate.postForEntity("/admin/menu-items", createMultipartRequest(illegalCustomizationDTO), String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp5.statusCode)
    }

    @Test
    fun addDrinkItemWithDuplicateCustomizations() {
        val menuItem = MenuItemCreateDTO(
            name = "Coffee",
            description = "Should fail",
            basePrice = BigDecimal("1.00"),
            category = "HOT_COFFEE",
            type = "DRINK_ITEM",
            customization = listOf("SUGAR", "SUGAR")
        )
        val response = restTemplate.postForEntity("/admin/menu-items", createMultipartRequest(menuItem), String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }



    // UPDATE TESTS
    @Test
    fun shouldUpdateMenuItem() {
        val updateDTO = MenuItemUpdateDTO(
            name = "Updated Orange Juice",
            description = "Updated Freshly squeezed Cypriot oranges",
            category = "COLD_BEVERAGE",
            basePrice = BigDecimal("4.00"),
            imagePath = null

            )

        val requestEntity = HttpEntity(updateDTO)
        val response = restTemplate.exchange(
            "/admin/menu-items/1",
            HttpMethod.PUT,
            requestEntity,
            MenuItemDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val updatedItem = response.body

        assertThat(updatedItem!!.id).isEqualTo(1L)
        assertThat(updatedItem.name).isEqualTo("Updated Orange Juice")
        assertThat(updatedItem.description).isEqualTo("Updated Freshly squeezed Cypriot oranges")
        assertThat(updatedItem.category).isEqualTo("COLD_BEVERAGE")
        assertThat(updatedItem.basePrice).isEqualByComparingTo("4.00")

        assertThat(updatedItem.type).isEqualTo("DRINK_ITEM")

        assertThat(updatedItem.customization.size).isEqualTo(2)

    }

    @Test
    fun shouldKeepMenuItemUnchangedWhenAllFieldsNull() {
        val updateDTO = MenuItemUpdateDTO(
            name = null,
            description = null,
            category = null,
            basePrice = null,
            imagePath = null
        )

        val requestEntity = HttpEntity(updateDTO)
        val response = restTemplate.exchange(
            "/admin/menu-items/1",
            HttpMethod.PUT,
            requestEntity,
            MenuItemDTO::class.java
        )

        println("Status Code " + response.statusCode)
        println("Body: "+ response.body)

        assertEquals(HttpStatus.OK, response.statusCode)
        val updatedItem = response.body

        assertThat(updatedItem!!.id).isEqualTo(1L)
        assertThat(updatedItem.name).isEqualTo("Fresh Orange Juice")
        assertThat(updatedItem.description).isEqualTo("Freshly squeezed Cypriot oranges")
        assertThat(updatedItem.category).isEqualTo("COLD_BEVERAGE")
        assertThat(updatedItem.basePrice).isEqualByComparingTo("3.50")
        assertThat(updatedItem.type).isEqualTo("DRINK_ITEM")
        assertThat(updatedItem.customization.size).isEqualTo(2)
        assertThat(updatedItem.customization).contains("SUGAR")
        assertThat(updatedItem.customization).contains("OTHER_SWEETENERS")
    }

    @Test
    fun shouldReturnBadRequestForEmptyName() {
        val emptyNameDTO = MenuItemUpdateDTO(
            name = "",
            description = "Some description",
            category = "COLD_BEVERAGE",
            basePrice = BigDecimal("3.50"),
            imagePath = null

        )

        val requestEntity = HttpEntity(emptyNameDTO)
        val response = restTemplate.exchange(
            "/admin/menu-items/1",
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)

        val itemResponse = restTemplate.getForEntity("/menu-items/1", MenuItemDTO::class.java)
        val item = itemResponse.body
        assertThat(item!!.id).isEqualTo(1L)
        assertThat(item.type).isEqualTo("DRINK_ITEM")
        assertThat(item.basePrice).isEqualByComparingTo("3.50")
        assertThat(item.category).isEqualTo("COLD_BEVERAGE")
        assertThat(item.description).isEqualTo("Freshly squeezed Cypriot oranges")
        assertThat(item.name).isEqualTo("Fresh Orange Juice")
    }

    @Test
    fun shouldReturnBadRequestForNegativePrice() {
        val negativePriceDTO = MenuItemUpdateDTO(
            name = "Orange Juice",
            description = "Some description",
            category = "COLD_BEVERAGE",
            basePrice = BigDecimal("-5.00"),
            imagePath = null

        )

        val requestEntity = HttpEntity(negativePriceDTO)
        val response = restTemplate.exchange(
            "/admin/menu-items/1",
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)

        val itemResponse = restTemplate.getForEntity("/menu-items/1", MenuItemDTO::class.java)
        val item = itemResponse.body
        assertThat(item!!.id).isEqualTo(1L)
        assertThat(item.type).isEqualTo("DRINK_ITEM")
        assertThat(item.basePrice).isEqualByComparingTo("3.50")
        assertThat(item.category).isEqualTo("COLD_BEVERAGE")
        assertThat(item.description).isEqualTo("Freshly squeezed Cypriot oranges")
        assertThat(item.name).isEqualTo("Fresh Orange Juice")
    }

    @Test
    fun shouldReturnBadRequestForInvalidCategory() {
        val invalidCategoryDTO = MenuItemUpdateDTO(
            name = "Orange Juice",
            description = "Description",
            category = "RANDOM_CATEGORY",
            basePrice = BigDecimal("3.50"),
            imagePath = null

        )

        val requestEntity = HttpEntity(invalidCategoryDTO)
        val response = this.restTemplate.exchange(
            "/admin/menu-items/1",
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)

        val itemResponse = restTemplate.getForEntity("/menu-items/1", MenuItemDTO::class.java)
        val item = itemResponse.body
        assertThat(item!!.id).isEqualTo(1L)
        assertThat(item.type).isEqualTo("DRINK_ITEM")
        assertThat(item.basePrice).isEqualByComparingTo("3.50")
        assertThat(item.category).isEqualTo("COLD_BEVERAGE")
        assertThat(item.description).isEqualTo("Freshly squeezed Cypriot oranges")
        assertThat(item.name).isEqualTo("Fresh Orange Juice")
    }

    @Test
    fun shouldReturnNotFoundForUpdateNonExistentMenuitem() {
        val invalidCategoryDTO = MenuItemUpdateDTO(
            name = "Orange Juice",
            description = "Description",
            category = "COLD_BEVERAGE",
            basePrice = BigDecimal("3.50"),
            imagePath = null

        )

        val requestEntity = HttpEntity(invalidCategoryDTO)
        val response = this.restTemplate.exchange(
            "/admin/menu-items/999",
            HttpMethod.PUT,
            requestEntity,
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    //DELETE
    @Test
    fun shouldDeleteItemTest(){
        val response = restTemplate.exchange(
            "/admin/menu-items/17",
            HttpMethod.DELETE,
            null,
            Void::class.java
        )

        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

        val getResponse = restTemplate.getForEntity("/menu-items/17", String::class.java)
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldNotDeleteItemPartOfOrderTest() {
        val response = restTemplate.exchange(
            "/admin/menu-items/1",
            HttpMethod.DELETE,
            null,
            Void::class.java
        )

        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR)

        val getResponse = restTemplate.getForEntity("/menu-items/1", String::class.java)
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.OK)
    }

    // Test for deleting non-existent item (unchanged)
    @Test
    fun shouldNotDeleteItemThatDoesntExistTest() {
        val response = restTemplate.exchange(
            "/admin/menu-items/999",
            HttpMethod.DELETE,
            null,
            Void::class.java
        )

        assertThat(response).isNotNull
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldToggleActiveStatus() {
        val beforeResponse = restTemplate.getForEntity("/menu-items/1", MenuItemDTO::class.java)
        val originalStatus = beforeResponse.body!!.activeStatus

        val toggleResponse = restTemplate.exchange(
            "/menu-items/1/active",
            HttpMethod.PUT,
            null,
            MenuItemDTO::class.java
        )

        assertThat(toggleResponse.statusCode).isEqualTo(HttpStatus.OK)
        val toggledItem = toggleResponse.body!!
        assertThat(toggledItem.activeStatus).isEqualTo(!originalStatus)

        val restoreResponse = restTemplate.exchange(
            "/admin/menu-items/1/active",
            HttpMethod.PUT,
            null,
            MenuItemDTO::class.java
        )

        assertThat(restoreResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(restoreResponse.body!!.activeStatus).isEqualTo(originalStatus)
    }


    //CUSTOMIZATIONS
    @Test
    fun addCustomizationToItemTest() {

        val response = restTemplate.exchange(
            "/admin/menu-items/1/customization/add/SYRUP",
            HttpMethod.PUT,
            null,
            MenuItemDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val item = response.body
        assertThat(item).isNotNull
        assertThat(item!!.customization.size).isEqualTo(3)
        assertThat(item.customization).contains("SUGAR")
        assertThat(item.customization).contains("OTHER_SWEETENERS")
        assertThat(item.customization).contains("SYRUP")

        assertThat(item.id).isEqualTo(1L)
        assertThat(item.type).isEqualTo("DRINK_ITEM")
        assertThat(item.basePrice).isEqualByComparingTo("3.50")
        assertThat(item.category).isEqualTo("COLD_BEVERAGE")
        assertThat(item.description).isEqualTo("Freshly squeezed Cypriot oranges")
        assertThat(item.name).isEqualTo("Fresh Orange Juice")
    }

    @Test
    fun addCustomizationThatDoesntExistToItemTest() {

        val response = restTemplate.exchange(
            "/admin/menu-items/1/customization/add/random",
            HttpMethod.PUT,
            null,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)

    }

    @Test
    fun addDuplicateCustomizationToItemTest() {

        val response = restTemplate.exchange(
            "/admin/menu-items/1/customization/add/sugar",
            HttpMethod.PUT,
            null,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }


    @Test
    fun removeCustomizationFromItemTest() {


        val response = restTemplate.exchange(
            "/admin/menu-items/1/customization/remove/sugar",
            HttpMethod.PUT,
            null,
            MenuItemDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val item = response.body
        assertThat(item).isNotNull
        assertThat(item!!.customization.size).isEqualTo(1)
        assertThat(item.customization).contains("OTHER_SWEETENERS")

        assertThat(item.id).isEqualTo(1L)
        assertThat(item.type).isEqualTo("DRINK_ITEM")
        assertThat(item.basePrice).isEqualByComparingTo("3.50")
        assertThat(item.category).isEqualTo("COLD_BEVERAGE")
        assertThat(item.description).isEqualTo("Freshly squeezed Cypriot oranges")
        assertThat(item.name).isEqualTo("Fresh Orange Juice")
    }

    @Test
    fun removeCustomizationThatItemDoesntHaveTest() {

        val response = restTemplate.exchange(
            "/admin/menu-items/1/customization/remove/syrup",
            HttpMethod.PUT,
            null,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)

    }

    @Test
    fun removeCustomizationFromMenuItemTest() {

        val response = restTemplate.exchange(
            "/admin/menu-items/18/customization/remove/syrup",
            HttpMethod.PUT,
            null,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)

    }


    @Test
    fun removeCustomizationThatDoesntExistToItemTest() {

        val response = restTemplate.exchange(
            "/admin/menu-items/1/customization/remove/random",
            HttpMethod.PUT,
            null,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)

    }

    private fun <T> createMultipartRequest(dto: T): HttpEntity<MultiValueMap<String, Any>> {
        val headers = HttpHeaders()
        headers.contentType = MediaType.MULTIPART_FORM_DATA

        val body = LinkedMultiValueMap<String, Any>()
        val menuItemHeaders = HttpHeaders()
        menuItemHeaders.contentType = MediaType.APPLICATION_JSON

        body.add("menuItem", HttpEntity(dto, menuItemHeaders))
        return HttpEntity(body, headers)
    }

}
