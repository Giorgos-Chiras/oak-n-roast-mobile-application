package com.oaknroast.backend.savedOrder.model
import com.oaknroast.backend.menu.model.MenuItem
import jakarta.persistence.*

@Entity
class SavedOrderItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "saved_order_id")
    var savedOrder: SavedOrder? = null,

    @ManyToOne
    @JoinColumn(name = "menu_item_id")
    var menuItem: MenuItem? = null,

    var quantity: Int
)