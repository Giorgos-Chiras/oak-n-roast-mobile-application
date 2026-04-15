package com.oaknroast.backend.backup.model

import com.oaknroast.backend.backup.enums.BackupStatus
import com.oaknroast.backend.backup.enums.BackupType
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "backups")
class Backup(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var type: BackupType = BackupType.MANUAL,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: BackupStatus = BackupStatus.RUNNING,

    @Column(nullable = false, length = 255)
    var fileName: String = "",

    @Column(nullable = false, length = 1000)
    var filePath: String = "",

    @Column(nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column
    var fileSizeBytes: Long? = null,

    @Column(length = 64)
    var checksumSha256: String? = null,

    @Column(length = 2000)
    var errorMessage: String? = null
)