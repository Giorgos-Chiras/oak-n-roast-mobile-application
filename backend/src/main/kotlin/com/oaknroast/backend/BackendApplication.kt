package com.oaknroast.backend

import com.oaknroast.backend.backup.AppBackupProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableConfigurationProperties(AppBackupProperties::class)
@EnableScheduling

class BackendApplication

fun main(args: Array<String>) {
	runApplication<BackendApplication>(*args)
}


