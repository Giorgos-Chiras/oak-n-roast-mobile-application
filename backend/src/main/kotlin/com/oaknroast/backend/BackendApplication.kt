package com.oaknroast.backend

import com.oaknroast.backend.appUpdate.model.AndroidUpdateProperties
import com.oaknroast.backend.backup.AppBackupProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling
import java.util.*

@SpringBootApplication
@EnableConfigurationProperties(AppBackupProperties::class, AndroidUpdateProperties::class)
@EnableScheduling

class BackendApplication

fun main(args: Array<String>) {
	TimeZone.setDefault(TimeZone.getTimeZone("Europe/Nicosia"))

	runApplication<BackendApplication>(*args)
}


