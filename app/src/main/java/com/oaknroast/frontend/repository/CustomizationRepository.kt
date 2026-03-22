package com.oaknroast.frontend.repository


import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationCreateDTO
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationUpdateDTO
import com.oaknroast.frontend.remote.CustomizationApiService
import com.oaknroast.frontend.remote.RetrofitClient

import com.oaknroast.frontend.remote.safeApiCall
import com.oaknroast.frontend.remote.safeApiCallUnit

class CustomizationRepository(
    private val api: CustomizationApiService = RetrofitClient.customizationApi
) {

    suspend fun getCustomizationById(id: Long): Result<CustomizationDTO> =
        safeApiCall { api.getCustomizationById(id) }

    suspend fun getAllCustomizations(): Result<List<CustomizationDTO>> =
        safeApiCall { api.getAllCustomizations() }

    suspend fun getCustomizationsByType(type: String): Result<List<CustomizationDTO>> =
        safeApiCall { api.getCustomizationsByType(type) }

    suspend fun getAllActiveCustomizations(): Result<List<CustomizationDTO>> =
        safeApiCall { api.getAllActiveCustomizations() }

    suspend fun getActiveCustomizationsByType(type: String): Result<List<CustomizationDTO>> =
        safeApiCall { api.getActiveCustomizationsByType(type) }

    suspend fun addCustomization(dto: CustomizationCreateDTO): Result<CustomizationDTO> =
        safeApiCall { api.addCustomization(dto) }

    suspend fun updateCustomizationById(
        id: Long,
        dto: CustomizationUpdateDTO
    ): Result<CustomizationDTO> =
        safeApiCall { api.updateCustomizationById(id, dto) }

    suspend fun updateCustomizationActiveStatus(id: Long): Result<CustomizationDTO> =
        safeApiCall { api.updateCustomizationActiveStatus(id) }

    suspend fun deleteCustomization(id: Long): Result<Unit> =
        safeApiCallUnit { api.deleteCustomization(id) }
}