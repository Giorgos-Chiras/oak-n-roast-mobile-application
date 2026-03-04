package com.oaknroast.backend.customization.service

import com.oaknroast.backend.customization.DTO.CustomizationCreateDTO
import com.oaknroast.backend.customization.DTO.CustomizationDTO
import com.oaknroast.backend.customization.DTO.CustomizationUpdateDTO
import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.customization.exception.CustomizationNotFoundException
import com.oaknroast.backend.customization.mapper.CustomizationMapper
import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.customization.repository.CustomizationRepository
import com.oaknroast.backend.customization.validator.CustomizationValidator
import org.springframework.stereotype.Service

@Service
class CustomizationServiceImpl(
    private val repository: CustomizationRepository,
    private val mapper: CustomizationMapper,
    private val validator: CustomizationValidator
) : CustomizationService {

    override fun getEntityById(id: Long) :Customization{
        return repository.findCustomizationById(id).orElseThrow {
            CustomizationNotFoundException(id)
        }
    }
    override fun getCustomizationById(id: Long): CustomizationDTO {
        var customization: Customization = getEntityById(id)

        return mapper.toDTO(customization)

    }

    override fun getCustomizationsByType(type: String): List<CustomizationDTO> {
        var filteredType = type.trim().uppercase()
        validator.validateType(filteredType)

        return repository.findCustomizationsByType(CustomizationType.valueOf(filteredType)).map { mapper.toDTO(it) }

    }


    override fun getActiveCustomizationsByType(type: String): List<CustomizationDTO> {

        return getCustomizationsByType(type).filter { it.activeStatus }
    }

    override fun getAllActiveCustomizations(): List<CustomizationDTO> {

        return getAllCustomizations().filter { it.activeStatus }
    }

    override fun getAllCustomizations(): List<CustomizationDTO> {

        return repository.findAll().map { mapper.toDTO(it) }
    }

    override fun addCustomization(dto: CustomizationCreateDTO): CustomizationDTO {
        validator.validateCustomization(dto)
        var entity: Customization = mapper.toEntity(dto)
        var savedEntity: Customization = repository.save(entity)
        return mapper.toDTO(savedEntity)

    }

    override fun updateCustomization(id: Long, dto: CustomizationUpdateDTO): CustomizationDTO {
        var customization: Customization = repository.findCustomizationById(id).orElseThrow {
            CustomizationNotFoundException(id)
        }
        if (dto.name == null)
            dto.name = customization.name
        else
            customization.name = dto.name!!

        if (dto.price == null)
            dto.price = customization.price
        else
            customization.price = dto.price!!

        if (dto.type == null)
            dto.type = customization.type.toString()
        else
            customization.type = CustomizationType.valueOf(dto.type!!.uppercase())

        validator.validateCustomization(dto)

        return mapper.toDTO(repository.save(customization))
    }

    override fun changeActiveStatus(id: Long) : CustomizationDTO{
        var customization: Customization = repository.findCustomizationById(id).orElseThrow {
            CustomizationNotFoundException(id)
        }

        customization.activeStatus = !customization.activeStatus
        val savedEntity = repository.save(customization)
        return mapper.toDTO(savedEntity)
    }

    override fun deleteCustomization(id: Long) {
        var customization: Customization = repository.findCustomizationById(id).orElseThrow {
            CustomizationNotFoundException(id)
        }
        try {
            repository.delete(customization)
        } catch (e: Exception) {
            customization.activeStatus = false
            repository.save(customization)
        }
    }


}