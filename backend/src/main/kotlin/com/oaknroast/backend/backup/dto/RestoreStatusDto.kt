package com.oaknroast.backend.backup.dto

import com.oaknroast.backend.backup.enums.RestoreStatus

data class RestoreStatusDto(
    val status: RestoreStatus,
    val message: String? = null
)