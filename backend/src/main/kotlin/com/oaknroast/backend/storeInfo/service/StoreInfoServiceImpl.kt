package com.oaknroast.backend.storeInfo.service

import com.oaknroast.backend.storeInfo.DTO.StoreInfoDTO
import com.oaknroast.backend.storeInfo.DTO.StoreInfoUpdateDTO
import com.oaknroast.backend.storeInfo.enums.StoreStatusOverride
import com.oaknroast.backend.storeInfo.exception.InvalidStoreDataException
import com.oaknroast.backend.storeInfo.exception.StoreInfoNotFoundException
import com.oaknroast.backend.storeInfo.mapper.StoreInfoMapper
import com.oaknroast.backend.storeInfo.model.StoreInfo
import com.oaknroast.backend.storeInfo.repository.StoreInfoRepository
import com.oaknroast.backend.storeInfo.validator.StoreInfoValidator
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.*

@Service
class StoreInfoServiceImpl(
    private val repository: StoreInfoRepository,
    private val mapper: StoreInfoMapper,
    private val validator: StoreInfoValidator
) : StoreInfoService {

    private val cyprusZone: ZoneId = ZoneId.of("Asia/Nicosia")

    override fun getStoreInfo(): StoreInfoDTO {
        val storeInfo = repository.findFirstByOrderByIdAsc()
            .orElseThrow { StoreInfoNotFoundException(0) }

        val effectiveOverride = getEffectiveOverride(storeInfo)
        val effectiveClosed = resolveEffectiveClosed(storeInfo, effectiveOverride)

        return mapper.toDTO(
            storeInfo = storeInfo,
            effectiveClosed = effectiveClosed,
            effectiveOverride = effectiveOverride
        )
    }

    override fun findStoreInfoById(id: Long): StoreInfoDTO {
        val storeInfo = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        val effectiveOverride = getEffectiveOverride(storeInfo)
        val effectiveClosed = resolveEffectiveClosed(storeInfo, effectiveOverride)

        return mapper.toDTO(
            storeInfo = storeInfo,
            effectiveClosed = effectiveClosed,
            effectiveOverride = effectiveOverride
        )
    }

    override fun getOpeningHours(): String {
        val storeInfo = repository.findFirstByOrderByIdAsc()
            .orElseThrow { StoreInfoNotFoundException(0) }

        return storeInfo.openingHours
            ?: throw InvalidStoreDataException("Opening hours not set")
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

        val entity = mapper.toEntity(dto)
        val saved = repository.save(entity)

        val effectiveOverride = getEffectiveOverride(saved)
        val effectiveClosed = resolveEffectiveClosed(saved, effectiveOverride)

        return mapper.toDTO(
            storeInfo = saved,
            effectiveClosed = effectiveClosed,
            effectiveOverride = effectiveOverride
        )
    }

    override fun updateStoreInfo(id: Long, dto: StoreInfoUpdateDTO): StoreInfoDTO {
        validator.validateUpdate(dto)

        val existing = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        dto.name?.let { existing.name = it }
        dto.address?.let { existing.address = it }
        dto.openingHours?.let { existing.openingHours = it }
        dto.cashbackRate?.let { existing.cashbackRate = it }
        dto.phoneNumber?.let { existing.phoneNumber = it }
        dto.emailAddress?.let { existing.emailAddress = it }

        val saved = repository.save(existing)

        val effectiveOverride = getEffectiveOverride(saved)
        val effectiveClosed = resolveEffectiveClosed(saved, effectiveOverride)

        return mapper.toDTO(
            storeInfo = saved,
            effectiveClosed = effectiveClosed,
            effectiveOverride = effectiveOverride
        )
    }

    override fun toggleStoreClosed(id: Long): StoreInfoDTO {
        val existing = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        val today = LocalDate.now(cyprusZone)
        val effectiveOverride = getEffectiveOverride(existing)

        existing.statusOverride = when (effectiveOverride) {
            StoreStatusOverride.FORCE_CLOSED -> StoreStatusOverride.NONE
            else -> StoreStatusOverride.FORCE_CLOSED
        }

        existing.overrideDate = if (existing.statusOverride == StoreStatusOverride.NONE) {
            null
        } else {
            today
        }

        val saved = repository.save(existing)

        val newEffectiveOverride = getEffectiveOverride(saved)
        val effectiveClosed = resolveEffectiveClosed(saved, newEffectiveOverride)

        return mapper.toDTO(
            storeInfo = saved,
            effectiveClosed = effectiveClosed,
            effectiveOverride = newEffectiveOverride
        )
    }

    override fun deleteStoreInfo(id: Long) {
        val storeInfo = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        repository.delete(storeInfo)
    }

    private fun getEffectiveOverride(storeInfo: StoreInfo): StoreStatusOverride {
        val today = LocalDate.now(cyprusZone)

        return if (storeInfo.overrideDate == today) {
            storeInfo.statusOverride
        } else {
            StoreStatusOverride.NONE
        }
    }

    private fun resolveEffectiveClosed(
        storeInfo: StoreInfo,
        effectiveOverride: StoreStatusOverride
    ): Boolean {
        val withinSchedule = isWithinOpeningHours(storeInfo.openingHours)

        return when (effectiveOverride) {
            StoreStatusOverride.FORCE_CLOSED -> true
            StoreStatusOverride.FORCE_OPEN -> false
            StoreStatusOverride.NONE -> !withinSchedule
        }
    }

    private fun isWithinOpeningHours(openingHours: String?): Boolean {
        if (openingHours.isNullOrBlank()) return false
        if (openingHours.equals("Closed", ignoreCase = true)) return false

        val now = ZonedDateTime.now(cyprusZone)
        val currentDay = now.dayOfWeek
        val currentTime = now.toLocalTime()

        val segments = openingHours.split(",")

        for (segment in segments) {
            val parts = segment.trim().split(" ", limit = 2)
            if (parts.size != 2) continue

            val dayPart = parts[0].trim()
            val timePart = parts[1].trim()

            if (!matchesDay(dayPart, currentDay)) continue

            if (timePart.equals("Closed", ignoreCase = true)) {
                return false
            }

            val range = timePart.split("-")
            if (range.size != 2) return false

            try {
                var openTime = LocalTime.parse(range[0].trim())
                var closeTime = LocalTime.parse(range[1].trim())

                // open 1 hour later, close 1 hour earlier
                openTime = openTime.plusHours(1)
                closeTime = closeTime.minusHours(1)

                return if (closeTime >= openTime) {
                    currentTime >= openTime && currentTime <= closeTime
                } else {
                    currentTime >= openTime || currentTime <= closeTime
                }
            } catch (e: Exception) {
                return false
            }
        }

        return false
    }

    private fun matchesDay(dayPart: String, currentDay: DayOfWeek): Boolean {
        return when {
            dayPart.contains("-") -> {
                val range = dayPart.split("-")
                if (range.size != 2) return false

                val start = parseDay(range[0].trim()) ?: return false
                val end = parseDay(range[1].trim()) ?: return false

                isDayInRange(currentDay, start, end)
            }

            else -> {
                val singleDay = parseDay(dayPart.trim()) ?: return false
                currentDay == singleDay
            }
        }
    }

    private fun parseDay(day: String): DayOfWeek? {
        return when (day) {
            "Mon" -> DayOfWeek.MONDAY
            "Tue" -> DayOfWeek.TUESDAY
            "Wed" -> DayOfWeek.WEDNESDAY
            "Thu" -> DayOfWeek.THURSDAY
            "Fri" -> DayOfWeek.FRIDAY
            "Sat" -> DayOfWeek.SATURDAY
            "Sun" -> DayOfWeek.SUNDAY
            else -> null
        }
    }

    private fun isDayInRange(
        current: DayOfWeek,
        start: DayOfWeek,
        end: DayOfWeek
    ): Boolean {
        val currentValue = current.value
        val startValue = start.value
        val endValue = end.value

        return if (startValue <= endValue) {
            currentValue in startValue..endValue
        } else {
            currentValue >= startValue || currentValue <= endValue
        }
    }
}