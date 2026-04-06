package com.oaknroast.frontend.repository

import com.google.gson.Gson
import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemUpdateDTO
import com.oaknroast.frontend.remote.apiservices.MenuItemApiService
import com.oaknroast.frontend.remote.safeApiCall
import com.oaknroast.frontend.remote.safeApiCallUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File


class MenuItemRepository(
    private val api: MenuItemApiService
) {

    suspend fun getMenuItemById(id: Long): Result<MenuItemDTO> =
        safeApiCall { api.getMenuItemById(id) }

    suspend fun getAllMenuItems(): Result<List<MenuItemDTO>> =
        safeApiCall { api.getAllMenuItems() }

    suspend fun getMenuItemsByCategory(category: String): Result<List<MenuItemDTO>> =
        safeApiCall { api.getMenuItemsByCategory(category) }

    suspend fun getAllActiveMenuItems(): Result<List<MenuItemDTO>> =
        safeApiCall { api.getAllActiveMenuItems() }

    suspend fun getActiveMenuItemsByCategory(category: String): Result<List<MenuItemDTO>> =
        safeApiCall { api.getActiveMenuItemsByCategory(category) }

    suspend fun createMenuItem(
        dto: MenuItemCreateDTO,
        file: File? = null
    ): Result<MenuItemDTO> {
        return try {
            val menuItemJson = Gson().toJson(dto)
            val menuItemRequestBody =
                menuItemJson.toRequestBody("application/json".toMediaType())

            val filePart = file?.let {
                val requestFile = it.asRequestBody("image/*".toMediaType())
                MultipartBody.Part.createFormData("file", it.name, requestFile)
            }

            safeApiCall {
                api.createMenuItem(menuItemRequestBody, filePart)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMenuItem(
        id: Long,
        dto: MenuItemUpdateDTO,
        file: File? = null
    ): Result<MenuItemDTO> {
        return try {
            val menuItemJson = Gson().toJson(dto)
            val menuItemRequestBody =
                menuItemJson.toRequestBody("application/json".toMediaType())

            val filePart = file?.let {
                val requestFile = it.asRequestBody("image/*".toMediaType())
                MultipartBody.Part.createFormData("file", it.name, requestFile)
            }

            safeApiCall {
                api.updateMenuItem(id, menuItemRequestBody, filePart)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMenuItem(id: Long?): Result<Unit> =
        safeApiCallUnit { api.deleteMenuItem(id) }

    suspend fun addCustomization(id: Long, customizationType: String): Result<MenuItemDTO> =
        safeApiCall { api.addCustomization(id, customizationType) }

    suspend fun removeCustomization(id: Long, customizationType: String): Result<MenuItemDTO> =
        safeApiCall { api.removeCustomization(id, customizationType) }

    suspend fun toggleActiveStatus(id: Long?): Result<MenuItemDTO> =
        safeApiCall { api.toggleActiveStatus(id) }
}