package com.oaknroast.backend.storeInfo.model

import com.oaknroast.backend.storeInfo.enums.StoreStatusOverride
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate


@Entity
class StoreInfo(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    var name: String? = null,
    var address: String? = null,
    var openingHours: String? = null,
    var cashbackRate: BigDecimal = BigDecimal.ZERO,
    var phoneNumber: String? = null,
    var emailAddress: String? = null,

    @Enumerated(EnumType.STRING)
    var statusOverride: StoreStatusOverride = StoreStatusOverride.NONE,

    var overrideDate: LocalDate? = null
)