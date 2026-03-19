package com.oaknroast.backend.storeInfo.validator

import com.oaknroast.backend.storeInfo.exception.InvalidStoreDataException
import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class StoreInfoValidator {
    fun validateUpdate(dto: StoreInfoUpdateDTO) {
        if (dto.name != null)
            validateName(dto.name)
        if (dto.address != null)
            validateAddress(dto.address)
        if (dto.openingHours != null)
            validateOpeningHours(dto.openingHours)
        if (dto.cashbackRate != null)
            validateCashbackRate(dto.cashbackRate!!)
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
    private fun validateCashbackRate(rate: BigDecimal) {
        if (rate <= BigDecimal.ZERO || rate > BigDecimal("100") ) {
            throw InvalidStoreDataException("Cashback must be between 0 and 100")
        }
    }
}
