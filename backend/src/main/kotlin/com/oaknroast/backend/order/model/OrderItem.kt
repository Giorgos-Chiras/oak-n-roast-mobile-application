package com.oaknroast.backend.order.model

import com.oaknroast.backend.customization.model.CustomizationOption
import com.oaknroast.backend.menu.model.MenuItem
import jakarta.persistence.*

@Entity
@Table(name = "order_item")
class OrderItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    var order: Order? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id")
    var menuItem: MenuItem? = null,

    var quantity: Int,

    @ManyToMany(cascade = [CascadeType.ALL])
    @JoinTable(
        name = "order_item_customizations",
        joinColumns = [JoinColumn(name = "order_item_id")],
        inverseJoinColumns = [JoinColumn(name = "customization_id")]
    )
    var customizations: MutableList<CustomizationOption> = mutableListOf(),
    var note: String? = null
)
