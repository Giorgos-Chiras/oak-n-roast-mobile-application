package com.oaknroast.backend.backup


import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.backup")
data class AppBackupProperties(
    var directory: String = "backups",
    var cron: String = "0 0 2 * * *",
    var keepDays: Long = 30,
    var dumpBinary: String = "mariadb-dump",
    var restoreBinary: String = "mariadb"
)