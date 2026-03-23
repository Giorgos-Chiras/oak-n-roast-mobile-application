package com.oaknroast.backend.configs

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.ClassPathResource
import java.io.ByteArrayInputStream
import javax.annotation.PostConstruct

@Configuration
class FirebaseConfig {

    @PostConstruct
    fun initializeFirebase() {
        try {
            val serviceAccount = try {
                val envJson = System.getenv("FIREBASE_SERVICE_ACCOUNT_JSON")

                if (!envJson.isNullOrBlank()) {
                    ByteArrayInputStream(envJson.toByteArray())
                } else {
                    ClassPathResource("firebase-service-account.json").inputStream
                }
            } catch (e: Exception) {
                throw RuntimeException("Firebase config not found", e)
            }
            val options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build()
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }
}