package com.oaknroast.frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.oaknroast.frontend.PhoneAuthManager

class MainActivity : ComponentActivity() {

    private var verificationId: String? = null
    private lateinit var phoneAuthManager: PhoneAuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        phoneAuthManager = PhoneAuthManager(
            activity = this,
            onCodeSent = { id ->
                verificationId = id
            },
            onLoginSuccess = { phone ->
                println("Login success: $phone")
            }
        )

        setContent {
            OTPTestScreen(
                onSendOtp = { phone ->
                    phoneAuthManager.sendOtp(phone)
                },
                onVerifyOtp = { code ->
                    verificationId?.let {
                        phoneAuthManager.verifyOtp(it, code)
                    }
                }
            )
        }
    }
}