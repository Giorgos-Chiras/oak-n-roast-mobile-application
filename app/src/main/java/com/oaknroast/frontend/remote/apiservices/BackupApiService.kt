package com.oaknroast.frontend.remote.apiservices


import com.oaknroast.frontend.model.BackupDTOs.ActionResultDTO
import com.oaknroast.frontend.model.BackupDTOs.BackupResponseDTO
import com.oaknroast.frontend.model.BackupDTOs.RestoreRequestDTO
import com.oaknroast.frontend.model.BackupDTOs.RestoreStatusDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
interface BackupApiService {

    @POST("/api/backups/manual")
    suspend fun createManualBackup(): Response<BackupResponseDTO>

    @GET("/api/backups")
    suspend fun getAllBackups(): Response<List<BackupResponseDTO>>

    @GET("/api/backups/{id}")
    suspend fun getBackupById(
        @Path("id") id: Long
    ): Response<BackupResponseDTO>

    @POST("/api/backups/restore")
    suspend fun restoreBackup(
        @Body request: RestoreRequestDTO
    ): Response<ActionResultDTO>

    @GET("/api/backups/restore/status")
    suspend fun getRestoreStatus(): Response<RestoreStatusDto>
}