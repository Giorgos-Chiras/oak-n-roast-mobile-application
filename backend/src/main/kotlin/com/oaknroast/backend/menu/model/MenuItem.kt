package com.oaknroast.backend.menu.model

import com.oaknroast.backend.menu.enums.MenuItemCategory
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "menu_items")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "dtype", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("MENU_ITEM")
open class MenuItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null,
//
    open var name: String,
    open var description: String?,

    @Column(nullable = false, precision = 10, scale = 2)
    open var basePrice: BigDecimal,

    @Enumerated(EnumType.STRING)
    open var category: MenuItemCategory,

    open var activeStatus: Boolean = true,

    var imagePath: String? = null
)
