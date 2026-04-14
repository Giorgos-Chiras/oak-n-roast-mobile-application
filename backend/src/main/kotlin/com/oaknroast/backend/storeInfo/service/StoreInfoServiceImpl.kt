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

    override fun forceOpenStore(id: Long): StoreInfoDTO {
        val existing = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        existing.statusOverride = StoreStatusOverride.FORCE_OPEN
        existing.overrideDate = LocalDate.now(cyprusZone)

        val saved = repository.save(existing)

        val effectiveOverride = getEffectiveOverride(saved)
        val effectiveClosed = resolveEffectiveClosed(saved, effectiveOverride)

        return mapper.toDTO(
            storeInfo = saved,
            effectiveClosed = effectiveClosed,
            effectiveOverride = effectiveOverride
        )
    }

    override fun forceCloseStore(id: Long): StoreInfoDTO {
        val existing = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        existing.statusOverride = StoreStatusOverride.FORCE_CLOSED
        existing.overrideDate = LocalDate.now(cyprusZone)

        val saved = repository.save(existing)

        val effectiveOverride = getEffectiveOverride(saved)
        val effectiveClosed = resolveEffectiveClosed(saved, effectiveOverride)

        return mapper.toDTO(
            storeInfo = saved,
            effectiveClosed = effectiveClosed,
            effectiveOverride = effectiveOverride
        )
    }

    override fun clearStoreOverride(id: Long): StoreInfoDTO {
        val existing = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        existing.statusOverride = StoreStatusOverride.NONE
        existing.overrideDate = null

        val saved = repository.save(existing)

        val effectiveOverride = getEffectiveOverride(saved)
        val effectiveClosed = resolveEffectiveClosed(saved, effectiveOverride)

        return mapper.toDTO(
            storeInfo = saved,
            effectiveClosed = effectiveClosed,
            effectiveOverride = effectiveOverride
        )
    }

    override fun deleteStoreInfo(id: Long) {
        val storeInfo = repository.findStoreInfoById(id)
            .orElseThrow { StoreInfoNotFoundException(id) }

        repository.delete(storeInfo)
    }

    private data class ScheduleStatus(
        val isWithinAdjustedSchedule: Boolean,
        val isWithinRealOperatingHours: Boolean,
        val isAfterRealClosingTime: Boolean
    )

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
        val scheduleStatus = getScheduleStatus(storeInfo.openingHours)

        if (scheduleStatus.isAfterRealClosingTime) {
            return true
        }

        return when (effectiveOverride) {
            StoreStatusOverride.FORCE_CLOSED -> true
            StoreStatusOverride.FORCE_OPEN -> !scheduleStatus.isWithinRealOperatingHours
            StoreStatusOverride.NONE -> !scheduleStatus.isWithinAdjustedSchedule
        }
    }

    private fun getScheduleStatus(openingHours: String?): ScheduleStatus {
        if (openingHours.isNullOrBlank()) {
            return ScheduleStatus(
                isWithinAdjustedSchedule = false,
                isWithinRealOperatingHours = false,
                isAfterRealClosingTime = true
            )
        }

        if (openingHours.equals("Closed", ignoreCase = true)) {
            return ScheduleStatus(
                isWithinAdjustedSchedule = false,
                isWithinRealOperatingHours = false,
                isAfterRealClosingTime = true
            )
        }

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
                return ScheduleStatus(
                    isWithinAdjustedSchedule = false,
                    isWithinRealOperatingHours = false,
                    isAfterRealClosingTime = true
                )
            }

            val range = timePart.split("-")
            if (range.size != 2) {
                return ScheduleStatus(
                    isWithinAdjustedSchedule = false,
                    isWithinRealOperatingHours = false,
                    isAfterRealClosingTime = true
                )
            }

            try {
                val realOpenTime = LocalTime.parse(range[0].trim())
                val realCloseTime = LocalTime.parse(range[1].trim())

                val adjustedOpenTime = realOpenTime.plusHours(1)
                val adjustedCloseTime = realCloseTime.minusHours(1)

                val isWithinRealOperatingHours =
                    isWithinTimeWindow(currentTime, realOpenTime, realCloseTime)

                val isWithinAdjustedSchedule =
                    isWithinTimeWindow(currentTime, adjustedOpenTime, adjustedCloseTime)

                val isAfterRealClosingTime =
                    isPastClosingBoundary(currentTime, realOpenTime, realCloseTime)

                return ScheduleStatus(
                    isWithinAdjustedSchedule = isWithinAdjustedSchedule,
                    isWithinRealOperatingHours = isWithinRealOperatingHours,
                    isAfterRealClosingTime = isAfterRealClosingTime
                )
            } catch (e: Exception) {
                return ScheduleStatus(
                    isWithinAdjustedSchedule = false,
                    isWithinRealOperatingHours = false,
                    isAfterRealClosingTime = true
                )
            }
        }

        return ScheduleStatus(
            isWithinAdjustedSchedule = false,
            isWithinRealOperatingHours = false,
            isAfterRealClosingTime = true
        )
    }

    private fun isWithinTimeWindow(
        currentTime: LocalTime,
        openTime: LocalTime,
        closeTime: LocalTime
    ): Boolean {
        return if (closeTime >= openTime) {
            currentTime >= openTime && currentTime <= closeTime
        } else {
            // Overnight window, e.g. 18:00-02:00
            currentTime >= openTime || currentTime <= closeTime
        }
    }

    private fun isPastClosingBoundary(
        currentTime: LocalTime,
        openTime: LocalTime,
        closeTime: LocalTime
    ): Boolean {
        return if (closeTime >= openTime) {
            // Normal same-day schedule, e.g. 06:00-18:00
            currentTime > closeTime
        } else {
            // Overnight schedule, e.g. 18:00-02:00
            // Past closing means we're after the overnight close and before next opening.
            currentTime > closeTime && currentTime < openTime
        }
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

