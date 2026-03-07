package com.oaknroast.backend.savedOrder.mapper


import com.oaknroast.backend.savedOrder.DTO.SavedOrderDto
import com.oaknroast.backend.savedOrder.model.SavedOrder
import org.springframework.stereotype.Service

@Service
class SavedOrderMapper {

    fun toDto(entity: SavedOrder): SavedOrderDto {
        return SavedOrderDto(
            id = entity.id!!,
            orderId = entity.order.id!!,
            name = entity.name
        )
    }

    fun toDtoList(entities: List<SavedOrder>): List<SavedOrderDto> {
        return entities.map { toDto(it) }
    }
}