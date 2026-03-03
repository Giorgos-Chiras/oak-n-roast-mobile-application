package com.oaknroast.backend.customization.mapper

import com.oaknroast.backend.customization.DTO.CustomizationCreateDTO
import com.oaknroast.backend.customization.DTO.CustomizationDTO
import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.customization.exception.InvalidCustomizationDataException
import com.oaknroast.backend.customization.model.Customization
import org.springframework.stereotype.Service

@Service
class CustomizationMapper {

    fun toDTO(customization: Customization): CustomizationDTO {
        return CustomizationDTO(customization.id, customization.name,
            customization.price, customization.type.toString(),customization.activeStatus)
    }

    fun toEntity(customization: CustomizationCreateDTO): Customization {
        var name = customization.name
        var price = customization.price
        try{
            var type : CustomizationType = CustomizationType.valueOf(customization.type)
            return Customization(null, name, price, type)

        }
        catch(e : RuntimeException){
            throw InvalidCustomizationDataException("CustomizationType ${customization.type} not found")
        }

    }
}