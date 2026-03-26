package com.oaknroast.backend.cashback.model

import com.oaknroast.backend.user.model.User
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "cashback_accounts")
class CashbackAccount(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    var user: User? = null,

    @Column(nullable = false, precision = 10, scale = 2)
    var balance: BigDecimal = BigDecimal.ZERO
)