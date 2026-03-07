package com.oaknroast.backend.savedOrder.repository


import com.oaknroast.backend.savedOrder.model.SavedOrder
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface SavedOrderRepository : JpaRepository<SavedOrder, Long> {
    fun findByUserId(userId: Long): List<SavedOrder>
}