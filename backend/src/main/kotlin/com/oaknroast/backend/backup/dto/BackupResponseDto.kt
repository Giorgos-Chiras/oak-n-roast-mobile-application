package com.oaknroast.backend.backup.dto


import com.oaknroast.backend.backup.enums.BackupStatus
import com.oaknroast.backend.backup.enums.BackupType
import java.time.LocalDateTime

data class BackupResponseDto(
    val id: Long,
    val type: BackupType,
    val status: BackupStatus,
    val fileName: String,
    val createdAt: LocalDateTime,
    val fileSizeBytes: Long?,
    val checksumSha256: String?,
    val errorMessage: String?
)