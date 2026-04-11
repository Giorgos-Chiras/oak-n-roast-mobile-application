package com.oaknroast.backend.cashback.repository

import com.oaknroast.backend.cashback.model.CashbackTransaction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CashbackTransactionRepository : JpaRepository<CashbackTransaction, Long> {
    fun findAllByCustomerIdOrderByCreatedAtDesc(customerId: Long): List<CashbackTransaction>
    fun findAllByCashbackAccountIdOrderByCreatedAtDesc(cashbackAccountId: Long): List<CashbackTransaction>
    fun findByCustomerId(userId: Long): List<CashbackTransaction>
}