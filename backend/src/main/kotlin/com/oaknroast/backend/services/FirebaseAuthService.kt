package com.oaknroast.backend.services

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseToken
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class FirebaseAuthService {

    fun verifyIdToken(firebaseIdToken: String): FirebaseToken {
        return try {
            FirebaseAuth.getInstance().verifyIdToken(firebaseIdToken)
        } catch (e: Exception) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Firebase token")
        }
    }
}