package com.oaknroast.frontend.repository

import com.oaknroast.frontend.model.BackupDTOs.ActionResultDTO
import com.oaknroast.frontend.model.BackupDTOs.BackupResponseDTO
import com.oaknroast.frontend.model.BackupDTOs.RestoreRequestDTO
import com.oaknroast.frontend.model.BackupDTOs.RestoreStatusDto
import com.oaknroast.frontend.remote.apiservices.BackupApiService
import com.oaknroast.frontend.remote.safeApiCall


class BackupRepository(
    private val apiService: BackupApiService
) {

    suspend fun createManualBackup(): Result<BackupResponseDTO> {
        return safeApiCall {
            apiService.createManualBackup()
        }
    }

    suspend fun getAllBackups(): Result<List<BackupResponseDTO>> {
        return safeApiCall {
            apiService.getAllBackups()
        }
    }

    suspend fun getBackupById(id: Long): Result<BackupResponseDTO> {
        return safeApiCall {
            apiService.getBackupById(id)
        }
    }

    suspend fun restoreBackup(backupId: Long): Result<ActionResultDTO> {
        return safeApiCall {
            apiService.restoreBackup(RestoreRequestDTO(backupId))
        }
    }

    suspend fun getRestoreStatus(): Result<RestoreStatusDto> {
        return safeApiCall {
            apiService.getRestoreStatus()
        }
    }
}