package com.oaknroast.backend.storeInfo.validator

import com.oaknroast.backend.storeInfo.exception.InvalidStoreDataException
import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import org.springframework.stereotype.Service

@Service
class StoreInfoValidator {
    fun validateUpdate(dto: StoreInfoUpdateDTO) {
        if (dto.name != null)
            validateName(dto.name)
        if (dto.address != null)
            validateAddress(dto.address)
        if (dto.openingHours != null)
            validateOpeningHours(dto.openingHours)
        }


    private fun validateName(name: String) {
        if (name.isBlank()) {
            throw InvalidStoreDataException("Name cannot be blank")
        }
    }
    private fun validateAddress(address: String) {
        if (address.isBlank()) {
            throw InvalidStoreDataException("Address cannot be blank")
        }
    }
    private fun validateOpeningHours(openingHours: String) {
        if (openingHours.isBlank()) {
            throw InvalidStoreDataException("Opening hours cannot be blank")
        }
    }
}
