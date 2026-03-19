package com.oaknroast.backend.storeInfo.repository

import org.springframework.stereotype.Repository
import com.oaknroast.backend.storeInfo.model.StoreInfo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

@Repository
interface StoreInfoRepository : JpaRepository<StoreInfo, Long>{

    fun findStoreInfoById(id: Long): Optional<StoreInfo>

    fun findFirstByOrderByIdAsc():Optional<StoreInfo>

    fun save(storeInfo: StoreInfo): StoreInfo
}