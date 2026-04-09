package com.oaknroast.backend.notification.listener


import com.oaknroast.backend.notification.service.NotificationService
import com.oaknroast.backend.order.enums.OrderStatus
import com.oaknroast.backend.order.events.OrderPlacedEvent
import com.oaknroast.backend.order.events.OrderStatusChangedEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class OrderNotificationListener(
    private val notificationService: NotificationService
) {

    @EventListener
    fun handleOrderPlaced(event: OrderPlacedEvent) {
        val order = event.order

        notificationService.sendToStaff(
            title = "New Order",
            body = "A new order has been placed!",
            data = mapOf("orderId" to order.id.toString(), "type" to "new_order")
        )
    }

    @EventListener
    fun handleOrderStatusChanged(event: OrderStatusChangedEvent) {
        val order = event.order
        val userId = order.user.id!!


        notificationService.sendToUser(
            userId = userId,
            title = "Order Status Updated",
            body = "Your order is now ${order.orderStatus.toString().lowercase().replaceFirstChar { it.uppercase() }}!.",
            data = mapOf(
                "orderId" to order.id.toString(),
                "status" to order.orderStatus.name,
                "type" to "status_change"
            )
        )

        if(order.orderStatus != OrderStatus.CANCELLED)
            return

            notificationService.sendToStaff(
            title = "Order Status Changed",
            body = "Order #${order.id} is now ${order.orderStatus}.",
            data = mapOf(
                "orderId" to order.id.toString(),
                "status" to order.orderStatus.name,
                "type" to "staff_status_change"
            )
        )
    }
}