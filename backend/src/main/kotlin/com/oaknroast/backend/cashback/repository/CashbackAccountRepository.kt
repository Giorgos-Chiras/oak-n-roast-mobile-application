package com.oaknroast.backend.cashback.repository

import com.oaknroast.backend.cashback.model.CashbackAccount
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CashbackAccountRepository : JpaRepository<CashbackAccount, Long> {
    fun findByUserId(userId: Long): CashbackAccount?
    fun existsByUserId(userId: Long): Boolean
}