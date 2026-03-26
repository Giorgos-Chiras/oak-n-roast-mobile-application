package com.oaknroast.backend.Cashback

import com.google.type.Decimal
import com.oaknroast.backend.cashback.enums.CashbackLookupMethod

import com.oaknroast.backend.cashback.dto.request.EarnCashbackRequest
import com.oaknroast.backend.cashback.dto.request.RedeemCashbackRequest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.*
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.jdbc.Sql
import java.math.BigDecimal

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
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

    // ---------- Data verification ----------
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

    // ---------- GET account ----------
    @Test
    fun shouldGetCashbackAccount() {
        val response = restTemplate.getForEntity(
            "/cashback/account/1",
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).contains("balance")
    }

    // ---------- Lookup ----------
    @Test
    fun shouldLookupByPhone() {
        val request = mapOf("phoneNumber" to "+35799123456")

        val response = restTemplate.postForEntity(
            "/cashback/lookup/phone",
            request,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    // ---------- Earn ----------
    @Test
    fun shouldEarnCashback() {
        val request = EarnCashbackRequest(
            customerUserId = 1,
            cashierUserId = 2,
            orderTotal = BigDecimal("10.00"),
            lookupMethod = CashbackLookupMethod.PHONE
        )

        val response = restTemplate.postForEntity(
            "/cashback/earn",
            request,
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

    // ---------- Redeem ----------
    @Test
    fun shouldRedeemCashback() {
        val request = RedeemCashbackRequest(
            customerUserId = 1,
            cashierUserId = 2,
            orderTotal = BigDecimal("5.00"),
            requestedAmount = BigDecimal("3.00"),
            lookupMethod = CashbackLookupMethod.PHONE
        )

        val response = restTemplate.postForEntity(
            "/cashback/redeem",
            request,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val newBalance = jdbcTemplate.queryForObject(
            "SELECT balance FROM cashback_accounts WHERE user_id = 1",
            BigDecimal::class.java
        )

        assertThat(newBalance).isLessThan(BigDecimal("5.00"))
    }

    // ---------- Preview ----------
    @Test
    fun shouldPreviewRedeem() {
        val request = RedeemCashbackRequest(
            customerUserId = 1,
            cashierUserId = 2,
            orderTotal = BigDecimal("10.00"),
            requestedAmount = null,
            lookupMethod = CashbackLookupMethod.PHONE
        )

        val response = restTemplate.postForEntity(
            "/cashback/preview",
            request,
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    // ---------- Transactions ----------
    @Test
    fun shouldGetTransactionHistory() {
        val response = restTemplate.getForEntity(
            "/cashback/transactions/1",
            Array<Any>::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotEmpty
    }
}