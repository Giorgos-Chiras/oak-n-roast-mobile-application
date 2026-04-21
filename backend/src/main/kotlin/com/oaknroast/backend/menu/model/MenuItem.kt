package com.oaknroast.backend.menu.model

import com.oaknroast.backend.menu.enums.MenuItemCategory
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "menu_items")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "dtype", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("MENU_ITEM")
class MenuItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
//
    var name: String,
    var description: String?,

    @Column(nullable = false, precision = 10, scale = 2) var basePrice: BigDecimal,

    @Enumerated(EnumType.STRING) var category: MenuItemCategory,

    var activeStatus: Boolean = true,

    var imagePath: String? = null
)
