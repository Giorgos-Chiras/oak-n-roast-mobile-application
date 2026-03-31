package com.oaknroast.backend.order.service

import OrderDTO
import com.oaknroast.backend.order.DTO.OrderCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.enums.OrderStatus
import com.oaknroast.backend.order.events.OrderPlacedEvent
import com.oaknroast.backend.order.events.OrderStatusChangedEvent
import com.oaknroast.backend.order.exception.InvalidStatusException
import com.oaknroast.backend.order.exception.OrderItemNotFoundException
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.mapper.OrderItemMapper
import com.oaknroast.backend.order.mapper.OrderMapper
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.model.OrderItem
import com.oaknroast.backend.order.repository.OrderItemRepository
import com.oaknroast.backend.order.repository.OrderRepository
import com.oaknroast.backend.order.validator.OrderItemValidator
import com.oaknroast.backend.services.CurrentUserService
import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class OrderServiceImpl
    (
    private val orderRepository: OrderRepository,
    private val itemRepository: OrderItemRepository,
    private val validator: OrderItemValidator,
    private val mapper: OrderMapper,
    private val itemMapper: OrderItemMapper,
    private val itemValidator: OrderItemValidator,
    private val eventPublisher: ApplicationEventPublisher,
            private val currentUserService: CurrentUserService

) : OrderService {

    /** ORDER FUNCTIONS **/

    override fun getEntityById(id: Long): Order {
        return orderRepository.findOrderById(id)
            .orElseThrow { OrderNotFoundException(id) }
    }

    override fun getOrderById(id: Long): OrderDTO {

        val order =  mapper.toDTO((getEntityById(id)))
        currentUserService.verifyCustomerOwnershipOrThrow(order.userId)
        return order
    }

    override fun getAllOrders(): MutableList<OrderDTO> {

        val orders = orderRepository.findAll()
        val orderDTOs = mutableListOf<OrderDTO>()
        for (order in orders) {
            orderDTOs.add(mapper.toDTO(order))
        }
        return orderDTOs

    }

    override fun getOrdersByUserId(userId: Long): MutableList<OrderDTO>{
        val orders = orderRepository.findOrderByUserId(userId)
        val orderDTOs = mutableListOf<OrderDTO>()
        for (order in orders) {
            orderDTOs.add(mapper.toDTO(order))
        }
        return orderDTOs

    }

    override fun createOrder(dto: OrderCreateDTO): OrderDTO {
        val order = mapper.toEntity(dto)
        for(item in order.items) {
            item.order = order
        }
        val savedOrder = orderRepository.save(order)
        eventPublisher.publishEvent(OrderPlacedEvent(this, savedOrder))
        return mapper.toDTO(savedOrder)
    }

    override fun changeOrderStatus(id: Long, status: String): OrderDTO {
        var order = getEntityById(id)
        var statusEnum: OrderStatus
        try {
             statusEnum= OrderStatus.valueOf(status)
        }
        catch (e: Exception) {
           throw InvalidStatusException(status)
        }

        if(status.uppercase() == "CANCELLED") {
            currentUserService.verifyCustomerOwnershipOrThrow(order.user.id!!)
        }

        if(status.uppercase() !== "CANCELLED" && currentUserService.hasRole("CUSTOMER")){
            throw ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You can only access your own resources"
            )
        }

        order.orderStatus = statusEnum
        val updatedOrder = orderRepository.save(order)
        eventPublisher.publishEvent(OrderStatusChangedEvent(this, updatedOrder))
        return mapper.toDTO(updatedOrder)
    }

    /** ORDER ITEM FUNCTIONS **/

    override fun getItemEntityById(id: Long): OrderItem {
        return itemRepository.findOrderItemById(id)
            .orElseThrow { OrderNotFoundException(id) }
    }

    override fun getOrderItemById(id: Long): OrderItemDTO {
        val item = getItemEntityById(id)
        return itemMapper.toDTO(item)
    }

    override fun getOrderItemsByOrderId(orderId: Long): List<OrderItemDTO> {
        val items = itemRepository.findOrderItemsByOrderId(orderId)
        if (items.isEmpty())
            throw OrderItemNotFoundException(orderId)

        val itemDTOs = items.map { itemMapper.toDTO(it) }
        return itemDTOs
    }

    override fun getAllOrderItems(): List<OrderItemDTO> {
        val items = itemRepository.findAll()
        val itemDTOs = items.map { itemMapper.toDTO(it) }
        return itemDTOs
    }

    override fun createOrderItem(dto: OrderItemCreateDTO): OrderItemDTO {
        itemValidator.validateOrderItem(dto)
        var entity = itemMapper.toEntity(dto)
        var savedItem: OrderItem = itemRepository.save(entity)
        return itemMapper.toDTO(savedItem)
    }


}