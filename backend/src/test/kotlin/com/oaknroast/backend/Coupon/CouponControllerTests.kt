package com.oaknroast.backend.Coupon

import com.oaknroast.backend.coupons.DTO.CouponCreateDTO
import com.oaknroast.backend.coupons.DTO.CouponDTO
import com.oaknroast.backend.coupons.DTO.CouponUpdateDTO
import com.oaknroast.backend.coupons.DTO.UserCouponDTO
import com.oaknroast.backend.coupons.enums.CouponType
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.client.getForEntity
import org.springframework.http.*
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.context.jdbc.SqlMergeMode
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Sql(
    scripts = [
        "/sql/clean.sql",
        "/sql/insert_users.sql",
        "/sql/insert_coupons.sql",
        "/sql/insert_user_coupons.sql",
        "/sql/insert_coupon_transactions.sql",
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class CouponControllerTests {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    // ---------- Data verification ----------
    @Test
    fun testDataInserted() {
        val couponCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM coupons", Int::class.java)
        assertThat(couponCount).isEqualTo(6)

        val userCouponCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users_coupons", Int::class.java)
        assertThat(userCouponCount).isEqualTo(8)

        val transactionCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM coupon_transactions", Int::class.java)
        assertThat(transactionCount).isEqualTo(10)
    }

    // ---------- GET /api/coupons ----------
    @Test
    fun shouldGetAllCoupons() {
        val response = restTemplate.getForEntity("/coupons", Array<CouponDTO>::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
        assertThat(response.body!!.size).isEqualTo(6)
    }

    @Test
    fun shouldGetValidCoupons() {
        val response = restTemplate.getForEntity("/coupons/valid", Array<CouponDTO>::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
        assertThat(response.body!!.all { it.valid }).isTrue()
        assertThat(response.body!!.size).isEqualTo(5)
    }

    @Test
    fun shouldGetCouponById() {
        val response = restTemplate.getForEntity("/coupons/1", String::class.java)
        println("Status: ${response.statusCode}")
        println("Body: ${response.body}")
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
    }

    @Test
    fun shouldReturnNotFoundWhenCouponDoesNotExist() {
        val response = restTemplate.getForEntity("/coupons/999", String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(scripts = ["/sql/clean.sql"], executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    fun shouldCreateCoupon() {
        val createDto = CouponCreateDTO(
            name = "New Year Deal",
            description = "Celebrate with 15% off",
            type = "PERCENTAGE",
            redemptionDescription = "15% discount on all drinks",
            valid = true,
            expiryDate = LocalDate.of(2036, 5, 31)
        )

        // POST to create
        val postResponse = restTemplate.postForEntity("/coupons", createDto, CouponDTO::class.java)
        assertThat(postResponse.statusCode).isEqualTo(HttpStatus.CREATED)
        val created = postResponse.body!!
        assertThat(created.id).isNotNull()
        assertThat(created.name).isEqualTo(createDto.name)
        assertThat(created.description).isEqualTo(createDto.description)
        assertThat(created.type.toString()).isEqualTo(createDto.type)
        assertThat(created.redemptionDescription).isEqualTo(createDto.redemptionDescription)
        assertThat(created.valid).isEqualTo(createDto.valid)
        assertThat(created.expiryDate).isEqualTo(createDto.expiryDate)

        // GET to retrieve
        val getResponse = restTemplate.getForEntity("/coupons/${created.id}", CouponDTO::class.java)
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.OK)
        val retrieved = getResponse.body!!
        assertThat(retrieved).usingRecursiveComparison().isEqualTo(created)
    }

    @Test
    fun shouldReturnBadRequestWhenCreatingInvalidCoupon() {
        val invalidDto = CouponCreateDTO(
            name = "",
            description = "Empty name",
            type = "PERCENTAGE",
            redemptionDescription = "desc",
            valid = true,
            expiryDate = LocalDate.now().minusDays(1)
        )
        val response = restTemplate.postForEntity("/coupons", invalidDto, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun shouldUpdateCoupon() {
        val updateDto = CouponUpdateDTO(
            name = "Updated Name",
            description = "Updated description",
            type = "FIXED",
            redemptionDescription = "Updated redemption",
            expiryDate = LocalDate.of(2026, 12, 31)
        )
        val requestEntity = HttpEntity(updateDto)
        val response = restTemplate.exchange("/coupons/1", HttpMethod.PUT, requestEntity, CouponDTO::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val updated = response.body!!
        assertThat(updated.name).isEqualTo("Updated Name")
        assertThat(updated.description).isEqualTo("Updated description")
        assertThat(updated.type).isEqualTo(CouponType.FIXED)
        assertThat(updated.redemptionDescription).isEqualTo("Updated redemption")
        assertThat(updated.expiryDate).isEqualTo(LocalDate.of(2026, 12, 31))

        // verify type was updated (if your logic allows it)
        val dbType = jdbcTemplate.queryForObject("SELECT type FROM coupons WHERE id = 1", String::class.java)
        assertThat(dbType).isEqualTo("FIXED")
    }

    @Test
    fun shouldPartiallyUpdateCoupon() {
        val updateDto = CouponUpdateDTO(
            name = null,
            description = "Only description changed",
            type = null,
            redemptionDescription = null,
            expiryDate = null
        )
        val requestEntity = HttpEntity(updateDto)
        val response = restTemplate.exchange("/coupons/1", HttpMethod.PUT, requestEntity, CouponDTO::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val updated = response.body!!
        assertThat(updated.name).isEqualTo("10% Off Any Drink") // unchanged
        assertThat(updated.description).isEqualTo("Only description changed")
        assertThat(updated.type).isEqualTo(CouponType.PERCENTAGE) // unchanged
    }

    @Test
    fun shouldReturnNotFoundWhenUpdatingNonExistentCoupon() {
        val updateDto = CouponUpdateDTO(
            name = "Test",
            description = null,
            type = null,
            redemptionDescription = null,
            expiryDate = null
        )
        val requestEntity = HttpEntity(updateDto)
        val response = restTemplate.exchange("/coupons/999", HttpMethod.PUT, requestEntity, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldSoftDeleteCouponWhenReferenced() {
        val response = restTemplate.exchange("/coupons/1", HttpMethod.DELETE, null, Void::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

        val valid = jdbcTemplate.queryForObject("SELECT valid FROM coupons WHERE id = 1", Boolean::class.java)
        if (valid != null) {
            assertThat(valid).isFalse()
        }
    }

    @Test
    fun shouldPhysicallyDeleteCouponWhenNotReferenced() {
        jdbcTemplate.update("INSERT INTO coupons (id, name, description, type, redemption_description, valid, expiry_date) VALUES (100, 'Test', 'desc', 'PERCENTAGE', 'redeem', true, null)")
        val response = restTemplate.exchange("/coupons/100", HttpMethod.DELETE, null, Void::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.NO_CONTENT)

        val count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM coupons WHERE id = 100", Int::class.java)
        assertThat(count).isEqualTo(0)
    }

    @Test
    fun shouldReturnNotFoundWhenDeletingNonExistentCoupon() {
        val response = restTemplate.exchange("/coupons/999", HttpMethod.DELETE, null, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldToggleValidity() {
        // Initially valid
        var valid = jdbcTemplate.queryForObject("SELECT valid FROM coupons WHERE id = 1", Boolean::class.java)
        assertThat(valid).isTrue()

        val response = restTemplate.exchange("/coupons/1/toggle-validity", HttpMethod.PUT, null, CouponDTO::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.valid).isFalse()

        valid = jdbcTemplate.queryForObject("SELECT valid FROM coupons WHERE id = 1", Boolean::class.java)
        assertThat(valid).isFalse()
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = [
            "/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_coupons.sql",
        ],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun shouldAssignCouponToUser() {
        val response = restTemplate.postForEntity("/coupons/users/1/coupons/2", null, UserCouponDTO::class.java)
        System.out.println(response.body)
        System.out.println(response.statusCode)
        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        val userCoupon = response.body!!
        assertThat(userCoupon.userId).isEqualTo(1L)
        assertThat(userCoupon.couponId).isEqualTo(2L)
        assertThat(userCoupon.redeemed).isFalse()

        val exists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM users_coupons WHERE user_id = 1 AND coupon_id = 2",
            Int::class.java
        )
        assertThat(exists).isEqualTo(1)

        val txCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM coupon_transactions WHERE coupon_id = 2 AND user_id = 1",
            Int::class.java
        )
        assertThat(txCount).isEqualTo(1)
    }

    @Test
    fun shouldReturnBadRequestWhenAssigningDuplicateCoupon() {
        // user 1 already has coupon 1
        val response = restTemplate.postForEntity("/coupons/users/1/coupons/1", null, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun shouldReturnBadRequestWhenAssigningInvalidOrExpiredCoupon() {
        var response = restTemplate.postForEntity("/coupons/users/1/coupons/5", null, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)

        response = restTemplate.postForEntity("/coupons/users/1/coupons/4", null, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun shouldGetUserCoupons() {
        val response = restTemplate.getForEntity("/coupons/users/1/coupons", Array<UserCouponDTO>::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val coupons = response.body!!
        assertThat(coupons.size).isEqualTo(4)
    }

    @Test
    fun shouldGetUserCouponsFilteredByRedeemed() {
        val redeemedTrue =
            restTemplate.getForEntity("/coupons/users/1/coupons?redeemed=true", Array<UserCouponDTO>::class.java)
        assertThat(redeemedTrue.body!!.all { it.redeemed }).isTrue()
        assertThat(redeemedTrue.body!!.size).isEqualTo(0)

        val redeemedFalse =
            restTemplate.getForEntity("/coupons/users/1/coupons?redeemed=false", Array<UserCouponDTO>::class.java)
        assertThat(redeemedFalse.body!!.all { !it.redeemed }).isTrue()
        assertThat(redeemedFalse.body!!.size).isEqualTo(4)
    }

    @Test
    fun shouldReturnNotFoundWhenUserDoesNotExist() {
        val response = restTemplate.getForEntity("/coupons/users/999/coupons", String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
    @Sql(
        scripts = [
            "/sql/clean.sql",
            "/sql/insert_users.sql",
            "/sql/insert_coupons.sql",
            "/sql/insert_user_coupons.sql",
        ],
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
    )
    fun shouldRedeemUserCoupon() {

        val response = restTemplate.postForEntity("/coupons/users/1/coupons/1/redeem", null, UserCouponDTO::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        val redeemed = response.body!!
        assertThat(redeemed.redeemed).isTrue()
        assertThat(redeemed.redeemedAt).isNotNull()

        val dbRedeemed =
            jdbcTemplate.queryForObject("SELECT redeemed FROM users_coupons WHERE id = 1", Boolean::class.java)
        assertThat(dbRedeemed).isTrue()

        // transaction should have been recorded
        val txCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM coupon_transactions WHERE coupon_id = 1 AND user_id = 1 AND timestamp > NOW() - INTERVAL 1 MINUTE",
            Int::class.java
        )
        assertThat(txCount).isEqualTo(1)

    }

    @Test
    fun shouldReturnBadRequestWhenRedeemingAlreadyRedeemed() {
        val response = restTemplate.postForEntity("/coupons/users/2/coupons/2/redeem", null, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun shouldReturnNotFoundWhenUserCouponDoesNotExist() {
        val response = restTemplate.postForEntity("/coupons/users/1/coupons/999/redeem", null, String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun shouldGenerateQrCode() {
        val response = restTemplate.getForEntity("/coupons/1/qr", ByteArray::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.headers.contentType).isEqualTo(MediaType.IMAGE_PNG)
        assertThat(response.body).isNotEmpty
    }

    @Test
    fun shouldReturnNotFoundWhenGeneratingQrForNonExistentUserCoupon() {
        val response = restTemplate.getForEntity("/coupons/999/qr", String::class.java)
        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }


}