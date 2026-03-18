package com.oaknroast.frontend.remote

import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationCreateDTO
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationDTO
import com.oaknroast.frontend.model.CustomizationDTOs.CustomizationUpdateDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CustomizationApiService {

    @GET("customizations/{id}")
    suspend fun getCustomizationById(
        @Path("id") id: Long
    ): Response<CustomizationDTO>

    @GET("customizations")
    suspend fun getAllCustomizations(): Response<List<CustomizationDTO>>

    @GET("customizations")
    suspend fun getCustomizationsByType(
        @Query("type") type: String
    ): Response<List<CustomizationDTO>>

    @GET("customizations/active")
    suspend fun getAllActiveCustomizations(): Response<List<CustomizationDTO>>

    @GET("customizations/active")
    suspend fun getActiveCustomizationsByType(
        @Query("type") type: String
    ): Response<List<CustomizationDTO>>

    @POST("customizations")
    suspend fun addCustomization(
        @Body dto: CustomizationCreateDTO
    ): Response<CustomizationDTO>

    @PUT("customizations/{id}")
    suspend fun updateCustomizationById(
        @Path("id") id: Long,
        @Body dto: CustomizationUpdateDTO
    ): Response<CustomizationDTO>

    @PUT("customizations/{id}/active")
    suspend fun updateCustomizationActiveStatus(
        @Path("id") id: Long
    ): Response<CustomizationDTO>

    @DELETE("customizations/{id}")
    suspend fun deleteCustomization(
        @Path("id") id: Long
    ): Response<Unit>
}