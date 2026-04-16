package com.oaknroast.backend.backup.service

import com.oaknroast.backend.backup.dto.BackupResponseDto
import com.oaknroast.backend.backup.dto.RestoreStatusDto


interface BackupService {

    fun createManualBackup(): BackupResponseDto

    fun createDailyBackup(): BackupResponseDto

    fun listBackups(): List<BackupResponseDto>

    fun getBackup(id: Long): BackupResponseDto

    fun restoreBackup(backupId: Long): BackupResponseDto

    fun startRestoreBackup(backupId: Long)

    fun getRestoreStatus(): RestoreStatusDto

    fun cleanupOldBackups()
}