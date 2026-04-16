package com.oaknroast.backend.backup.controller

import com.oaknroast.backend.backup.dto.ActionResultDto
import com.oaknroast.backend.backup.dto.BackupResponseDto
import com.oaknroast.backend.backup.dto.RestoreRequestDto
import com.oaknroast.backend.backup.dto.RestoreStatusDto
import com.oaknroast.backend.backup.exceptions.BackupCreationException
import com.oaknroast.backend.backup.exceptions.BackupNotFoundException
import com.oaknroast.backend.backup.exceptions.BackupRestoreException
import com.oaknroast.backend.backup.service.BackupService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/backups")
class BackupController(
    private val backupService: BackupService
) {

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/manual")
    fun createManualBackup(): BackupResponseDto {
        return backupService.createManualBackup()
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    fun listBackups(): List<BackupResponseDto> {
        return backupService.listBackups()
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    fun getBackup(@PathVariable id: Long): BackupResponseDto {
        return backupService.getBackup(id)
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/restore/status")
    fun getRestoreStatus(): RestoreStatusDto {
        return backupService.getRestoreStatus()
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/restore")
    fun restoreBackup(@RequestBody request: RestoreRequestDto): ActionResultDto {
        backupService.startRestoreBackup(request.backupId)
        return ActionResultDto(
            success = true,
            message = "Restore started"
        )
    }

    @ControllerAdvice
    class BackupExceptionHandler {

        @ExceptionHandler(BackupNotFoundException::class)
        fun handleBackupNotFound(ex: BackupNotFoundException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.message ?: "Backup not found")
        }

        @ExceptionHandler(BackupCreationException::class)
        fun handleBackupCreation(ex: BackupCreationException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ex.message ?: "Backup creation failed")
        }

        @ExceptionHandler(BackupRestoreException::class)
        fun handleBackupRestore(ex: BackupRestoreException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ex.message ?: "Backup restore failed")
        }


        @ExceptionHandler(AccessDeniedException::class)
        fun handleAccessDenied(ex: AccessDeniedException): ResponseEntity<String> {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Access denied")
        }
    }
}