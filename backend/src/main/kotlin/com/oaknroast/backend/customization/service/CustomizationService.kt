package com.oaknroast.backend.customization.service

import com.oaknroast.backend.customization.DTO.CustomizationCreateDTO
import com.oaknroast.backend.customization.DTO.CustomizationDTO
import com.oaknroast.backend.customization.DTO.CustomizationUpdateDTO
import com.oaknroast.backend.customization.model.Customization

interface CustomizationService {

    fun getEntityById(id: Long): Customization
    fun getCustomizationById(id: Long): CustomizationDTO
    fun getCustomizationsByType(type: String): List<CustomizationDTO>
    fun getAllCustomizations(): List<CustomizationDTO>
    fun getActiveCustomizationsByType(type: String): List<CustomizationDTO>
    fun getAllActiveCustomizations(): List<CustomizationDTO>
    fun addCustomization(dto: CustomizationCreateDTO): CustomizationDTO
    fun updateCustomization(id: Long, dto: CustomizationUpdateDTO): CustomizationDTO
    fun changeActiveStatus(id: Long): CustomizationDTO
    fun deleteCustomization(id: Long)
}
