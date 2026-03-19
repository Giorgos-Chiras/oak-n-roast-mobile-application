package com.oaknroast.backend.coupons.validator

import com.oaknroast.backend.coupons.DTO.CouponCreateDTO
import com.oaknroast.backend.coupons.DTO.CouponUpdateDTO
import com.oaknroast.backend.coupons.enums.CouponType
import com.oaknroast.backend.coupons.exception.InvalidCouponException
import org.springframework.stereotype.Service
import java.time.LocalDate


@Service
class CouponValidator {

    fun validateCreate(dto: CouponCreateDTO) {
        validateName(dto.name)
        validateType(dto.type)
        validateRedemptionDescription(dto.redemptionDescription)
        validateExpiryDate(dto.expiryDate)
    }

    fun validateUpdate(dto: CouponUpdateDTO) {
        if(dto.name !=null)
            validateName(dto.name)
        if(dto.type != null)
            validateType(dto.type)
        if(dto.redemptionDescription != null)
            validateRedemptionDescription(dto.redemptionDescription)
        dto.expiryDate?.let { validateExpiryDate(it) }
    }

    private fun validateName(name: String) {
        if (name.isBlank()) {
            throw InvalidCouponException("Coupon name cannot be blank")
        }
    }

    private fun validateType(type: String) {
        try{
            CouponType.valueOf(type.uppercase())
        } catch (e: IllegalArgumentException){
            throw InvalidCouponException("Invalid coupon type: $type")
        }

    }

    private fun validateRedemptionDescription(description: String) {
        if (description.isBlank()) {
            throw InvalidCouponException("Redemption description cannot be blank")
        }
    }

    private fun validateExpiryDate(date: LocalDate?) {
        date?.let {
            val today = LocalDate.now()
            if (it.isBefore(today)) {
                throw InvalidCouponException("Expiry date must be today or in the future")
            }
        }
    }
}