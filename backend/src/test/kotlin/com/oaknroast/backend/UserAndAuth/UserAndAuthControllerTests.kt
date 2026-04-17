package com.oaknroast.backend.UserAndAuth

import com.oaknroast.backend.services.JwtService
import com.oaknroast.backend.user.DTO.*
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
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.jdbc.Sql
import org.springframework.web.util.UriUtils
import java.nio.charset.StandardCharsets


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Sql(
    scripts = [
        "/sql/clean.sql",
        "/sql/insert_users.sql"
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class UserControllerTests {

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

        Mockito.`when`(jwtService.isValid("admin-token")).thenReturn(true)
        Mockito.`when`(jwtService.extractUserId("admin-token")).thenReturn(4L)
        Mockito.`when`(jwtService.extractRole("admin-token")).thenReturn("ADMIN")

        Mockito.`when`(jwtService.isValid("cashier-token")).thenReturn(true)
        Mockito.`when`(jwtService.extractUserId("cashier-token")).thenReturn(5L)
        Mockito.`when`(jwtService.extractRole("cashier-token")).thenReturn("CASHIER")
    }

    private fun authHeaders(token: String): HttpHeaders =
        HttpHeaders().apply { setBearerAuth(token) }

    private fun customerEntity(): HttpEntity<Void> =
        HttpEntity(authHeaders("customer-token"))

    private fun cashierEntity(): HttpEntity<Void> =
        HttpEntity(authHeaders("cashier-token"))

    private fun adminEntity(): HttpEntity<Void> =
        HttpEntity(authHeaders("admin-token"))

    private fun <T> adminEntity(body: T): HttpEntity<T> =
        HttpEntity(body, authHeaders("admin-token"))

    private fun <T> customerEntity(body: T): HttpEntity<T> =
        HttpEntity(body, authHeaders("customer-token"))

    @Test
    fun shouldCreateUser() {
        val request = CreateUserRequest(
            fullName = "Test User",
            email = "test@email.com",
            phoneNumber = "+35799000000",
            role = null
        )

        val response = restTemplate.exchange(
            "/users",
            HttpMethod.POST,
            HttpEntity(request),
            UserResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val body = response.body!!
        assertThat(body.id).isNotNull
        assertThat(body.fullName).isEqualTo("Test User")
        assertThat(body.email).isEqualTo("test@email.com")
        assertThat(body.phoneNumber).isEqualTo("+35799000000")
        assertThat(body.role).isEqualTo("CUSTOMER")
    }

    @Test
    fun shouldFailCreateUserDuplicateEmail() {
        val request = CreateUserRequest(
            fullName = "Test",
            email = "john.doe@email.com",
            phoneNumber = "+35799000001",
            role = null
        )

        val response = restTemplate.exchange(
            "/users",
            HttpMethod.POST,
            HttpEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
    }

    @Test
    fun adminShouldGetUserById() {
        val response = restTemplate.exchange(
            "/users/1",
            HttpMethod.GET,
            adminEntity(),
            UserResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.id).isEqualTo(1L)
    }

    @Test
    fun customerShouldNotGetUserById() {
        val response = restTemplate.exchange(
            "/users/1",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun adminShouldGetAllUsers() {
        val response = restTemplate.exchange(
            "/users",
            HttpMethod.GET,
            adminEntity(),
            List::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotEmpty
    }

    @Test
    fun shouldUpdateUser() {
        val request = UpdateUserRequest(
            fullName = "Updated Name",
            email = null,
            role = null,
            status = null
        )

        val response = restTemplate.exchange(
            "/users/1",
            HttpMethod.PUT,
            adminEntity(request),
            UserResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.fullName).isEqualTo("Updated Name")
    }

    @Test
    fun customerShouldDisableOwnAccount() {
        val response = restTemplate.exchange(
            "/users/1/disable",
            HttpMethod.PATCH,
            customerEntity(),
            UserResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.status).isEqualTo("DISABLED")
    }

    @Test
    fun cashierShouldGetUserByPhone() {
        val response = restTemplate.exchange(
            "/users/by-phone?phoneNumber=+35799123456",
            HttpMethod.GET,
            cashierEntity(),
            UserResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.phoneNumber).isEqualTo("+35799123456")
    }

    @Test
    fun shouldCheckUserExistsByPhone() {
        val encodedPhone = UriUtils.encodeQueryParam("+35799123456", StandardCharsets.UTF_8)

        val response = restTemplate.exchange(
            "/users/exists/phone?phoneNumber=$encodedPhone",
            HttpMethod.GET,
            customerEntity(),
            UserExistsResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
        assertThat(response.body!!.exists).isTrue()
    }

    @Test
    fun shouldCheckUserExistsByEmail() {
        val response = restTemplate.exchange(
            "/users/exists/email?email=john.doe@email.com",
            HttpMethod.GET,
            customerEntity(),
            UserExistsResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.exists).isTrue()
    }

    @Test
    fun shouldGetCurrentUser() {
        val response = restTemplate.exchange(
            "/users/me",
            HttpMethod.GET,
            customerEntity(),
            UserResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.id).isEqualTo(1L)
    }

    @Test
    fun shouldUpdateCurrentUser() {
        val request = UpdateCurrentUserRequest(
            fullName = "New Me",
            email = null
        )

        val response = restTemplate.exchange(
            "/users",
            HttpMethod.PATCH,
            customerEntity(request),
            UserResponse::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.fullName).isEqualTo("New Me")
    }
}