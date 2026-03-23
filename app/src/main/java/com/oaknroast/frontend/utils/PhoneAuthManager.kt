package com.oaknroast.frontend.utils

import android.app.Activity
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

class PhoneAuthManager(
    private val activity: Activity,
    private val onCodeSent: (String) -> Unit,
    private val onVerificationSuccess: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val callbacks =
        object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.e("OTP", "Verification failed: ${e.message}", e)
                onError(e.message ?: "Failed to send verification code.")
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d("OTP", "OTP sent")
                onCodeSent(verificationId)
            }
        }

    fun sendOtp(phoneNumber: String) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyOtp(verificationId: String, code: String) {
        Log.d("OTP", "verifyOtp called with code=$code")

        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        Log.d("OTP", "signInWithCredential started")

        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                result.user
                    ?.getIdToken(true)
                    ?.addOnSuccessListener { tokenResult ->
                        val firebaseToken = tokenResult.token
                        if (firebaseToken != null) {
                            onVerificationSuccess(firebaseToken)
                        } else {
                            onError("Failed to get authentication token.")
                        }
                    }
                    ?.addOnFailureListener {
                        Log.e("OTP", "Token fetch failed: ${it.message}", it)
                        onError(it.message ?: "Failed to get authentication token.")
                    }
            }
            .addOnFailureListener { exception ->
                val message = when {
                    exception.message?.contains("invalid", ignoreCase = true) == true ->
                        "Invalid OTP. Please try again."
                    else ->
                        exception.message ?: "Verification failed."
                }

                Log.e("OTP", "Login failed: $message", exception)
                onError(message)
            }
    }
}