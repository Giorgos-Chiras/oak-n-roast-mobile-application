package com.oaknroast.backend.Cashback

import com.oaknroast.backend.TestSecurityConfig
import com.oaknroast.backend.cashback.dto.request.EarnCashbackRequest
import com.oaknroast.backend.cashback.dto.request.RedeemCashbackRequest
import com.oaknroast.backend.cashback.enums.CashbackLookupMethod
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.context.annotation.Import
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.jdbc.Sql
import java.math.BigDecimal

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Sql(
    scripts = [
        "/sql/clean.sql",
        "/sql/insert_users.sql",
        "/sql/insert_store_info.sql",
        "/sql/insert_cashback.sql",
        "/sql/insert_cashback_transactions.sql"
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class CashbackControllerTests {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    private fun authHeaders(token: String): HttpHeaders {
        return HttpHeaders().apply {
            setBearerAuth(token)
        }
    }

    private fun customerEntity(): HttpEntity<Void> = HttpEntity(authHeaders("customer-token"))
    private fun cashierEntity(): HttpEntity<Void> = HttpEntity(authHeaders("cashier-token"))
    private fun adminEntity(): HttpEntity<Void> = HttpEntity(authHeaders("admin-token"))

    private fun <T> customerEntity(body: T): HttpEntity<T> = HttpEntity(body, authHeaders("customer-token"))
    private fun <T> cashierEntity(body: T): HttpEntity<T> = HttpEntity(body, authHeaders("cashier-token"))
    private fun <T> adminEntity(body: T): HttpEntity<T> = HttpEntity(body, authHeaders("admin-token"))

    @Test
    fun testDataInserted() {
        val accountCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM cashback_accounts",
            Int::class.java
        )
        assertThat(accountCount).isEqualTo(3)

        val transactionCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM cashback_transactions",
            Int::class.java
        )
        assertThat(transactionCount).isEqualTo(4)
    }

    @Test
    fun shouldGetCashbackAccount() {
        val response = restTemplate.exchange(
            "/cashback/account/1",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).contains("balance")
    }

    @Test
    fun shouldLookupByPhone() {
        val request = mapOf("phoneNumber" to "+35799123456")

        val response = restTemplate.exchange(
            "/cashback/lookup/phone",
            HttpMethod.POST,
            cashierEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    @Test
    fun shouldEarnCashback() {
        val request = EarnCashbackRequest(
            customerUserId = 1,
            cashierUserId = 5,
            orderTotal = BigDecimal("10.00"),
            lookupMethod = CashbackLookupMethod.PHONE
        )

        val response = restTemplate.exchange(
            "/cashback/earn",
            HttpMethod.POST,
            cashierEntity(request),
            String::class.java
        )

        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val newBalance = jdbcTemplate.queryForObject(
            "SELECT balance FROM cashback_accounts WHERE user_id = 1",
            BigDecimal::class.java
        )

        assertThat(newBalance).isGreaterThan(BigDecimal("5.00"))
    }

    @Test
    fun shouldRedeemCashback() {
        val request = RedeemCashbackRequest(
            customerUserId = 1,
            cashierUserId = 5,
            orderTotal = BigDecimal("5.00"),
            requestedAmount = BigDecimal("3.00"),
            lookupMethod = CashbackLookupMethod.PHONE
        )

        val response = restTemplate.exchange(
            "/cashback/redeem",
            HttpMethod.POST,
            cashierEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val newBalance = jdbcTemplate.queryForObject(
            "SELECT balance FROM cashback_accounts WHERE user_id = 1",
            BigDecimal::class.java
        )

        assertThat(newBalance).isLessThan(BigDecimal("5.00"))
    }

    @Test
    fun shouldPreviewRedeem() {
        val request = RedeemCashbackRequest(
            customerUserId = 1,
            cashierUserId = 5,
            orderTotal = BigDecimal("10.00"),
            requestedAmount = null,
            lookupMethod = CashbackLookupMethod.PHONE
        )

        val response = restTemplate.exchange(
            "/cashback/preview",
            HttpMethod.POST,
            cashierEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    @Test
    fun shouldGetTransactionHistory() {
        val response = restTemplate.exchange(
            "/cashback/transactions/1",
            HttpMethod.GET,
            customerEntity(),
            Array<Any>::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotEmpty
    }

    @Test
    fun customerShouldNotLookupByPhone() {
        val request = mapOf("phoneNumber" to "+35799123456")

        val response = restTemplate.exchange(
            "/cashback/lookup/phone",
            HttpMethod.POST,
            customerEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun customerShouldNotEarnCashback() {
        val request = EarnCashbackRequest(
            customerUserId = 1,
            cashierUserId = 5,
            orderTotal = BigDecimal("10.00"),
            lookupMethod = CashbackLookupMethod.PHONE
        )

        val response = restTemplate.exchange(
            "/cashback/earn",
            HttpMethod.POST,
            customerEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun customerShouldNotRedeemCashback() {
        val request = RedeemCashbackRequest(
            customerUserId = 1,
            cashierUserId = 5,
            orderTotal = BigDecimal("5.00"),
            requestedAmount = BigDecimal("3.00"),
            lookupMethod = CashbackLookupMethod.PHONE
        )

        val response = restTemplate.exchange(
            "/cashback/redeem",
            HttpMethod.POST,
            customerEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun cashierShouldNotGetCustomerAccount() {
        val response = restTemplate.exchange(
            "/cashback/account/1",
            HttpMethod.GET,
            cashierEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun adminShouldGetCashbackAccount() {
        val response = restTemplate.exchange(
            "/cashback/account/1",
            HttpMethod.GET,
            adminEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).contains("balance")
    }

    @Test
    fun adminShouldGetTransactionHistory() {
        val response = restTemplate.exchange(
            "/cashback/transactions/1",
            HttpMethod.GET,
            adminEntity(),
            Array<Any>::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotEmpty
    }
}