package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationCreateDTO
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationUpdateDTO
import retrofit2.Response
import retrofit2.http.*

interface CustomizationApiService {

    @GET("customizations/{id}")
    suspend fun getCustomizationById(
        @Path("id") id: Long
    ): Response<CustomizationDTO>

    @GET("admin/customizations")
    suspend fun getAllCustomizations(): Response<List<CustomizationDTO>>

    @GET("admin/customizations")
    suspend fun getCustomizationsByType(
        @Query("type") type: String
    ): Response<List<CustomizationDTO>>

    @GET("customizations")
    suspend fun getAllActiveCustomizations(): Response<List<CustomizationDTO>>

    @GET("customizations")
    suspend fun getActiveCustomizationsByType(
        @Query("type") type: String
    ): Response<List<CustomizationDTO>>

    @POST("admin/customizations")
    suspend fun addCustomization(
        @Body dto: CustomizationCreateDTO
    ): Response<CustomizationDTO>

    @PUT("admin/customizations/{id}")
    suspend fun updateCustomizationById(
        @Path("id") id: Long,
        @Body dto: CustomizationUpdateDTO
    ): Response<CustomizationDTO>

    @PUT("admin/customizations/{id}/active")
    suspend fun updateCustomizationActiveStatus(
        @Path("id") id: Long
    ): Response<CustomizationDTO>

    @DELETE("admin/customizations/{id}")
    suspend fun deleteCustomization(
        @Path("id") id: Long
    ): Response<Unit>
}