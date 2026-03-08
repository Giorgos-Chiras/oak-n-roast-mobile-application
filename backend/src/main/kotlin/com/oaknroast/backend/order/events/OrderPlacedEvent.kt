package com.oaknroast.backend.order.events


import com.oaknroast.backend.order.model.Order
import org.springframework.context.ApplicationEvent

class OrderPlacedEvent(source: Any, val order: Order) : ApplicationEvent(source)