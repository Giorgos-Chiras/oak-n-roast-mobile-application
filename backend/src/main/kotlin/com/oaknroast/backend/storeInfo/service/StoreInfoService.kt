package com.oaknroast.backend.storeInfo.service

import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import java.math.BigDecimal

interface StoreInfoService {

    fun getStoreInfo(): StoreInfoDTO

    fun findStoreInfoById(id: Long): StoreInfoDTO

    fun updateStoreInfo(id: Long,dto: StoreInfoUpdateDTO): StoreInfoDTO

    fun deleteStoreInfo(id: Long)

    fun addStoreInfo(dto: StoreInfoDTO): StoreInfoDTO

    fun getOpeningHours(): String

    fun getCashbackRate(): BigDecimal

    fun forceCloseStore(id: Long): StoreInfoDTO

    fun forceOpenStore(id: Long): StoreInfoDTO

    fun clearStoreOverride(id: Long): StoreInfoDTO


    }
