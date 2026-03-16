package com.oaknroast.backend.order.model

import com.fasterxml.jackson.annotation.JsonManagedReference
import com.oaknroast.backend.order.enums.OrderStatus
import com.oaknroast.backend.UserAndAuth.user.model.User
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Table(name = "orders")
@Entity
open class Order(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @JsonManagedReference
    @OneToMany(
        mappedBy = "order",         //Order Field owns item
        cascade = [CascadeType.ALL],
        orphanRemoval = true)       //If an item is removed from List, remove from DB
    var items: MutableList<OrderItem> = mutableListOf(),


    @Column(nullable = false, precision = 10, scale = 2)
    var finalAmount: BigDecimal,

    @Enumerated(EnumType.STRING)
    var orderStatus: OrderStatus,

    var pickupTime: LocalDateTime,
    var createdAt: LocalDateTime,

    @ManyToOne
    @JoinColumn(name = "user_id")
    var user: User

)
