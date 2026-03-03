package com.oaknroast.backend.customization.model

import com.oaknroast.backend.customization.enums.CustomizationType
import java.math.BigDecimal
import jakarta.persistence.*

@Entity
@Table(name = "customization_option")
 class Customization(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long?= null,

    var name: String,

    @Column(nullable = false, precision = 10, scale = 2)
    var price: BigDecimal,

    @Enumerated(EnumType.STRING)
    var type: CustomizationType,

    var activeStatus: Boolean = true
)
