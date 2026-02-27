package com.oaknroast.backend.MenuItem

import com.oaknroast.backend.menu.DTO.MenuItemDTO
import jakarta.transaction.Transactional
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
import java.math.BigDecimal


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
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
class MenuItemControllerTests {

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

        assertThat(item).isNotNull

        if (item != null) {

            assertThat(item.type).isEqualTo("MENU_ITEM")
            assertThat(item.basePrice).isEqualByComparingTo("2.80")
            assertThat(item.category).isEqualTo("PASTRY")
            assertThat(item.description).isEqualTo("Spinach and feta pie")
            assertThat(item.name).isEqualTo("Spanakopita")
        }
    }

    @Test
    fun shouldGetDrinkItem() {
            val response = restTemplate.getForEntity("/menu/items/1", MenuItemDTO::class.java)
            assertEquals(HttpStatus.OK, response.statusCode)

        val item = response.body

        assertThat(item.id).isEqualTo(1L)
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
}