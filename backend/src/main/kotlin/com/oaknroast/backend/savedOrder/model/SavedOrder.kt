package com.oaknroast.backend.savedOrder.model

import com.oaknroast.backend.order.model.Order
import com.oaknroast.backend.UserAndAuth.user.model.User
import jakarta.persistence.*

@Entity
@Table(name = "saved_order")
class SavedOrder(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    var order: Order,

    var name: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    var user: User
)