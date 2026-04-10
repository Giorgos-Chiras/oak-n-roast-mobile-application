package com.oaknroast.backend.savedOrder.service


import OrderDTO
import com.oaknroast.backend.menu.model.DrinkItem
import com.oaknroast.backend.order.DTO.OrderCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.repository.OrderRepository
import com.oaknroast.backend.order.service.OrderService
import com.oaknroast.backend.savedOrder.DTO.CreateSavedOrderRequest
import com.oaknroast.backend.savedOrder.DTO.SavedOrderDto
import com.oaknroast.backend.savedOrder.exception.SavedOrderNotFoundException
import com.oaknroast.backend.savedOrder.mapper.SavedOrderMapper
import com.oaknroast.backend.savedOrder.model.SavedOrder
import com.oaknroast.backend.savedOrder.repository.SavedOrderRepository
import com.oaknroast.backend.savedOrder.validator.SavedOrderValidator
import com.oaknroast.backend.services.CurrentUserService
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class SavedOrderServiceImpl(
    private val savedOrderRepository: SavedOrderRepository,
    private val orderRepository: OrderRepository,
    private val mapper: SavedOrderMapper,
    private val orderService: OrderService,
    private val validator: SavedOrderValidator,
    private val currentUserService: CurrentUserService
) : SavedOrderService {

    override fun getSavedOrderById(id: Long): SavedOrderDto {
        val entity = savedOrderRepository.findById(id)
            .orElseThrow { SavedOrderNotFoundException(id) }
        return mapper.toDto(entity)
    }

    override fun getSavedOrdersByUserId(userId: Long?): List<SavedOrderDto> {
        return if (userId != null) {
            val entities = savedOrderRepository.findByUserId(userId)
            mapper.toDtoList(entities)
        } else {
            val entities = savedOrderRepository.findAll()
            mapper.toDtoList(entities)
        }
    }

    override fun reorderFromSaved(savedOrderId: Long, pickupTime: LocalDateTime?): OrderDTO {
        val savedOrder = savedOrderRepository.findById(savedOrderId)
            .orElseThrow { SavedOrderNotFoundException(savedOrderId) }

        val originalOrder = savedOrder.order

        val itemDTOs = originalOrder.items.map { orderItem ->
            val menuItem = orderItem.menuItem

            OrderItemCreateDTO(
                menuItemId = menuItem.id,
                quantity = orderItem.quantity,
                customizations = if (menuItem is DrinkItem) {
                    orderItem.customizations.mapNotNull { it.id }
                } else {
                    emptyList()
                },
                note = orderItem.note
            )
        }

        val orderCreateDTO = OrderCreateDTO(
            items = itemDTOs,
            pickupTime = pickupTime ?: LocalDateTime.now().plusMinutes(10)
        )

        return orderService.createOrder(orderCreateDTO)
    }


    override fun createSavedOrder(request: CreateSavedOrderRequest): SavedOrderDto {
        val order = orderRepository.findById(request.orderId)
            .orElseThrow { OrderNotFoundException(request.orderId) }

        //TODO Add user validation
        validator.validateSavedOrder(request.orderId,request.name)
        val savedOrder = SavedOrder(
            order = order,
            name = request.name,
            user = order.user
        )

        val saved = savedOrderRepository.save(savedOrder)
        return mapper.toDto(saved)
    }

    override fun deleteSavedOrder(id: Long) {
        if (!savedOrderRepository.existsById(id)) {
            throw SavedOrderNotFoundException(id)
        }
        savedOrderRepository.deleteById(id)
    }

    override fun isOrderSaved(orderId: Long): Boolean {
        val userId = currentUserService.getCurrentUserId()

        return savedOrderRepository.existsByUserIdAndOrderId(
            userId,
            orderId
        )
    }
}