package com.oaknroast.frontend.repository

import com.oaknroast.backend.menu.DTO.MenuItemCreateDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemDTO
import com.oaknroast.frontend.model.MenuItemDTOs.MenuItemUpdateDTO
import com.google.gson.Gson
import com.oaknroast.frontend.remote.MenuItemApiService
import com.oaknroast.frontend.remote.RetrofitClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class MenuItemRepository(
    private val api: MenuItemApiService = RetrofitClient.menuItemApi
) {

    private fun extractErrorMessage(responseCode: Int, errorBody: String?): String {
        return errorBody?.takeIf { it.isNotBlank() } ?: "Request failed: $responseCode"
    }

    suspend fun getMenuItemById(id: Long): Result<MenuItemDTO> {
        return try {
            val response = api.getMenuItemById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllMenuItems(): Result<List<MenuItemDTO>> {
        return try {
            val response = api.getAllMenuItems()
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMenuItemsByCategory(category: String): Result<List<MenuItemDTO>> {
        return try {
            val response = api.getMenuItemsByCategory(category)
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllActiveMenuItems(): Result<List<MenuItemDTO>> {
        return try {
            val response = api.getAllActiveMenuItems()
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getActiveMenuItemsByCategory(category: String): Result<List<MenuItemDTO>> {
        return try {
            val response = api.getActiveMenuItemsByCategory(category)
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createMenuItem(
        dto: MenuItemCreateDTO,
        file: File? = null
    ): Result<MenuItemDTO> {
        return try {
            val gson = Gson()
            val menuItemJson = gson.toJson(dto)
            val menuItemRequestBody = menuItemJson.toRequestBody("application/json".toMediaType())

            val filePart = file?.let {
                val requestFile = it.asRequestBody("image/*".toMediaType())
                MultipartBody.Part.createFormData("file", it.name, requestFile)
            }

            val response = api.createMenuItem(menuItemRequestBody, filePart)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMenuItem(id: Long, dto: MenuItemUpdateDTO): Result<MenuItemDTO> {
        return try {
            val response = api.updateMenuItem(id, dto)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMenuItem(id: Long): Result<Unit> {
        return try {
            val response = api.deleteMenuItem(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCustomization(id: Long, customizationType: String): Result<MenuItemDTO> {
        return try {
            val response = api.addCustomization(id, customizationType)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeCustomization(id: Long, customizationType: String): Result<MenuItemDTO> {
        return try {
            val response = api.removeCustomization(id, customizationType)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleActiveStatus(id: Long): Result<MenuItemDTO> {
        return try {
            val response = api.toggleActiveStatus(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val message = extractErrorMessage(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}