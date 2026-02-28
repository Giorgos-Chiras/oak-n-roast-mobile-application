package com.oaknroast.backend.MenuItem

import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.backend.menu.DTO.MenuItemDTO
import com.oaknroast.backend.menu.repository.MenuItemRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.context.jdbc.SqlMergeMode
import java.math.BigDecimal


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
class MenuItemControllerTests {

    @Autowired
    private lateinit var menuItemRepository: MenuItemRepository

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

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
        //assertThat(row["base_price"]).isEqualTo(BigDecimal(3.50))
        assertThat(row["category"]).isEqualTo("COLD_BEVERAGE")
    }


    @Test
    fun shouldGetMenuItemById() {
        val response = restTemplate.getForEntity("/menu/items/18", MenuItemDTO::class.java)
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
        val response = restTemplate.getForEntity("/menu/items/1", MenuItemDTO::class.java)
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
    fun shouldNotGetMenuItem() {
        val response = restTemplate.getForEntity("/menu/items/999", String::class.java)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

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


        val response = restTemplate.postForEntity(
            "/menu/items",
            createDTO,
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



        //CREATE SECOND ITEM TO VALIDATE THAT ID IS BEING AUTOGENERATED CORERCTLY
        val secondItemDTO = MenuItemCreateDTO(
            name = "Test Latte",
            description = "Second Item Description",
            basePrice = BigDecimal("3.80"),
            category = "HOT_BEVERAGE",
            type = "DRINK_ITEM",
            customization = listOf("SUGAR")
        )

        val response2 = restTemplate.postForEntity("/menu/items", secondItemDTO, MenuItemDTO::class.java)
        assertEquals(HttpStatus.CREATED, response2.statusCode)
        val body2 = response2.body!!

        assertThat(body2.id).isEqualTo(2L)
        assertThat(body2.name).isEqualTo("Test Latte")
        assertThat(body2.id).isGreaterThan(body.id)

        val totalCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM menu_items",
            Int::class.java
        )
        assertThat(totalCount).isEqualTo(2)

        val firstExists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM menu_items WHERE name = 'Test Cappuccino'", Int::class.java)
        val secondExists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM menu_items WHERE name = 'Test Latte'", Int::class.java)

        assertThat(firstExists).isEqualTo(1)
        assertThat(secondExists).isEqualTo(1)
    }


    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun createStandardMenuItemTest() {
        // 1. Create a DTO for a non-drink item (e.g., a Pastry)
        // We pass an empty list for customizations since it's a standard menu item
        val standardItemDTO = MenuItemCreateDTO(
            name = "Butter Croissant",
            description = "Flaky French butter pastry",
            basePrice = BigDecimal("2.50"),
            category = "PASTRY",
            type = "MENU_ITEM",
            customization = emptyList()
        )

        val response = restTemplate.postForEntity(
            "/menu/items",
            standardItemDTO,
            MenuItemDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        val body = response.body!!

        assertThat(body.id).isNotNull()
        assertThat(body.name).isEqualTo("Butter Croissant")
        assertThat(body.type).isEqualTo("MENU_ITEM")

        // Crucial check: verify the list is empty and not null
        assertThat(body.customization).isEmpty()

        // 4. Database Verification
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
        // 1. Price smaller than 0
        val negativePriceDTO = MenuItemCreateDTO(
            name = "Free Coffee",
            description = "Should fail",
            basePrice = BigDecimal("-1.00"),
            category = "HOT_COFFEE",
            type = "DRINK_ITEM",
            customization = emptyList()
        )
        val resp1 = restTemplate.postForEntity("/menu/items", negativePriceDTO, String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp1.statusCode)


        // 2. Random Category (Invalid Enum value)
        val invalidCategoryDTO = MenuItemCreateDTO(
            name = "Category",
            description = "Should fail",
            basePrice = BigDecimal("1.00"),
            category = "RANDOM",
            type = "DRINK_ITEM",
            customization = emptyList()
        )

        val resp3 = restTemplate.postForEntity("/menu/items", invalidCategoryDTO, String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp3.statusCode)

        // 3. Random Type
        val randomType = MenuItemCreateDTO(
            name = "Freddo",
            description = "Should fail",
            basePrice = BigDecimal("1.00"),
            category = "COLD_COFFEE",
            type = "FREDDO_ESPRESSO",
            customization = emptyList()
        )
        val resp4 = restTemplate.postForEntity("/menu/items", randomType, String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp4.statusCode)

        // 4. Customization on menu item
        val illegalCustomizationDTO = MenuItemCreateDTO(
            name = "Croissant with Sugar",
            description = "Pastry shouldn't have sugar options",
            basePrice = BigDecimal("2.50"),
            category = "PASTRY",
            type = "MENU_ITEM",
            customization = listOf("SUGAR")
        )
        val resp5 = restTemplate.postForEntity("/menu/items", illegalCustomizationDTO, String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp5.statusCode)
    }
}