package com.oaknroast.backend.cashback.model

import com.oaknroast.backend.cashback.enums.CashbackLookupMethod
import com.oaknroast.backend.cashback.enums.CashbackTransactionType
import com.oaknroast.backend.user.model.User
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "cashback_transactions")
class CashbackTransaction(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cashback_account_id", nullable = false)
    var cashbackAccount: CashbackAccount? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_user_id", nullable = false)
    var customer: User? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_user_id")
    var cashier: User? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var type: CashbackTransactionType? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var lookupMethod: CashbackLookupMethod? = null,

    @Column(nullable = false, precision = 10, scale = 2)
    var amount: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false, precision = 10, scale = 2)
    var orderTotal: BigDecimal = BigDecimal.ZERO,

    @Column(precision = 5, scale = 2)
    var cashbackRateUsed: BigDecimal? = null,

    @Column(nullable = false)
    var createdAt: LocalDateTime? = null
) {
    @PrePersist
    fun prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now()
        }
    }
}