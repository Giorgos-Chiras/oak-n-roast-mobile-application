package com.oaknroast.backend.coupons.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.oaknroast.backend.cashback.dto.request.QrPayload
import com.oaknroast.backend.coupons.DTO.*
import com.oaknroast.backend.coupons.enums.CouponType
import com.oaknroast.backend.coupons.exception.CouponNotFoundException
import com.oaknroast.backend.coupons.exception.InvalidCouponException
import com.oaknroast.backend.coupons.exception.UserCouponNotFound
import com.oaknroast.backend.coupons.mapper.CouponMapper
import com.oaknroast.backend.coupons.mapper.UserCouponMapper
import com.oaknroast.backend.coupons.model.Coupon
import com.oaknroast.backend.coupons.model.CouponTransaction
import com.oaknroast.backend.coupons.repository.CouponRepository
import com.oaknroast.backend.coupons.repository.CouponTransactionRepository
import com.oaknroast.backend.coupons.repository.UserCouponRepository
import com.oaknroast.backend.coupons.validator.CouponValidator
import com.oaknroast.backend.services.CurrentUserService
import com.oaknroast.backend.user.exception.UserNotFoundException
import com.oaknroast.backend.user.model.User
import com.oaknroast.backend.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime


@Service
class CouponServiceImpl(
    private val couponRepository: CouponRepository,
    private val couponMapper: CouponMapper,
    private val couponValidator: CouponValidator,
    private val userRepository: UserRepository,
    private val userCouponRepository: UserCouponRepository,
    private val couponTransactionRepository: CouponTransactionRepository,
    private val userCouponMapper: UserCouponMapper,
    private val currentUserService: CurrentUserService,
    private val objectMapper: ObjectMapper
) : CouponService {

    private fun getEntityById(id: Long): Coupon {
        return couponRepository.findById(id)
            .orElseThrow { CouponNotFoundException(id) }
    }

    @Transactional(readOnly = true)
    override fun getCouponById(id: Long): CouponDTO {
        val coupon = getEntityById(id)
        return couponMapper.toDTO(coupon)
    }

    @Transactional(readOnly = true)
    override fun getAllCoupons(): List<CouponDTO> {
        return couponRepository.findAll().map { couponMapper.toDTO(it) }
    }

    @Transactional
    override fun createCoupon(dto: CouponCreateDTO): CouponDTO {
        couponValidator.validateCreate(dto)
        val coupon = couponMapper.toEntity(dto)
        val saved = couponRepository.save(coupon)
        return couponMapper.toDTO(saved)
    }

    @Transactional
    override fun updateCoupon(id: Long, dto: CouponUpdateDTO): CouponDTO {
        couponValidator.validateUpdate(dto)
        val existing = getEntityById(id)

        dto.name?.let { existing.name = it }
        dto.type?.let { existing.type = CouponType.valueOf(it) }
        dto.description?.let { existing.description = it }
        dto.redemptionDescription?.let { existing.redemptionDescription = it }
        dto.expiryDate?.let { existing.expiryDate = it }

        couponRepository.save(existing)

        val updatedEntity = getEntityById(id)
        return couponMapper.toDTO(updatedEntity)
    }

    override fun deleteCoupon(id: Long) {
        val coupon = getEntityById(id)
        try {
            couponRepository.delete(coupon)
            couponRepository.flush()
        } catch (e: Exception) {
            val freshCoupon = getEntityById(id)
            freshCoupon.valid = false
            couponRepository.save(freshCoupon)
        }
    }

    @Transactional
    override fun toggleCouponValidity(id: Long): CouponDTO {
        val coupon = getEntityById(id)
        coupon.valid = !coupon.valid
        couponRepository.save(coupon)
        return couponMapper.toDTO(coupon)
    }

    @Transactional(readOnly = true)
    override fun getValidCoupons(): List<CouponDTO> {
        return couponRepository.findAllByValidTrue()
            .map { couponMapper.toDTO(it) }
    }


    @Transactional(readOnly = true)
    override fun getUserCoupons(userId: Long, redeemed: Boolean?): List<UserCouponDTO> {
        if (!userRepository.existsById(userId)) {
            throw UserNotFoundException("User not found")
        }

        currentUserService.verifyCustomerOwnershipOrThrow(userId)

        val userCoupons = if (redeemed == null) {
            userCouponRepository.findAllByUserId(userId)
        } else {
            userCouponRepository.findAllByUserIdAndRedeemed(userId, redeemed)
        }

        val dtos = mutableListOf<UserCouponDTO>()
        for (userCoupon in userCoupons) {
            dtos.add(userCouponMapper.toDTO(userCoupon))
        }
        return dtos
    }

    @Transactional
    override fun assignCouponToUser(userId: Long, couponId: Long): UserCouponDTO {
        val user = userRepository.findById(userId).orElseThrow { UserNotFoundException("User not found") }
        val coupon = couponRepository.findById(couponId).orElseThrow { CouponNotFoundException(couponId) }

        if (!coupon.valid) {
            throw InvalidCouponException("Coupon is not valid")
        }
        if (coupon.expiryDate != null && coupon.expiryDate!!.isBefore(LocalDate.now())) {
            throw InvalidCouponException("Coupon has expired")
        }
        if (userCouponRepository.existsByUserIdAndCouponId(userId, couponId)) {
            throw InvalidCouponException("Coupon already assigned to this user")
        }

        val userCoupon = userCouponMapper.toEntity(coupon, user)
        val saved = userCouponRepository.save(userCoupon)

        recordTransaction(coupon, user)

        return userCouponMapper.toDTO(saved)
    }

    override fun lookupCouponByQr(request: CouponLookupByQrRequest): CouponLookupResponse {
        val userCouponId = resolveUserCouponIdFromQr(request.qrCodeData)

        val userCoupon = userCouponRepository.findById(userCouponId)
            .orElseThrow { UserCouponNotFound(userCouponId) }

        val coupon = userCoupon.coupon

        return CouponLookupResponse(
            userCouponId = userCoupon.id ?: throw IllegalStateException("UserCoupon ID is missing"),
            couponId = coupon.id ?: throw IllegalStateException("Coupon ID is missing"),
            couponName = coupon.name,
            customerName = userCoupon.user.fullName,
            userId = userCoupon.user.id ?: throw IllegalStateException("User ID is missing"),
            redeemed = userCoupon.redeemed,
            redeemedAt = userCoupon.redeemedAt?.toString(),
            valid = coupon.valid,
            expiryDate = coupon.expiryDate?.toString(),
            description = coupon.description,
            redemptionDescription = coupon.redemptionDescription
        )
    }

    @Transactional
    override fun redeemUserCoupon(userId: Long, userCouponId: Long): UserCouponDTO {
        val userCoupon = userCouponRepository.findById(userCouponId)
            .orElseThrow { UserCouponNotFound(userCouponId) }

        // Verify ownership
        if (userCoupon.user.id != userId) {
            throw IllegalArgumentException("Coupon does not belong to this user")
        }

        if (userCoupon.redeemed) {
            throw InvalidCouponException("Coupon already redeemed")
        }

        val coupon = userCoupon.coupon
        if (!coupon.valid) {
            throw InvalidCouponException("Coupon is no longer valid")
        }
        if (coupon.expiryDate != null && coupon.expiryDate!!.isBefore(LocalDate.now())) {
            throw InvalidCouponException("Coupon has expired")
        }

        val cyprusTime = java.time.ZonedDateTime.now(
            java.time.ZoneId.of("Europe/Nicosia")
        )

        // Mark redeemed
        userCoupon.redeemed = true
        userCoupon.redeemedAt = cyprusTime.toLocalDateTime()
        val savedCoupon = userCouponRepository.save(userCoupon)

        recordTransaction(coupon, userCoupon.user)

        return userCouponMapper.toDTO(savedCoupon)
    }

    override fun getUserCouponById(userCouponId: Long): UserCouponDTO {
        val userCoupon = userCouponRepository.findById(userCouponId)
            .orElseThrow { UserCouponNotFound(userCouponId) }
        return userCouponMapper.toDTO(userCoupon)
    }

    private fun recordTransaction(coupon: Coupon, user: User) {
        val transaction = CouponTransaction(
            coupon = coupon,
            user = user,
            timestamp = LocalDateTime.now(),
        )
        couponTransactionRepository.save(transaction)
    }

    private fun resolveUserCouponIdFromQr(qrCodeData: String): Long {
        val cleanedQr = qrCodeData.trim()

        if (cleanedQr.isBlank()) {
            throw InvalidCouponException("QR code data is required")
        }

        val payload = try {
            objectMapper.readValue(cleanedQr, QrPayload::class.java)
        } catch (ex: Exception) {
            throw InvalidCouponException("Invalid QR code format")
        }

        if (payload.type != "coupon") {
            throw InvalidCouponException("QR code is not a coupon QR")
        }

        return payload.userCouponId
            ?: throw InvalidCouponException("Coupon QR is missing userCouponId")
    }


}