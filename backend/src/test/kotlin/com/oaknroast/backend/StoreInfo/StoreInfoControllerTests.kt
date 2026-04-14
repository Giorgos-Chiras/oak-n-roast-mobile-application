package com.oaknroast.backend.StoreInfo

import com.oaknroast.backend.services.JwtService
import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import com.oaknroast.backend.storeInfo.enums.StoreStatusOverride
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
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
        "/sql/insert_users.sql",
        "/sql/insert_store_info.sql"
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class StoreInfoControllerTests {

    @MockBean
    private lateinit var jwtService: JwtService

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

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
    private fun adminEntity(): HttpEntity<Void> = HttpEntity(authHeaders("admin-token"))

    private fun <T> adminEntity(body: T): HttpEntity<T> =
        HttpEntity(body, authHeaders("admin-token"))

    @Test
    fun shouldGetStoreInfo() {
        val response = restTemplate.exchange(
            "/store-info",
            HttpMethod.GET,
            customerEntity(),
            StoreInfoDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val storeInfoDTO = response.body

        assertThat(storeInfoDTO).isNotNull
        assertThat(storeInfoDTO!!.name).isEqualTo("Oak n Roast")
        assertThat(storeInfoDTO.address).isEqualTo("Archiepiskopou Makariou III")
        assertThat(storeInfoDTO.openingHours).isEqualTo("Mon-Fri 06:00-17:00, Sat 07:00-17:00, Sun 08:00-14:00")
        assertThat(storeInfoDTO.cashbackRate).isEqualByComparingTo("5.0")
        assertThat(storeInfoDTO.phoneNumber).isEqualTo("+35799111222")
        assertThat(storeInfoDTO.emailAddress).isEqualTo("info@oaknroast.com")
        assertThat(storeInfoDTO.statusOverride).isEqualTo(StoreStatusOverride.NONE)
        assertThat(storeInfoDTO.isClosed).isNotNull()
    }

    @Test
    fun shouldGetStoreInfoById() {
        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.GET,
            customerEntity(),
            StoreInfoDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val storeInfoDTO = response.body

        assertThat(storeInfoDTO).isNotNull
        assertThat(storeInfoDTO!!.id).isEqualTo(1)
        assertThat(storeInfoDTO.name).isEqualTo("Oak n Roast")
        assertThat(storeInfoDTO.phoneNumber).isEqualTo("+35799111222")
        assertThat(storeInfoDTO.emailAddress).isEqualTo("info@oaknroast.com")
        assertThat(storeInfoDTO.statusOverride).isEqualTo(StoreStatusOverride.NONE)
    }

    @Test
    fun shouldReturnNotFoundWhenStoreInfoDoesNotExist() {
        val response = restTemplate.exchange(
            "/store-info/999",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun shouldGetOpeningHours() {
        val response = restTemplate.exchange(
            "/store-info/opening-hours",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertThat(response.body).isEqualTo("Mon-Fri 06:00-17:00, Sat 07:00-17:00, Sun 08:00-14:00")
    }

    @Test
    fun shouldGetCashbackRate() {
        val response = restTemplate.exchange(
            "/store-info/cashback-rate",
            HttpMethod.GET,
            customerEntity(),
            BigDecimal::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertThat(response.body).isEqualByComparingTo("5.0")
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = ["/sql/clean.sql", "/sql/insert_users.sql"],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun shouldAddStoreInfo() {
        val newStoreDTO = StoreInfoDTO(
            id = null,
            name = "New Coffee Shop",
            address = "456 Oak Ave",
            openingHours = "Mon-Sun 07:00-22:00",
            cashbackRate = BigDecimal("3.0"),
            phoneNumber = "+35799888777",
            emailAddress = "hello@newcoffee.com",
            isClosed = true,
            statusOverride = StoreStatusOverride.NONE
        )

        val response = restTemplate.exchange(
            "/store-info",
            HttpMethod.POST,
            adminEntity(newStoreDTO),
            StoreInfoDTO::class.java
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        val created = response.body

        assertThat(created).isNotNull
        assertThat(created!!.id).isNotNull
        assertThat(created.name).isEqualTo("New Coffee Shop")
        assertThat(created.address).isEqualTo("456 Oak Ave")
        assertThat(created.openingHours).isEqualTo("Mon-Sun 07:00-22:00")
        assertThat(created.cashbackRate).isEqualByComparingTo("3.0")
        assertThat(created.phoneNumber).isEqualTo("+35799888777")
        assertThat(created.emailAddress).isEqualTo("hello@newcoffee.com")
        assertThat(created.statusOverride).isEqualTo(StoreStatusOverride.NONE)

        val count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM store_info", Int::class.java)
        assertThat(count).isEqualTo(1)
    }

    @Test
    fun customerShouldNotAddStoreInfo() {
        val newStoreDTO = StoreInfoDTO(
            id = null,
            name = "New Coffee Shop",
            address = "456 Oak Ave",
            openingHours = "Mon-Sun 07:00-22:00",
            cashbackRate = BigDecimal("3.0"),
            phoneNumber = "+35799888777",
            emailAddress = "hello@newcoffee.com",
            isClosed = true,
            statusOverride = StoreStatusOverride.NONE
        )

        val response = restTemplate.exchange(
            "/store-info",
            HttpMethod.POST,
            HttpEntity(newStoreDTO, authHeaders("customer-token")),
            String::class.java
        )

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
    }

    @Test
    fun shouldReturnBadRequestWhenAddingDuplicateStoreInfo() {
        val secondStoreDTO = StoreInfoDTO(
            id = null,
            name = "Another Shop",
            address = "456 Oak Ave",
            openingHours = "Mon-Sun 07:00-22:00",
            cashbackRate = BigDecimal("3.0"),
            phoneNumber = "+35799888777",
            emailAddress = "another@shop.com",
            isClosed = true,
            statusOverride = StoreStatusOverride.NONE
        )

        val response = restTemplate.exchange(
            "/store-info",
            HttpMethod.POST,
            adminEntity(secondStoreDTO),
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
            cashbackRate = BigDecimal("10.0"),
            phoneNumber = "+35799999999",
            emailAddress = "updated@oaknroast.com"
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            adminEntity(updateDTO),
            StoreInfoDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val updated = response.body

        assertThat(updated).isNotNull
        assertThat(updated!!.name).isEqualTo("Updated Name")
        assertThat(updated.address).isEqualTo("Updated Address")
        assertThat(updated.openingHours).isEqualTo("Mon-Sun 24/7")
        assertThat(updated.cashbackRate).isEqualByComparingTo("10.0")
        assertThat(updated.phoneNumber).isEqualTo("+35799999999")
        assertThat(updated.emailAddress).isEqualTo("updated@oaknroast.com")
        assertThat(updated.statusOverride).isEqualTo(StoreStatusOverride.NONE)
    }

    @Test
    fun shouldPartiallyUpdateStoreInfo() {
        val updateDTO = StoreInfoUpdateDTO(
            id = 1,
            name = "New Name Only",
            address = null,
            openingHours = null,
            cashbackRate = null,
            phoneNumber = null,
            emailAddress = null
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            adminEntity(updateDTO),
            StoreInfoDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val updated = response.body

        assertThat(updated).isNotNull
        assertThat(updated!!.name).isEqualTo("New Name Only")
        assertThat(updated.address).isEqualTo("Archiepiskopou Makariou III")
        assertThat(updated.openingHours).isEqualTo("Mon-Fri 06:00-17:00, Sat 07:00-17:00, Sun 08:00-14:00")
        assertThat(updated.cashbackRate).isEqualByComparingTo("5.0")
        assertThat(updated.phoneNumber).isEqualTo("+35799111222")
        assertThat(updated.emailAddress).isEqualTo("info@oaknroast.com")
        assertThat(updated.statusOverride).isEqualTo(StoreStatusOverride.NONE)
    }

    @Test
    fun customerShouldNotUpdateStoreInfo() {
        val updateDTO = StoreInfoUpdateDTO(
            id = 1,
            name = "New Name Only",
            address = null,
            openingHours = null,
            cashbackRate = null,
            phoneNumber = null,
            emailAddress = null
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            HttpEntity(updateDTO, authHeaders("customer-token")),
            String::class.java
        )

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
    }

    @Test
    fun shouldReturnBadRequestForInvalidUpdateData() {
        val invalidDTO = StoreInfoUpdateDTO(
            id = 1,
            name = "",
            address = null,
            openingHours = null,
            cashbackRate = null,
            phoneNumber = null,
            emailAddress = null
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            adminEntity(invalidDTO),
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
            cashbackRate = BigDecimal("150.0"),
            phoneNumber = null,
            emailAddress = null
        )

        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.PUT,
            adminEntity(invalidDTO),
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
            cashbackRate = null,
            phoneNumber = null,
            emailAddress = null
        )

        val response = restTemplate.exchange(
            "/store-info/999",
            HttpMethod.PUT,
            adminEntity(updateDTO),
            String::class.java
        )

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun shouldToggleStoreClosedStatusForToday() {
        val toggleResponse = restTemplate.exchange(
            "/store-info/1/toggle-closed",
            HttpMethod.PUT,
            adminEntity(),
            StoreInfoDTO::class.java
        )

        assertThat(toggleResponse.statusCode).isEqualTo(HttpStatus.OK)
        val toggled = toggleResponse.body

        assertThat(toggled).isNotNull
        assertThat(toggled!!.id).isEqualTo(1)
        assertThat(toggled.statusOverride).isEqualTo(StoreStatusOverride.FORCE_CLOSED)
        assertThat(toggled.isClosed).isTrue()

        val getResponse = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.GET,
            customerEntity(),
            StoreInfoDTO::class.java
        )

        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(getResponse.body).isNotNull
        assertThat(getResponse.body!!.statusOverride).isEqualTo(StoreStatusOverride.FORCE_CLOSED)
        assertThat(getResponse.body!!.isClosed).isTrue()
    }

    @Test
    fun shouldClearForcedClosedWhenToggledAgainSameDay() {
        restTemplate.exchange(
            "/store-info/1/toggle-closed",
            HttpMethod.PUT,
            adminEntity(),
            StoreInfoDTO::class.java
        )

        val secondToggleResponse = restTemplate.exchange(
            "/store-info/1/toggle-closed",
            HttpMethod.PUT,
            adminEntity(),
            StoreInfoDTO::class.java
        )

        assertThat(secondToggleResponse.statusCode).isEqualTo(HttpStatus.OK)
        val body = secondToggleResponse.body

        assertThat(body).isNotNull
        assertThat(body!!.statusOverride).isEqualTo(StoreStatusOverride.NONE)
    }

    @Test
    fun customerShouldNotToggleStoreClosedStatus() {
        val response = restTemplate.exchange(
            "/store-info/1/toggle-closed",
            HttpMethod.PUT,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun shouldReturnNotFoundWhenTogglingNonExistentStore() {
        val response = restTemplate.exchange(
            "/store-info/999/toggle-closed",
            HttpMethod.PUT,
            adminEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldDeleteStoreInfo() {
        val deleteResponse = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.DELETE,
            adminEntity(),
            Void::class.java
        )

        assertThat(deleteResponse.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

        val getResponse = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun customerShouldNotDeleteStoreInfo() {
        val response = restTemplate.exchange(
            "/store-info/1",
            HttpMethod.DELETE,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun shouldReturnNotFoundWhenDeletingNonExistentStore() {
        val response = restTemplate.exchange(
            "/store-info/999",
            HttpMethod.DELETE,
            adminEntity(),
            Void::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }
}