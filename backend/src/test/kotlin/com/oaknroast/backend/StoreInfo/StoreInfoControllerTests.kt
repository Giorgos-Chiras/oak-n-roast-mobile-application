package com.oaknroast.backend.StoreInfo

import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpMethod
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
        "/sql/insert_store_info.sql"
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class StoreInfoControllerTests {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate


    @Test
    fun shouldGetStoreInfo() {
        val response = restTemplate.getForEntity("/store-info", StoreInfoDTO::class.java)

        assertEquals(HttpStatus.OK, response.statusCode)
        val storeInfoDTO = response.body
        assertThat(storeInfoDTO).isNotNull
        assertThat(storeInfoDTO!!.name).isEqualTo("Oak n Roast")
        assertThat(storeInfoDTO.address).isEqualTo("Archiepiskopou Makariou III")
        assertThat(storeInfoDTO.openingHours).isEqualTo("Mon-Fri 06:00-17:00, Sat 07:00-17:00, Sun 08:00-14:00")
        assertThat(storeInfoDTO.cashbackRate).isEqualByComparingTo("5.0")
    }

    @Test
    fun shouldGetStoreInfoById() {
        val response = restTemplate.getForEntity("/store-info/1", StoreInfoDTO::class.java)

        assertEquals(HttpStatus.OK, response.statusCode)
        val storeInfoDTO = response.body
        assertThat(storeInfoDTO).isNotNull
        assertThat(storeInfoDTO!!.id).isEqualTo(1)
        assertThat(storeInfoDTO.name).isEqualTo("Oak n Roast")
    }

    @Test
    fun shouldReturnNotFoundWhenStoreInfoDoesNotExist() {
        val response = restTemplate.getForEntity("/store-info/999", String::class.java)
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun shouldGetopening_hours() {
        val response = restTemplate.getForEntity("/store-info/opening-hours", String::class.java)

        assertEquals(HttpStatus.OK, response.statusCode)
        assertThat(response.body).isEqualTo("Mon-Fri 06:00-17:00, Sat 07:00-17:00, Sun 08:00-14:00")
    }

    @Test
    fun shouldGetCashbackRate() {
        val response = restTemplate.getForEntity("/store-info/cashback-rate", BigDecimal::class.java)

        assertEquals(HttpStatus.OK, response.statusCode)
        assertThat(response.body).isEqualByComparingTo("5.0")
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun shouldAddStoreInfo() {
        val newStoreDTO = StoreInfoDTO(
            id = null,
            name = "New Coffee Shop",
            address = "456 Oak Ave",
            openingHours = "Mon-Sun 7am-10pm",
            cashbackRate = BigDecimal("3.0")
        )

        val response = restTemplate.postForEntity(
            "/store-info",
            newStoreDTO,
            StoreInfoDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        val created = response.body
        assertThat(created).isNotNull
        assertThat(created!!.id).isNotNull
        assertThat(created.name).isEqualTo("New Coffee Shop")
        assertThat(created.address).isEqualTo("456 Oak Ave")
        assertThat(created.openingHours).isEqualTo("Mon-Sun 7am-10pm")
        assertThat(created.cashbackRate).isEqualByComparingTo("3.0")

        val count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM store_info", Int::class.java)
        if (count != null) {
            assertThat(count).isEqualTo(1)
        }
    }

    @Test
    fun shouldReturnBadRequestWhenAddingDuplicateStoreInfo() {
        val secondStoreDTO = StoreInfoDTO(
            id = null,
            name = "Another Shop",
            address = "456 Oak Ave",
            openingHours = "Mon-Sun 7am-10pm",
            cashbackRate = BigDecimal("3.0")
        )

        val response = restTemplate.postForEntity(
            "/store-info",
            secondStoreDTO,
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun shouldUpdateStoreInfo() {
        val updateDTO = StoreInfoUpdateDTO(
            id = 1,
            name = "Updated Name",
            address = "Updated Address",
            openingHours = "Mon-Sun 24/7",
            cashbackRate = BigDecimal("10.0")
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            HttpEntity(updateDTO),
            StoreInfoDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val updated = response.body
        assertThat(updated).isNotNull
        assertThat(updated!!.name).isEqualTo("Updated Name")
        assertThat(updated.address).isEqualTo("Updated Address")
        assertThat(updated.openingHours).isEqualTo("Mon-Sun 24/7")
        assertThat(updated.cashbackRate).isEqualByComparingTo("10.0")
    }

    @Test
    fun shouldPartiallyUpdateStoreInfo() {
        val updateDTO = StoreInfoUpdateDTO(
            id = 1,
            name = "New Name Only",
            address = null,
            openingHours = null,
            cashbackRate = null
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            HttpEntity(updateDTO),
            StoreInfoDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val updated = response.body
        assertThat(updated).isNotNull
        assertThat(updated!!.name).isEqualTo("New Name Only")
        assertThat(updated.address).isEqualTo("Archiepiskopou Makariou III")
        assertThat(updated.openingHours).isEqualTo("Mon-Fri 06:00-17:00, Sat 07:00-17:00, Sun 08:00-14:00")
        assertThat(updated.cashbackRate).isEqualByComparingTo("5.0")
    }

    @Test
    fun shouldReturnBadRequestForInvalidUpdateData() {
        val invalidDTO = StoreInfoUpdateDTO(
            id = 1,
            name = "",
            address = null,
            openingHours = null,
            cashbackRate = null
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            HttpEntity(invalidDTO),
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun shouldReturnBadRequestForInvalidCashbackRate() {
        val invalidDTO = StoreInfoUpdateDTO(
            id = 1,
            name = null,
            address = null,
            openingHours = null,
            cashbackRate = BigDecimal("150.0")
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            HttpEntity(invalidDTO),
            String::class.java
        )

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun shouldReturnNotFoundWhenUpdatingNonExistentStore() {
        val updateDTO = StoreInfoUpdateDTO(
            id = 999L,
            name = "Test",
            address = null,
            openingHours = null,
            cashbackRate = null
        )

        val response = restTemplate.exchange(
            "/store-info/999",
            HttpMethod.PUT,
            HttpEntity(updateDTO),
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun shouldDeleteStoreInfo() {
        val deleteResponse = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.DELETE,
            null,
            Void::class.java
        )

        assertThat(deleteResponse.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

        val getResponse = restTemplate.getForEntity("/store-info/1", String::class.java)
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldReturnNotFoundWhenDeletingNonExistentStore() {
        val response = restTemplate.exchange(
            "/store-info/999",
            HttpMethod.DELETE,
            null,
            Void::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }
}



