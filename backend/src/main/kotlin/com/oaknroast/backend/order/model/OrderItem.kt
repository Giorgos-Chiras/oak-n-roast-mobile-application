package com.oaknroast.backend.order.model

import com.fasterxml.jackson.annotation.JsonBackReference
import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.menu.model.MenuItem
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "order_item")
open class OrderItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    var order: Order? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id")
    var menuItem: MenuItem,

    var quantity: Int,
    @ManyToMany
    @JoinTable(
        name = "order_item_customizations",
        joinColumns = [JoinColumn(name = "order_item_id")],
        inverseJoinColumns = [JoinColumn(name = "customization_id")]
    )
    var customizations: MutableList<Customization> = mutableListOf(),

    var note: String? = null,

    @Column(precision = 10, scale = 2)
    var price: BigDecimal? = null,
)
