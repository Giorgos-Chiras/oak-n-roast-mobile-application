package com.oaknroast.backend.order.mapper

import OrderDTO
import com.oaknroast.backend.order.DTO.OrderCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.enums.OrderStatus
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.validator.OrderItemValidator
import com.oaknroast.backend.order.validator.OrderValidator
import com.oaknroast.backend.savedOrder.repository.SavedOrderRepository
import com.oaknroast.backend.services.CurrentUserService
import com.oaknroast.backend.user.repository.UserRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

@Service
class OrderMapper(
    private val orderItemMapper: OrderItemMapper,
    private val orderItemValidator: OrderItemValidator,
    private val orderValidator: OrderValidator,
    private val currentUserService: CurrentUserService,
    private val userRepository: UserRepository,
    private val savedOrderRepository: SavedOrderRepository

) {

    fun toDTO(order: Order): OrderDTO {

        val id: Long? = order.id
        val finalAmount: BigDecimal? = order.finalAmount
        val status: String? = order.orderStatus.toString()

        val createdAt: LocalDateTime? = order.createdAt
        val pickupTime: LocalDateTime? = order.pickupTime
        val items: MutableList<OrderItemDTO> = mutableListOf<OrderItemDTO>()
        val userID: Long? = order.user.id


        val orderItems = order.items
        for (item in orderItems) {
            items.add(orderItemMapper.toDTO(item))
        }

        val user = userRepository.findById(userID!!)
        val userName = user.get().fullName
        val phoneNumber = user.get().phoneNumber

        val isSaved = savedOrderRepository.existsByUserIdAndOrderId(userID, order.id!!)

        return OrderDTO(id, finalAmount, status, createdAt, pickupTime, items, userID, userName, phoneNumber,isSaved)
    }

    fun toEntity(dto: OrderCreateDTO): Order {

        val userId = currentUserService.getCurrentUserId()
        val user = userRepository.findById(userId)
            .orElseThrow { RuntimeException("User not found") }

        val order = Order(
            id = null,
            pickupTime = dto.pickupTime ?: ZonedDateTime.now(ZoneId.of("Europe/Nicosia")).toLocalDateTime().plusMinutes(10),
            finalAmount = BigDecimal.ZERO,
            orderStatus = OrderStatus.PENDING,
            items = mutableListOf(),
            createdAt = ZonedDateTime.now(ZoneId.of("Europe/Nicosia")).toLocalDateTime(),
            user = user
        )



        orderValidator.validatePickupTime(dto.pickupTime)
        for (itemDto in dto.items) {
            val item = OrderItemCreateDTO(
                menuItemId = itemDto.menuItemId,
                quantity = itemDto.quantity,
                customizations = itemDto.customizations,
                note = itemDto.note,
            )
            orderItemValidator.validateOrderItem(item)
            order.items.add(orderItemMapper.toEntity(item))
        }

        var total = BigDecimal.ZERO

        for (item in order.items) {
            item.price?.let { total = total + it }
        }

        order.finalAmount = total
        return order
    }

}