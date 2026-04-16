package com.oaknroast.backend.backup.service


import com.oaknroast.backend.backup.AppBackupProperties
import com.oaknroast.backend.backup.dto.BackupResponseDto
import com.oaknroast.backend.backup.dto.RestoreStatusDto
import com.oaknroast.backend.backup.enums.BackupStatus
import com.oaknroast.backend.backup.enums.BackupType
import com.oaknroast.backend.backup.enums.RestoreStatus
import com.oaknroast.backend.backup.exceptions.BackupNotFoundException
import com.oaknroast.backend.backup.exceptions.BackupRestoreException
import com.oaknroast.backend.backup.model.Backup
import com.oaknroast.backend.backup.repository.BackupRepository
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties
import org.springframework.stereotype.Service
import java.io.File
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Service
class BackupServiceImpl(
    private val backupRepository: BackupRepository,
    private val backupProperties: AppBackupProperties,
    private val dataSourceProperties: DataSourceProperties
) : BackupService {

    data class ParsedDbInfo(
        val host: String,
        val port: Int,
        val database: String
    )

    @Volatile
    private var restoreStatus: RestoreStatusDto = RestoreStatusDto(RestoreStatus.IDLE)

    override fun createManualBackup(): BackupResponseDto {
        return createBackup(BackupType.MANUAL).toDto()
    }

    override fun createDailyBackup(): BackupResponseDto {
        return createBackup(BackupType.DAILY).toDto()
    }

    override fun listBackups(): List<BackupResponseDto> {
        return backupRepository.findAllByOrderByCreatedAtDesc().map { it.toDto() }
    }

    override fun getBackup(id: Long): BackupResponseDto {
        return backupRepository.findById(id)
            .orElseThrow { BackupNotFoundException("Backup not found: $id") }
            .toDto()
    }

    override fun restoreBackup(backupId: Long): BackupResponseDto {
        val backup = backupRepository.findById(backupId)
            .orElseThrow { BackupNotFoundException("Backup not found: $backupId") }

        val backupFile = File(backup.filePath)
        if (!backupFile.exists()) {
            throw BackupNotFoundException("Backup file not found: ${backup.filePath}")
        }

        val db = parseJdbcUrl(dataSourceProperties.url!!)
        val username = dataSourceProperties.username!!
        val password = dataSourceProperties.password!!

        val command = listOf(
            backupProperties.restoreBinary,
            "--host=${db.host}",
            "--port=${db.port}",
            "--user=$username",
            "--password=$password",
            db.database
        )

        val processBuilder = ProcessBuilder(command)
        processBuilder.redirectInput(backupFile)
        processBuilder.redirectErrorStream(true)

        try {
            val process = processBuilder.start()
            val output = process.inputStream.bufferedReader().readText()
            val exitCode = process.waitFor()

            if (exitCode != 0) {
                throw BackupRestoreException("Restore failed: $output")
            }
        } catch (ex: BackupRestoreException) {
            throw ex
        } catch (ex: Exception) {
            throw BackupRestoreException(ex.message ?: "Restore failed")
        }

        return backup.toDto()
    }

    override fun getRestoreStatus(): RestoreStatusDto = restoreStatus

    override fun startRestoreBackup(backupId: Long) {
        if (restoreStatus.status == RestoreStatus.RUNNING) {
            throw BackupRestoreException("A restore is already in progress")
        }

        restoreStatus = RestoreStatusDto(RestoreStatus.RUNNING, "Restore in progress")

        Thread {
            try {
                restoreBackupInternal(backupId)
                restoreStatus = RestoreStatusDto(RestoreStatus.SUCCESS, "Restore completed")
            } catch (ex: Exception) {
                restoreStatus = RestoreStatusDto(
                    RestoreStatus.FAILED,
                    ex.message ?: "Restore failed"
                )
            }
        }.start()
    }

    override fun cleanupOldBackups() {
        val cutoff = LocalDateTime.now().minusDays(backupProperties.keepDays)

        val oldBackups = backupRepository.findAllByOrderByCreatedAtDesc()
            .filter { it.createdAt.isBefore(cutoff) }

        oldBackups.forEach { backup ->
            try {
                Files.deleteIfExists(Path.of(backup.filePath))
            } catch (_: Exception) {
            }
            backupRepository.delete(backup)
        }
    }


    private fun createBackup(type: BackupType): Backup {
        val cyprusZone = ZoneId.of("Europe/Nicosia")

        val timestamp = LocalDateTime.now(cyprusZone)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))

        val fileName = "${type.name.lowercase()}-backup-$timestamp.sql"
        val backupDir = Path.of(backupProperties.directory)
        Files.createDirectories(backupDir)

        val backupPath = backupDir.resolve(fileName)

        var backup = Backup(
            type = type,
            status = BackupStatus.RUNNING,
            fileName = fileName,
            filePath = backupPath.toAbsolutePath().toString()
        )

        backup = backupRepository.save(backup)

        try {
            val db = parseJdbcUrl(dataSourceProperties.url!!)
            val username = dataSourceProperties.username!!
            val password = dataSourceProperties.password!!

            val command = listOf(
                backupProperties.dumpBinary,
                "--host=${db.host}",
                "--port=${db.port}",
                "--user=$username",
                "--password=$password",
                "--single-transaction",
                "--quick",
                "--routines",
                "--triggers",
                "--events",
                "--hex-blob",
                db.database
            )

            val processBuilder = ProcessBuilder(command)
            processBuilder.redirectOutput(backupPath.toFile())
            processBuilder.redirectErrorStream(true)

            val process = processBuilder.start()
            val output = process.inputStream.bufferedReader().readText()
            val exitCode = process.waitFor()

            if (exitCode != 0) {
                throw IllegalStateException("Backup failed: $output")
            }

            val bytes = Files.readAllBytes(backupPath)

            backup.status = BackupStatus.SUCCESS
            backup.fileSizeBytes = bytes.size.toLong()
            backup.checksumSha256 = sha256(bytes)
            backup.errorMessage = null

        } catch (e: Exception) {
            backup.status = BackupStatus.FAILED
            backup.errorMessage = e.message
        }

        return backupRepository.save(backup)
    }

    private fun restoreBackupInternal(backupId: Long): BackupResponseDto {
        val backup = backupRepository.findById(backupId)
            .orElseThrow { BackupNotFoundException("Backup not found: $backupId") }

        val backupFile = File(backup.filePath)
        if (!backupFile.exists()) {
            throw BackupNotFoundException("Backup file not found: ${backup.filePath}")
        }

        val db = parseJdbcUrl(dataSourceProperties.url!!)
        val username = dataSourceProperties.username!!
        val password = dataSourceProperties.password!!

        val command = listOf(
            backupProperties.restoreBinary,
            "--host=${db.host}",
            "--port=${db.port}",
            "--user=$username",
            "--password=$password",
            db.database
        )

        val processBuilder = ProcessBuilder(command)
        processBuilder.redirectInput(backupFile)
        processBuilder.redirectErrorStream(true)

        try {
            val process = processBuilder.start()
            val output = process.inputStream.bufferedReader().readText()
            val exitCode = process.waitFor()

            if (exitCode != 0) {
                throw BackupRestoreException("Restore failed: $output")
            }
        } catch (ex: BackupRestoreException) {
            throw ex
        } catch (ex: Exception) {
            throw BackupRestoreException(ex.message ?: "Restore failed")
        }

        return backup.toDto()
    }

    private fun sha256(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }

    private fun Backup.toDto(): BackupResponseDto {
        return BackupResponseDto(
            id = this.id!!,
            type = this.type,
            status = this.status,
            fileName = this.fileName,
            createdAt = this.createdAt,
            fileSizeBytes = this.fileSizeBytes,
            checksumSha256 = this.checksumSha256,
            errorMessage = this.errorMessage
        )
    }

    private fun parseJdbcUrl(jdbcUrl: String): ParsedDbInfo {
        val raw = jdbcUrl.removePrefix("jdbc:")
        val uri = URI(raw)

        return ParsedDbInfo(
            host = uri.host,
            port = if (uri.port == -1) 3306 else uri.port,
            database = uri.path.removePrefix("/")
        )
    }

}