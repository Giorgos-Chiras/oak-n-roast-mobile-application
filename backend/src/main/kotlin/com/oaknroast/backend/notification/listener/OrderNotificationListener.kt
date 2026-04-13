package com.oaknroast.backend.notification.listener


import com.oaknroast.backend.notification.service.NotificationService
import com.oaknroast.backend.order.enums.OrderStatus
import com.oaknroast.backend.order.events.OrderPlacedEvent
import com.oaknroast.backend.order.events.OrderStatusChangedEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class OrderNotificationListener(
    private val notificationService: NotificationService
) {

    @EventListener
    @Transactional
    fun handleOrderPlaced(event: OrderPlacedEvent) {
        val order = event.order

        notificationService.sendToStaff(
            title = "New Order #${order.id}",
            body = "${order.items.size} item(s) • €${order.finalAmount} • Tap to view",
            data = mapOf("orderId" to order.id.toString(), "type" to "new_order")
        )
    }

    @EventListener
    fun handleOrderStatusChanged(event: OrderStatusChangedEvent) {
        val order = event.order
        val userId = order.user.id!!

        val statusMessage = when (order.orderStatus.name.uppercase()) {
            "PENDING" -> "Your order has been received and is waiting to be started."
            "PREPARING" -> "Your order is currently being prepared."
            "READY" -> "Your order is ready for pickup."
            "COMPLETED" -> "Order completed. Enjoy!"
            "CANCELLED" -> "Your order has been canceled."
            else -> "Order status updated."
        }

        notificationService.sendToUser(
            userId = userId,
            title = "Order Status Updated",
            body = statusMessage,
            data = mapOf(
                "orderId" to order.id.toString(),
                "status" to order.orderStatus.name,
                "type" to "status_change"
            )
        )

        if (order.orderStatus != OrderStatus.CANCELLED) {
            return
        }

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