package com.oaknroast.backend.savedOrder.model
import jakarta.persistence.*

@Entity
class SavedOrderItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "saved_order_id")
    var savedOrder: SavedOrder? = null,

    @JoinColumn(name = "menu_item_id")
    var menuItemId: Long,
    var quantity: Int
)