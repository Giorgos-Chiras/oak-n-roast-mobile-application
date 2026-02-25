package com.oaknroast.backend.menu.model

import com.oaknroast.backend.menu.enums.MenuItemCategory
import jakarta.persistence.*
import java.math.BigDecimal

//Open because DrinkItem inherits from it
@Entity
@Table(name = "menu_items")
open class MenuItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long?,

    open var name: String,
    open var description: String,

    @Column(nullable = false, precision = 10, scale = 2)
    open var basePrice: BigDecimal,

    @Enumerated(EnumType.STRING)
    open var category: MenuItemCategory
)
