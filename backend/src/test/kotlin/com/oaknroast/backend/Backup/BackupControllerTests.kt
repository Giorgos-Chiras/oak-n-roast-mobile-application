package com.oaknroast.backend.Backup

import com.oaknroast.backend.TestSecurityConfig
import com.oaknroast.backend.backup.dto.ActionResultDto
import com.oaknroast.backend.backup.dto.BackupResponseDto
import com.oaknroast.backend.backup.dto.RestoreRequestDto
import com.oaknroast.backend.backup.enums.BackupStatus
import com.oaknroast.backend.backup.enums.BackupType
import com.oaknroast.backend.backup.exceptions.BackupNotFoundException
import com.oaknroast.backend.backup.exceptions.BackupRestoreException
import com.oaknroast.backend.backup.service.BackupService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willThrow
import org.mockito.kotlin.then
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.context.annotation.Import
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.ActiveProfiles
import java.time.LocalDateTime

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
@EnableMethodSecurity
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BackupControllerTests {

    @MockBean
    private lateinit var backupService: BackupService

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    private fun authHeaders(token: String): HttpHeaders {
        return HttpHeaders().apply {
            setBearerAuth(token)
        }
    }

    private fun adminEntity(): HttpEntity<Void> = HttpEntity(authHeaders("admin-token"))
    private fun cashierEntity(): HttpEntity<Void> = HttpEntity(authHeaders("cashier-token"))
    private fun customerEntity(): HttpEntity<Void> = HttpEntity(authHeaders("customer-token"))

    private fun <T> adminEntity(body: T): HttpEntity<T> = HttpEntity(body, authHeaders("admin-token"))
    private fun <T> cashierEntity(body: T): HttpEntity<T> = HttpEntity(body, authHeaders("cashier-token"))
    private fun <T> customerEntity(body: T): HttpEntity<T> = HttpEntity(body, authHeaders("customer-token"))

    private lateinit var manualBackupDto: BackupResponseDto
    private lateinit var dailyBackupDto: BackupResponseDto

    @BeforeEach
    fun setUp() {
        manualBackupDto = BackupResponseDto(
            id = 1L,
            type = BackupType.MANUAL,
            status = BackupStatus.SUCCESS,
            fileName = "manual-backup-2026-04-15_10-00-00.sql",
            createdAt = LocalDateTime.of(2026, 4, 15, 10, 0, 0),
            fileSizeBytes = 2048L,
            checksumSha256 = "abc123def456",
            errorMessage = null
        )

        dailyBackupDto = BackupResponseDto(
            id = 2L,
            type = BackupType.DAILY,
            status = BackupStatus.SUCCESS,
            fileName = "daily-backup-2026-04-15_02-00-00.sql",
            createdAt = LocalDateTime.of(2026, 4, 15, 2, 0, 0),
            fileSizeBytes = 4096L,
            checksumSha256 = "xyz789uvw000",
            errorMessage = null
        )
    }

    @Test
    fun shouldCreateManualBackupTest() {
        given(backupService.createManualBackup()).willReturn(manualBackupDto)

        val response = restTemplate.exchange(
            "/api/backups/manual",
            HttpMethod.POST,
            adminEntity(),
            BackupResponseDto::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val backup = response.body
        assertThat(backup).isNotNull
        assertThat(backup?.id).isEqualTo(1L)
        assertThat(backup?.type).isEqualTo(BackupType.MANUAL)
        assertThat(backup?.status).isEqualTo(BackupStatus.SUCCESS)
        assertThat(backup?.fileName).isEqualTo("manual-backup-2026-04-15_10-00-00.sql")
        assertThat(backup?.fileSizeBytes).isEqualTo(2048L)
        assertThat(backup?.checksumSha256).isEqualTo("abc123def456")
        assertThat(backup?.errorMessage).isNull()
    }

    @Test
    fun shouldGetAllBackupsTest() {
        given(backupService.listBackups()).willReturn(listOf(manualBackupDto, dailyBackupDto))

        val response = restTemplate.exchange(
            "/api/backups",
            HttpMethod.GET,
            adminEntity(),
            Array<BackupResponseDto>::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
        assertThat(response.body?.size).isEqualTo(2)
        assertThat(response.body?.get(0)?.id).isEqualTo(1L)
        assertThat(response.body?.get(1)?.id).isEqualTo(2L)
    }

    @Test
    fun shouldGetBackupByIdTest() {
        given(backupService.getBackup(1L)).willReturn(manualBackupDto)

        val response = restTemplate.exchange(
            "/api/backups/1",
            HttpMethod.GET,
            adminEntity(),
            BackupResponseDto::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)

        val backup = response.body
        assertThat(backup).isNotNull
        assertThat(backup?.id).isEqualTo(1L)
        assertThat(backup?.type).isEqualTo(BackupType.MANUAL)
    }

    @Test
    fun shouldStartRestoreBackupSuccessfully() {
        val request = RestoreRequestDto(backupId = 1L)

        val response = restTemplate.exchange(
            "/api/backups/restore",
            HttpMethod.POST,
            adminEntity(request),
            ActionResultDto::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
        assertThat(response.body?.success).isTrue()
        assertThat(response.body?.message).isEqualTo("Restore started")

        then(backupService).should().startRestoreBackup(1L)
        then(backupService).shouldHaveNoMoreInteractions()
    }

    @Test
    fun shouldForbidRestoreBackupForNonAdmin() {
        val request = RestoreRequestDto(backupId = 1L)

        val response = restTemplate.exchange(
            "/api/backups/restore",
            HttpMethod.POST,
            customerEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)

        then(backupService).shouldHaveNoInteractions()
    }

    @Test
    fun shouldReturnServerErrorWhenRestoreIsAlreadyRunning() {
        willThrow(BackupRestoreException("A restore is already in progress"))
            .given(backupService)
            .startRestoreBackup(1L)

        val request = RestoreRequestDto(backupId = 1L)

        val response = restTemplate.exchange(
            "/api/backups/restore",
            HttpMethod.POST,
            adminEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR)
        assertThat(response.body).isEqualTo("A restore is already in progress")

        then(backupService).should().startRestoreBackup(1L)
    }

    @Test
    fun customerShouldNotCreateManualBackupTest() {
        val response = restTemplate.exchange(
            "/api/backups/manual",
            HttpMethod.POST,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun customerShouldNotGetAllBackupsTest() {
        val response = restTemplate.exchange(
            "/api/backups",
            HttpMethod.GET,
            customerEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun customerShouldNotRestoreBackupTest() {
        val request = RestoreRequestDto(backupId = 1L)

        val response = restTemplate.exchange(
            "/api/backups/restore",
            HttpMethod.POST,
            customerEntity(request),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.FORBIDDEN)
    }

    @Test
    fun shouldReturnNotFoundWhenBackupDoesNotExistTest() {
        given(backupService.getBackup(999L))
            .willThrow(BackupNotFoundException("Backup not found: 999"))

        val response = restTemplate.exchange(
            "/api/backups/999",
            HttpMethod.GET,
            adminEntity(),
            String::class.java
        )

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }
}