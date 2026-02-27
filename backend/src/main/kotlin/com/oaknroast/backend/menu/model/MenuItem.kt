package com.oaknroast.backend.menu.model

import com.oaknroast.backend.menu.enums.MenuItemCategory
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "menu_items")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorValue("MENU_ITEM")
@DiscriminatorColumn(name = "dtype", discriminatorType = DiscriminatorType.STRING)
open class MenuItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
     var id: Long?,

     var name: String,
     var description: String,

    @Column(nullable = false, precision = 10, scale = 2)
     var basePrice: BigDecimal,

    @Enumerated(EnumType.STRING)
     var category: MenuItemCategory
)
