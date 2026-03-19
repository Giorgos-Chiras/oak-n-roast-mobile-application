package com.oaknroast.backend.storeInfo.mapper

import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.model.StoreInfo
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class StoreInfoMapper {
    fun toDTO(storeInfo: StoreInfo): StoreInfoDTO {
        val id: Long? = storeInfo.id
        val name: String? = storeInfo.name
        val address: String? = storeInfo.address
        val openingHours: String? = storeInfo.openingHours
        val cashbackRate: BigDecimal = storeInfo.cashbackRate
        return StoreInfoDTO(id, name, address, openingHours, cashbackRate)
    }

    fun toEntity(dto: StoreInfoDTO): StoreInfo {
        return StoreInfo(
            id = null,
            name = dto.name,
            address = dto.address,
            openingHours = dto.openingHours,
            cashbackRate = dto.cashbackRate

        )
    }
}