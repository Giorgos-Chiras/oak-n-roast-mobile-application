package com.oaknroast.backend.Customization

import com.oaknroast.backend.customization.DTO.CustomizationCreateDTO
import com.oaknroast.backend.customization.DTO.CustomizationDTO
import com.oaknroast.backend.customization.DTO.CustomizationUpdateDTO
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.context.jdbc.SqlMergeMode
import java.math.BigDecimal
import kotlin.test.assertEquals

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
class CustomizationControllerTest {


    @Autowired
    private lateinit var restTemplate: TestRestTemplate



    //GET VALID TESTS
    @Test
    fun getCustomizationByIdTest_shouldReturnCustomization() {

        val response = restTemplate.getForEntity("/customizations/1", CustomizationDTO::class.java)
        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, response.statusCode)
        val customization = response.body

        assertThat(customization!!.id).isEqualTo(1L)
        assertThat(customization.name).isEqualTo("Extra Espresso Shot")
        assertThat(customization.price).isEqualByComparingTo("0.50")
        assertThat(customization.type).isEqualTo("COFFEE")

    }

    @Test
    fun getCustomizationByCategory_shouldReturnCustomizationList() {
        val response = restTemplate.getForEntity("/admin/customizations?type=sugar", List::class.java)
        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, response.statusCode)
        assertThat(response.body!!.size).isEqualTo(2)
    }

    @Test
    fun getAllCustomizationsTest_shouldReturnCustomizationList() {
        val response = restTemplate.getForEntity("/admin/customizations", List::class.java)
        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, response.statusCode)
        assertThat(response.body!!.size).isEqualTo(12)
    }

    @Test
    fun getActiveCustomizationByCategory_shouldReturnCustomizationList() {
        val response = restTemplate.getForEntity("/customizations?type=SUGAR", List::class.java)
        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, response.statusCode)
        assertThat(response.body!!.size).isEqualTo(1)
    }

    @Test
    fun getAllActiveCustomizationsTest_shouldReturnCustomizationList() {
        val response = restTemplate.getForEntity("/customizations", List::class.java)
        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, response.statusCode)
        assertThat(response.body!!.size).isEqualTo(11)
    }


    // GET INVALID TESTS

    @Test
    fun getCustomizationById_shouldReturnNotFound_whenIdDoesNotExist() {

        val response = restTemplate.getForEntity("/customizations/999", String::class.java)

        assertThat(response).isNotNull
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun getCustomizationByCategory_shouldReturnBadRequest_whenTypeIsInvalid() {

        val response = restTemplate.getForEntity("/customizations?type=invalid", String::class.java)

        assertThat(response).isNotNull
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }


    //CREATE VALID TESTS
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)

    @Sql(
        scripts = ["/sql/clean.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    @Test
    fun addCustomization_shouldReturnCreatedCustomization() {

        val newCustomization = CustomizationCreateDTO(
            name = "Vanilla Syrup",
            price = BigDecimal("0.30"),
            type = "SYRUP"
        )

        val response = restTemplate.postForEntity(
            "/admin/customizations",
            newCustomization,
            CustomizationDTO::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.CREATED, response.statusCode)

        val created = response.body
        assertThat(created).isNotNull
        assertThat(created!!.id).isNotNull
        assertThat(created.name).isEqualTo("Vanilla Syrup")
        assertThat(created.price).isEqualByComparingTo("0.30")
        assertThat(created.type).isEqualTo("SYRUP")

    }

    @Test
    fun addCustomization_shouldReturnInvalidData_whenTypeIsInvalid() {

        val newCustomization = CustomizationCreateDTO(
            name = "Vanilla Syrup",
            price = BigDecimal("0.30"),
            type = "INVALID"
        )

        val response = restTemplate.postForEntity(
            "/admin/customizations",
            newCustomization,
            String::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    //ADD INVALID TESTS
    @Test
    fun addCustomization_shouldReturnInvalidData_whenPriceIsNegative() {

        val newCustomization = CustomizationCreateDTO(
            name = "Vanilla Syrup",
            price = BigDecimal("-0.30"),
            type = "SYRUP"
        )

        val response = restTemplate.postForEntity(
            "/admin/customizations",
            newCustomization,
            String::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun addCustomization_shouldReturnInvalidData_whenNameIsBlank() {

        val newCustomization = CustomizationCreateDTO(
            name = "  ",
            price = BigDecimal("0.30"),
            type = "SYRUP"
        )

        val response = restTemplate.postForEntity(
            "/admin/customizations",
            newCustomization,
            String::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }




    //UPDATE VALID TESTS

    @Test
    fun updateCustomization_shouldReturnUpdatedCustomization() {

        val updatedCustomization = CustomizationUpdateDTO(
            name = "Vanilla Syrup",
            price = BigDecimal("0.30"),
            type = "SYRUP"
        )

        val response = restTemplate.exchange(
            "/admin/customizations/1",
            HttpMethod.PUT,
            HttpEntity(updatedCustomization),
            CustomizationDTO::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, response.statusCode)

        val updated = restTemplate.getForEntity("/customizations/1", CustomizationDTO::class.java).body
        assertThat(updated).isNotNull
        assertThat(updated!!.id).isEqualTo(1L)
        assertThat(updated.name).isEqualTo("Vanilla Syrup")
        assertThat(updated.price).isEqualByComparingTo("0.30")
        assertThat(updated.type).isEqualTo("SYRUP")

    }
    @Test
    fun updateCustomization_whenAllFieldNull_shouldReturnUpdatedCustomization() {

        val updatedCustomization = CustomizationUpdateDTO(
            name = null,
            price =null,
            type = null
        )

        val response = restTemplate.exchange(
            "/admin/customizations/1",
            HttpMethod.PUT,
            HttpEntity(updatedCustomization),
            CustomizationDTO::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, response.statusCode)

        val updated = response.body
        assertThat(updated).isNotNull
        assertThat(updated!!.id).isEqualTo(1L)
        assertThat(updated.name).isEqualTo("Extra Espresso Shot")
        assertThat(updated.price).isEqualByComparingTo("0.50")
        assertThat(updated.type).isEqualTo("COFFEE")

    }

    //DELETE TESTS
    @Test
    fun deleteCustomization_shouldReturnNoContent_whenIdExists() {

        val response = restTemplate.exchange(
            "/admin/customizations/4",
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.NO_CONTENT, response.statusCode)

        val getResponse = restTemplate.getForEntity("/customizations/4", String::class.java)
        assertEquals(HttpStatus.NOT_FOUND, getResponse.statusCode)
    }

    @Test
    fun deleteCustomization_shouldReturnNotFound_whenIdDoesNotExist() {

        val response = restTemplate.exchange(
            "/admin/customizations/999",
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun deleteCustomization_shouldNotAffectOtherCustomizations() {

        restTemplate.exchange("/admin/customizations/2", HttpMethod.DELETE, null, String::class.java)

        val response = restTemplate.getForEntity("/customizations/3", CustomizationDTO::class.java)
        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, response.statusCode)
        val remaining = response.body
        assertThat(remaining).isNotNull
        assertThat(remaining!!.id).isEqualTo(3L)
    }

    @Test
    fun deleteCustomization_shouldDisable_whenForeignKeyRelation() {

        val response = restTemplate.exchange(
            "/admin/customizations/1",
            HttpMethod.DELETE,
            null,
            String::class.java
        )

        assertThat(response).isNotNull
        assertEquals(HttpStatus.NO_CONTENT, response.statusCode)

        val getResponse = restTemplate.getForEntity("/customizations/1", CustomizationDTO::class.java)
        assertThat(response).isNotNull
        assertEquals(HttpStatus.OK, getResponse.statusCode)
        val body = getResponse.body
        assertThat(body).isNotNull
        assertThat(body!!.activeStatus).isEqualTo(false)
    }
}