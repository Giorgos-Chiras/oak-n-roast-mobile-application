package com.oaknroast.backend.storeInfo.service

import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import com.oaknroast.backend.storeInfo.model.StoreInfo
import java.math.BigDecimal

interface StoreInfoService {

    fun getStoreInfo(): StoreInfoDTO

    fun updateStoreInfo(id: Long,dto: StoreInfoUpdateDTO): StoreInfoDTO

    fun deleteStoreInfo(id: Long)

    fun addStoreInfo(dto: StoreInfoDTO): StoreInfoDTO

    fun getOpeningHours(): String

    fun getCashbackRate(): BigDecimal

}
