package com.oaknroast.frontend.model.BackupDTOs


data class BackupResponseDTO(
    val id: Long,
    val type: String,
    val status: String,
    val fileName: String,
    val createdAt: String,
    val fileSizeBytes: Long?,
    val checksumSha256: String?,
    val errorMessage: String?
)