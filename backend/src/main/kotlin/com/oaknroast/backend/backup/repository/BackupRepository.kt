package com.oaknroast.backend.backup.repository

import com.oaknroast.backend.backup.model.Backup
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BackupRepository : JpaRepository<Backup, Long> {
    fun findAllByOrderByCreatedAtDesc(): List<Backup>
}