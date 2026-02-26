package com.oaknroast.backend.order.service

import com.oaknroast.backend.order.model.Order
import java.util.Optional

interface OrderService {

     open fun getOrderById(id: Long): Order;
}