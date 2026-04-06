package com.oaknroast.frontend.remote.apiservices

import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface MenuItemApiService {

    @GET("menu-items/{id}")
    suspend fun getMenuItemById(
        @Path("id") id: Long
    ): Response<MenuItemDTO>

    @GET("admin/menu-items")
    suspend fun getAllMenuItems(): Response<List<MenuItemDTO>>

    @GET("admin/menu-items")
    suspend fun getMenuItemsByCategory(
        @Query("category") category: String
    ): Response<List<MenuItemDTO>>

    @GET("menu-items/active")
    suspend fun getAllActiveMenuItems(): Response<List<MenuItemDTO>>

    @GET("menu-items/active")
    suspend fun getActiveMenuItemsByCategory(
        @Query("category") category: String
    ): Response<List<MenuItemDTO>>

    @Multipart
    @POST("admin/menu-items")
    suspend fun createMenuItem(
        @Part("menuItem") menuItem: RequestBody,
        @Part file: MultipartBody.Part? = null
    ): Response<MenuItemDTO>

    @Multipart
    @PUT("admin/menu-items/{id}")
    suspend fun updateMenuItem(
        @Path("id") id: Long?,
        @Part("menuItem") menuItem: RequestBody,
        @Part file: MultipartBody.Part? = null
    ): Response<MenuItemDTO>

    @DELETE("admin/menu-items/{id}")
    suspend fun deleteMenuItem(
        @Path("id") id: Long?
    ): Response<Unit>

    @PUT("admin/menu-items/{id}/customization/add/{customizationType}")
    suspend fun addCustomization(
        @Path("id") id: Long,
        @Path("customizationType") customizationType: String
    ): Response<MenuItemDTO>

    @PUT("admin/menu-items/{id}/customization/remove/{customizationType}")
    suspend fun removeCustomization(
        @Path("id") id: Long,
        @Path("customizationType") customizationType: String
    ): Response<MenuItemDTO>

    @PUT("admin/menu-items/{id}/active")
    suspend fun toggleActiveStatus(
        @Path("id") id: Long?
    ): Response<MenuItemDTO>
}