package com.oaknroast.backend.storeInfo.mapper

import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.enums.StoreStatusOverride
import com.oaknroast.backend.storeInfo.model.StoreInfo
import org.springframework.stereotype.Service

@Service
class StoreInfoMapper {

    fun toDTO(
        storeInfo: StoreInfo,
        effectiveClosed: Boolean,
        effectiveOverride: StoreStatusOverride
    ): StoreInfoDTO {
        return StoreInfoDTO(
            id = storeInfo.id,
            name = storeInfo.name,
            address = storeInfo.address,
            openingHours = storeInfo.openingHours,
            cashbackRate = storeInfo.cashbackRate,
            phoneNumber = storeInfo.phoneNumber,
            emailAddress = storeInfo.emailAddress,
            isClosed = effectiveClosed,
            statusOverride = effectiveOverride
        )
    }

    fun toEntity(dto: StoreInfoDTO): StoreInfo {
        return StoreInfo(
            id = dto.id,
            name = dto.name,
            address = dto.address,
            openingHours = dto.openingHours,
            cashbackRate = dto.cashbackRate,
            phoneNumber = dto.phoneNumber,
            emailAddress = dto.emailAddress,
            statusOverride = dto.statusOverride,
            overrideDate = null
        )
    }
}