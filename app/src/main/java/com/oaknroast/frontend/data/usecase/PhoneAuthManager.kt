package com.oaknroast.frontend.data.usecase

import android.app.Activity
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class PhoneAuthManager(
    private val activity: Activity,
    private val onCodeSent: (String) -> Unit,
    private val onLoginSuccess: (String?) -> Unit
) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val callbacks =
        object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.e("OTP", "Verification failed: ${e.message}")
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

        val credential = PhoneAuthProvider.getCredential(
            verificationId,
            code
        )

        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {

        auth.signInWithCredential(credential)
            .addOnSuccessListener {
                onLoginSuccess(it.user?.phoneNumber)
            }
            .addOnFailureListener {
                Log.e("OTP", "Login failed: ${it.message}")
            }
    }
}