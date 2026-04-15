package com.oaknroast.backend.backup.schedchuler


import com.oaknroast.backend.backup.AppBackupProperties
import com.oaknroast.backend.backup.service.BackupService
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class BackupScheduler(
    private val backupService: BackupService,
    private val backupProperties: AppBackupProperties
) {

    @Scheduled(cron = "\${app.backup.cron}")
    fun runDailyBackup() {
        backupService.createDailyBackup()
    }

    @Scheduled(cron = "0 30 2 * * *")
    fun cleanupOldBackups() {
        backupService.cleanupOldBackups()
    }
}