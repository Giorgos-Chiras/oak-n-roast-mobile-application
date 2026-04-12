package com.oaknroast.backend.storeInfo.service

import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import com.oaknroast.backend.storeInfo.exception.InvalidStoreDataException
import com.oaknroast.backend.storeInfo.exception.StoreInfoNotFoundException
import com.oaknroast.backend.storeInfo.mapper.StoreInfoMapper
import com.oaknroast.backend.storeInfo.repository.StoreInfoRepository
import com.oaknroast.backend.storeInfo.validator.StoreInfoValidator
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class StoreInfoServiceImpl(
    private val repository: StoreInfoRepository,
    private val mapper: StoreInfoMapper,
    private val validator: StoreInfoValidator
) : StoreInfoService {

    override fun getStoreInfo(): StoreInfoDTO {
        val storeInfo = repository.findFirstByOrderByIdAsc()
            .orElseThrow { StoreInfoNotFoundException(0) }
        return mapper.toDTO(storeInfo)
    }

    fun findStoreInfoById(id: Long): StoreInfoDTO {
        val storeInfo = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }
        return mapper.toDTO(storeInfo)
    }

    override fun getOpeningHours(): String {
        val storeInfo = repository.findFirstByOrderByIdAsc()
            .orElseThrow { StoreInfoNotFoundException(0) }
        return storeInfo.openingHours ?: throw InvalidStoreDataException("Opening hours not set")
    }

    override fun getCashbackRate(): BigDecimal {
        val storeInfo = repository.findFirstByOrderByIdAsc()
            .orElseThrow { StoreInfoNotFoundException(0) }
        return storeInfo.cashbackRate
    }

    override fun addStoreInfo(dto: StoreInfoDTO): StoreInfoDTO {
        if (repository.count() > 0) {
            throw InvalidStoreDataException("Store info already exists")
        }
        val storeInfo = mapper.toEntity(dto)
        val saved = repository.save(storeInfo)
        return mapper.toDTO(saved)
    }

    override fun updateStoreInfo(id: Long, dto: StoreInfoUpdateDTO): StoreInfoDTO {
        validator.validateUpdate(dto)

        val existing = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        dto.name?.let { existing.name = it }
        dto.address?.let { existing.address = it }
        dto.openingHours?.let { existing.openingHours = it }
        dto.cashbackRate?.let { existing.cashbackRate = it }

        val saved = repository.save(existing)
        return mapper.toDTO(saved)
    }

    override fun toggleStoreClosed(id: Long): StoreInfoDTO {
        val existing = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        existing.isClosed = !existing.isClosed

        val saved = repository.save(existing)
        return mapper.toDTO(saved)
    }

    override fun deleteStoreInfo(id: Long) {
        val storeInfo = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }
        repository.delete(storeInfo)
    }
}
