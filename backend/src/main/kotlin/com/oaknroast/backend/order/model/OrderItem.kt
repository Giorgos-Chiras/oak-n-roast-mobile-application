package com.oaknroast.backend.order.model

import com.oaknroast.backend.customization.model.CustomizationOption
import jakarta.persistence.*

@Entity
data class OrderItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    var order: Order? = null,

    var menuItemId: Long,

    var quantity: Int,

    @OneToMany(
        mappedBy = "orderItem",
        cascade = [CascadeType.ALL],
        orphanRemoval = true)
    var customizations: MutableList<CustomizationOption> = mutableListOf(),
    var note: String
)
