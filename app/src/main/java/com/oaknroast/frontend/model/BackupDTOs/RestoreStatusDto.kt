package com.oaknroast.frontend.model.BackupDTOs



data class RestoreStatusDto(
    val status: RestoreStatus,
    val message: String? = null
)