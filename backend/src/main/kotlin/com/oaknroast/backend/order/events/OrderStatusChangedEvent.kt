package com.oaknroast.backend.order.events

import com.oaknroast.backend.order.model.Order
import org.springframework.context.ApplicationEvent

class OrderStatusChangedEvent(source: Any, val order: Order) : ApplicationEvent(source)