package com.oaknroast.backend.order.service

import com.oaknroast.backend.order.DTO.OrderItemCreateDTO
import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.exception.OrderItemNotFoundException
import com.oaknroast.backend.order.exception.OrderNotFoundException
import com.oaknroast.backend.order.mapper.OrderItemMapper
import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.order.model.OrderItem
import com.oaknroast.backend.order.repository.OrderItemRepository
import com.oaknroast.backend.order.repository.OrderRepository
import com.oaknroast.backend.order.validator.OrderItemValidator
import org.springframework.stereotype.Service

@Service
class OrderServiceImpl
    (
    private val orderRepository: OrderRepository,
    private val itemRepository: OrderItemRepository,
    private val itemMapper: OrderItemMapper,
    private val itemValidator: OrderItemValidator
) : OrderService {

    /** ORDER FUNCTIONS **/

    override fun getEntityById(id: Long): Order {
        return orderRepository.findOrderById(id)
            .orElseThrow { OrderNotFoundException(id) }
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