package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoDTO
import com.oaknroast.frontend.model.StoreInfoDTOs.StoreInfoUpdateDTO
import com.oaknroast.frontend.remote.apiservices.StoreInfoApiService
import com.oaknroast.frontend.remote.safeApiCall

class StoreInfoRepository(
    private val apiService: StoreInfoApiService
) {

    suspend fun getStoreInfo(): Result<StoreInfoDTO> {
        return safeApiCall {
            apiService.getStoreInfo()
        }
    }

    suspend fun getStoreInfoById(id: Long): Result<StoreInfoDTO> {
        return safeApiCall {
            apiService.getStoreInfoById(id)
        }
    }

    suspend fun updateStoreInfo(id: Long, dto: StoreInfoUpdateDTO): Result<StoreInfoDTO> {
        return safeApiCall {
            apiService.updateStoreInfo(id, dto)
        }
    }

    suspend fun forceOpenStore(id: Long): Result<StoreInfoDTO> {
        return safeApiCall {
            apiService.forceOpenStore(id)
        }
    }

    suspend fun forceCloseStore(id: Long): Result<StoreInfoDTO> {
        return safeApiCall {
            apiService.forceCloseStore(id)
        }
    }

    suspend fun clearStoreOverride(id: Long): Result<StoreInfoDTO> {
        return safeApiCall {
            apiService.clearStoreOverride(id)
        }
    }
}