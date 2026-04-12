package com.oaknroast.backend.storeInfo.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import java.math.BigDecimal


@Entity
class StoreInfo (
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    var name: String?,
    var address: String?,
    var openingHours: String?,
    var cashbackRate: BigDecimal,
    var isClosed: Boolean = true,
)
