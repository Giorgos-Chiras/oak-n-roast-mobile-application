package com.oaknroast.backend.coupons.controller

import com.oaknroast.backend.UserAndAuth.user.exception.UserNotFoundException
import com.oaknroast.backend.coupons.DTO.CouponCreateDTO
import com.oaknroast.backend.coupons.DTO.CouponDTO
import com.oaknroast.backend.coupons.DTO.CouponUpdateDTO
import com.oaknroast.backend.coupons.DTO.UserCouponDTO
import com.oaknroast.backend.coupons.exception.CouponNotFoundException
import com.oaknroast.backend.coupons.exception.InvalidCouponException
import com.oaknroast.backend.coupons.exception.UserCouponNotFound
import com.oaknroast.backend.coupons.service.CouponService
import com.oaknroast.backend.services.QrCodeService
import com.oaknroast.backend.UserAndAuth.user.model.User
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
@RequestMapping("/coupons")
class CouponController(
    private val couponService: CouponService,
    private val qrCodeService: QrCodeService
) {

    @GetMapping
    fun getAllCoupons(): ResponseEntity<List<CouponDTO>> {
        val coupons = couponService.getAllCoupons()
        return ResponseEntity.ok(coupons)
    }

    @GetMapping("/valid")
    fun getValidCoupons(): ResponseEntity<List<CouponDTO>> {
        val coupons = couponService.getValidCoupons()
        return ResponseEntity.ok(coupons)
    }

    @GetMapping("/{id}")
    fun getCouponById(@PathVariable id: Long): ResponseEntity<CouponDTO> {
        val coupon = couponService.getCouponById(id)
        return ResponseEntity.ok(coupon)
    }

    @PostMapping
    fun createCoupon(@RequestBody dto: CouponCreateDTO): ResponseEntity<CouponDTO> {
        val created = couponService.createCoupon(dto)
        return ResponseEntity.status(HttpStatus.CREATED).body(created)
    }

    @PutMapping("/{id}")
    fun updateCoupon(
        @PathVariable id: Long,
        @RequestBody dto: CouponUpdateDTO
    ): ResponseEntity<CouponDTO> {
        val updated = couponService.updateCoupon(id, dto)
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping("/{id}")
    fun deleteCoupon(@PathVariable id: Long): ResponseEntity<Unit> {
        couponService.deleteCoupon(id)
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/{id}/toggle-validity")
    fun toggleCouponValidity(@PathVariable id: Long): ResponseEntity<CouponDTO> {
        val updated = couponService.toggleCouponValidity(id)
        return ResponseEntity.ok(updated)
    }
    @PostMapping("/users/{userId}/coupons/{couponId}")
    fun assignCouponToUser(
        @PathVariable userId: Long,
        @PathVariable couponId: Long
    ): ResponseEntity<UserCouponDTO> {
        val userCoupon = couponService.assignCouponToUser(userId, couponId)
        return ResponseEntity.status(HttpStatus.CREATED).body(userCoupon)
    }

    @GetMapping("/users/{userId}/coupons")
    fun getUserCoupons(
        @PathVariable userId: Long,
        @RequestParam(required = false) redeemed: Boolean?
    ): ResponseEntity<List<UserCouponDTO>> {
        val coupons = couponService.getUserCoupons(userId, redeemed)
        return ResponseEntity.ok(coupons)
    }

    @PostMapping("/users/{userId}/coupons/{userCouponId}/redeem")
    fun redeemUserCoupon(
        @PathVariable userId: Long,
        @PathVariable userCouponId: Long
    ): ResponseEntity<UserCouponDTO> {
        val redeemed = couponService.redeemUserCoupon(userId, userCouponId)
        return ResponseEntity.ok(redeemed)
    }

    @GetMapping("/{userCouponId}/qr", produces = [MediaType.IMAGE_PNG_VALUE])
    fun generateQrCode(@PathVariable userCouponId: Long): ResponseEntity<ByteArray> {
        couponService.getUserCouponById(userCouponId)

        val viewUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/coupons/user/{userCouponId}")
            .buildAndExpand(userCouponId)
            .toUriString()

        val qrImage = qrCodeService.generateQrCode(viewUrl)
        val headers = HttpHeaders().apply {
            contentType = MediaType.IMAGE_PNG
            contentLength = qrImage.size.toLong()
        }
        return ResponseEntity.ok().headers(headers).body(qrImage)
    }

    @GetMapping("user/{userCouponId}")
    fun viewUserCoupon(@PathVariable userCouponId: Long): ResponseEntity<UserCouponDTO> {
        val userCoupon = couponService.getUserCouponById(userCouponId)
        return ResponseEntity.ok(userCoupon)
    }


    @PostMapping("/{userCouponId}/redeem")
    fun redeemUserCoupon(@PathVariable userCouponId: Long): ResponseEntity<UserCouponDTO> {
        val userCoupon = couponService.getUserCouponById(userCouponId)
        val redeemed = couponService.redeemUserCoupon(userCoupon.userId, userCouponId)
        return ResponseEntity.ok(redeemed)
    }

}

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(CouponNotFoundException::class)
    fun handleNotFound(ex: CouponNotFoundException): ResponseEntity<Map<String, String>> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(mapOf("error" to ex.message!!))
    }

    @ExceptionHandler(UserCouponNotFound::class)
    fun handleNotFound(ex: UserCouponNotFound): ResponseEntity<Map<String, String>> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(mapOf("error" to ex.message!!))
    }

    @ExceptionHandler(InvalidCouponException::class)
    fun handleInvalid(ex: InvalidCouponException): ResponseEntity<Map<String, String>> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(mapOf("error" to ex.message!!))
    }

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ResponseEntity<Map<String, String>> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mapOf("error" to ex.message!!))
    }
}