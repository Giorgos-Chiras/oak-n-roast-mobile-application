package com.oaknroast.backend.customization.validator

import com.oaknroast.backend.customization.DTO.CustomizationCreateDTO
import com.oaknroast.backend.customization.DTO.CustomizationUpdateDTO
import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.customization.exception.InvalidCustomizationDataException
import com.oaknroast.backend.customization.exception.InvalidCustomizationTypeException
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class CustomizationValidator {

    fun validateCustomization(customization: CustomizationCreateDTO) {

        validateName(customization.name)
        validateType(customization.type)
        validatePrice(customization.price)
    }

    fun validateCustomization(customization: CustomizationUpdateDTO) {
        if (customization.name != null)
            validateName(customization.name!!)

        if (customization.type != null)
            validateType(customization.type!!)

        if (customization.price != null)
            validatePrice(customization.price!!)
    }

    fun validatePrice(price: BigDecimal) {
        if (price < BigDecimal.ZERO) {
            throw InvalidCustomizationDataException("Price must be positive")
        }
    }

    fun validateType(type: String) {

        try {
            CustomizationType.valueOf(type)
        } catch (e: RuntimeException) {
            throw InvalidCustomizationTypeException(type)
        }

    }

    fun validateName(name: String) {
        if (name.isBlank()) {
            throw InvalidCustomizationTypeException("Name cannot be blank")
        }
    }
}