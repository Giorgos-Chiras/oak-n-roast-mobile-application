package com.oaknroast.backend.coupons.mapper

import com.oaknroast.backend.coupons.DTO.CouponCreateDTO
import com.oaknroast.backend.coupons.DTO.CouponDTO
import com.oaknroast.backend.coupons.enums.CouponType
import com.oaknroast.backend.coupons.model.Coupon
import org.springframework.stereotype.Service

@Service
class CouponMapper {

    fun toDTO(coupon: Coupon): CouponDTO {
        return CouponDTO(
            id = coupon.id!!,
            name = coupon.name,
            description = coupon.description,
            type = coupon.type,
            redemptionDescription = coupon.redemptionDescription,
            valid = coupon.valid,
            expiryDate = coupon.expiryDate,
        )
    }

    fun toEntity(dto: CouponCreateDTO): Coupon {
        return Coupon(
            id = null,
            name = dto.name,
            description = dto.description,
            type = CouponType.valueOf(dto.type),
            redemptionDescription = dto.redemptionDescription,
            valid = dto.valid,
            expiryDate = dto.expiryDate
        )
    }

}