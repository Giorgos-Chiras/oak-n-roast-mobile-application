package com.oaknroast.backend.AdminAnalytics


import com.oaknroast.backend.TestSecurityConfig
import com.oaknroast.backend.adminAnalytics.DTO.AllAnalyticsDTO
import com.oaknroast.backend.adminAnalytics.DTO.UserAnalyticsDTO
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
import org.springframework.test.context.jdbc.SqlMergeMode
import java.math.BigDecimal

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Sql(
    scripts = [
        "/sql/clean.sql",
        "/sql/insert_users.sql",
        "/sql/insert_coupons.sql",
        "/sql/insert_user_coupons.sql",
        "/sql/insert_coupon_transactions.sql",
        "/sql/insert_cashback.sql",
        "/sql/insert_cashback_transactions.sql",
        "/sql/insert_menu_items.sql",
        "/sql/insert_customization_options.sql",
        "/sql/insert_order.sql",
        "/sql/insert_order_items.sql"
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class AdminAnalyticsControllerTests {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    private fun authHeaders(token: String): HttpHeaders {
        return HttpHeaders().apply {
            setBearerAuth(token)
        }
    }

    private fun adminEntity(): HttpEntity<Void> = HttpEntity(authHeaders("admin-token"))
    private fun customerEntity(): HttpEntity<Void> = HttpEntity(authHeaders("customer-token"))
    private fun cashierEntity(): HttpEntity<Void> = HttpEntity(authHeaders("cashier-token"))

    @Test
    fun testAnalyticsSeedDataInserted() {
        val orderCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Int::class.java)
        val orderItemCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM order_item", Int::class.java)
        val cashbackTxCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cashback_transactions", Int::class.java)
        val couponTxCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM coupon_transactions", Int::class.java)

        assertThat(orderCount).isEqualTo(5)
        assertThat(orderItemCount).isEqualTo(12)
        assertThat(cashbackTxCount).isEqualTo(4)
        assertThat(couponTxCount).isEqualTo(10)
    }

    @Test
    fun shouldGetAllAnalyticsAsAdmin() {
        val response = restTemplate.exchange(
            "/adminAnalytics/all",
            HttpMethod.GET,
            adminEntity(),
            AllAnalyticsDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val body = response.body
        assertThat(body).isNotNull

        body!!

        assertThat(body.totalSpending).isEqualByComparingTo(BigDecimal("49.70"))
        assertThat(body.totalCashbackRedeem).isEqualByComparingTo(BigDecimal("3.00"))

        assertThat(body.mostOrderedItem).isNotNull
        assertThat(body.mostOrderedItem!!.id).isEqualTo(5L)

        assertThat(body.itemOrderPopularity).isNotNull
        assertThat(body.itemOrderPopularity).isNotEmpty

        val mostPopularComposite = body.itemOrderPopularity.maxByOrNull { it.count }
        assertThat(mostPopularComposite).isNotNull
        assertThat(mostPopularComposite!!.item.menuItem.id).isEqualTo(5L)
        assertThat(mostPopularComposite.count).isEqualTo(2L)

        assertThat(body.eachCouponUsage).hasSize(6)

        val coupon1Usage = body.eachCouponUsage.firstOrNull { it.coupon.id == 1L }
        val coupon2Usage = body.eachCouponUsage.firstOrNull { it.coupon.id == 2L }
        val coupon3Usage = body.eachCouponUsage.firstOrNull { it.coupon.id == 3L }
        val coupon4Usage = body.eachCouponUsage.firstOrNull { it.coupon.id == 4L }
        val coupon5Usage = body.eachCouponUsage.firstOrNull { it.coupon.id == 5L }
        val coupon6Usage = body.eachCouponUsage.firstOrNull { it.coupon.id == 6L }

        assertThat(coupon1Usage).isNotNull
        assertThat(coupon1Usage!!.usageCount).isEqualTo(3L)

        assertThat(coupon2Usage).isNotNull
        assertThat(coupon2Usage!!.usageCount).isEqualTo(3L)

        assertThat(coupon3Usage).isNotNull
        assertThat(coupon3Usage!!.usageCount).isEqualTo(1L)

        assertThat(coupon4Usage).isNotNull
        assertThat(coupon4Usage!!.usageCount).isEqualTo(1L)

        assertThat(coupon5Usage).isNotNull
        assertThat(coupon5Usage!!.usageCount).isEqualTo(1L)

        assertThat(coupon6Usage).isNotNull
        assertThat(coupon6Usage!!.usageCount).isEqualTo(1L)

        assertThat(body.mostCommonOrder).isNotNull
        assertThat(body.mostCommonOrder).isNotEmpty
    }

    @Test
    fun shouldGetUserAnalyticsForUser1() {
        val response = restTemplate.exchange(
            "/adminAnalytics/1",
            HttpMethod.GET,
            adminEntity(),
            UserAnalyticsDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val body = response.body
        assertThat(body).isNotNull

        body!!

        assertThat(body.totalSpending).isEqualByComparingTo(BigDecimal("14.40"))
        assertThat(body.redeemedCashbackTotal).isEqualByComparingTo(BigDecimal("2.00"))

        assertThat(body.mostOrderedItem).isNotNull
        assertThat(body.individualCouponUsage).hasSize(4)

        val coupon1Usage = body.individualCouponUsage.firstOrNull { it.coupon.id == 1L }
        val coupon2Usage = body.individualCouponUsage.firstOrNull { it.coupon.id == 2L }
        val coupon3Usage = body.individualCouponUsage.firstOrNull { it.coupon.id == 3L }
        val coupon6Usage = body.individualCouponUsage.firstOrNull { it.coupon.id == 6L }

        assertThat(coupon1Usage?.usageCount).isEqualTo(1L)
        assertThat(coupon2Usage?.usageCount).isEqualTo(1L)
        assertThat(coupon3Usage?.usageCount).isEqualTo(1L)
        assertThat(coupon6Usage?.usageCount).isEqualTo(1L)
    }

    @Test
    fun shouldGetUserAnalyticsForUser3WithDeterministicMostOrderedItem() {
        val response = restTemplate.exchange(
            "/adminAnalytics/3",
            HttpMethod.GET,
            adminEntity(),
            UserAnalyticsDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val body = response.body
        assertThat(body).isNotNull

        body!!

        assertThat(body.totalSpending).isEqualByComparingTo(BigDecimal("15.75"))
        assertThat(body.redeemedCashbackTotal).isEqualByComparingTo(BigDecimal("0.00"))

        assertThat(body.mostOrderedItem).isNotNull
        assertThat(body.mostOrderedItem!!.id).isEqualTo(5L)

        assertThat(body.individualCouponUsage).hasSize(1)
        assertThat(body.individualCouponUsage[0].coupon.id).isEqualTo(2L)
        assertThat(body.individualCouponUsage[0].usageCount).isEqualTo(2L)
    }

    @Test
    fun shouldReturnNotFoundWhenUserAnalyticsUserDoesNotExist() {
        val response = restTemplate.exchange(
            "/adminAnalytics/999",
            HttpMethod.GET,
            adminEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldReturnForbiddenWhenCustomerGetsAllAnalytics() {
        val response = restTemplate.exchange(
            "/adminAnalytics/all",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun shouldReturnForbiddenWhenCashierGetsAllAnalytics() {
        val response = restTemplate.exchange(
            "/adminAnalytics/all",
            HttpMethod.GET,
            cashierEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun shouldReturnForbiddenWhenCustomerGetsUserAnalytics() {
        val response = restTemplate.exchange(
            "/adminAnalytics/1",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun shouldReturnForbiddenWhenCashierGetsUserAnalytics() {
        val response = restTemplate.exchange(
            "/adminAnalytics/1",
            HttpMethod.GET,
            cashierEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = [
            "/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_coupons.sql",
            "/sql/insert_user_coupons.sql",
            "/sql/insert_coupon_transactions.sql",
            "/sql/insert_cashback.sql",
            "/sql/insert_cashback_transactions.sql",
            "/sql/insert_menu_items.sql",
            "/sql/insert_customization_options.sql",
            "/sql/insert_order.sql",
            "/sql/insert_order_items.sql"
        ],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun shouldDetectMostCommonOrderWhenDuplicateOrderExists() {
        jdbcTemplate.update(
            """
            INSERT INTO orders (id, created_at, final_amount, pickup_time, order_status, user_id)
            VALUES (6, '2025-02-26 13:00:00', 8.90, '2025-02-26 13:20:00', 'COMPLETED', 2)
            """.trimIndent()
        )

        jdbcTemplate.update(
            """
            INSERT INTO order_item (id, note, quantity, menu_id, order_id)
            VALUES (13, 'Extra shot', 1, 4, 6)
            """.trimIndent()
        )

        jdbcTemplate.update(
            """
            INSERT INTO order_item (id, note, quantity, menu_id, order_id)
            VALUES (14, NULL, 1, 16, 6)
            """.trimIndent()
        )

        val response = restTemplate.exchange(
            "/adminAnalytics/all",
            HttpMethod.GET,
            adminEntity(),
            AllAnalyticsDTO::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val body = response.body
        assertThat(body).isNotNull
        assertThat(body!!.mostCommonOrder).isNotNull
        assertThat(body.mostCommonOrder).hasSize(2)

        val menuIds = body.mostCommonOrder!!.mapNotNull { it.menuItem.id }
        assertThat(menuIds).containsExactlyInAnyOrder(4L, 16L)
    }
}