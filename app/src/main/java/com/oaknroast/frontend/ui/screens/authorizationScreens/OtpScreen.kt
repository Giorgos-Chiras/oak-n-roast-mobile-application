package com.oaknroast.frontend.ui.screens.authorizationScreens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.utils.PhoneAuthManager
import kotlinx.coroutines.delay

@Composable
fun OtpScreen(
    phoneNumber: String,
    onLoginSuccess: (String?) -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return

    var otpCode by rememberSaveable { mutableStateOf("") }
    var verificationId by rememberSaveable { mutableStateOf<String?>(null) }
    var statusMessage by rememberSaveable {
        mutableStateOf("We sent a verification code to $phoneNumber")
    }
    var secondsRemaining by rememberSaveable { mutableStateOf(60) }

    val phoneAuthManager = remember(activity) {
        PhoneAuthManager(
            activity = activity,
            onCodeSent = { returnedVerificationId ->
                verificationId = returnedVerificationId
                statusMessage = "OTP sent to $phoneNumber"
                secondsRemaining = 60
            },
            onLoginSuccess = { verifiedPhone ->
                statusMessage = "Phone verified successfully."
                onLoginSuccess(verifiedPhone)
            }
        )
    }

    LaunchedEffect(phoneNumber) {
        phoneAuthManager.sendOtp(phoneNumber)
    }

    LaunchedEffect(secondsRemaining) {
        if (secondsRemaining > 0) {
            delay(1000)
            secondsRemaining--
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            TitleText(text = "Enter OTP")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(text = "Verify your phone number")

            Spacer(modifier = Modifier.height(12.dp))


            Spacer(modifier = Modifier.height(6.dp))

            BodyText(text = statusMessage)

            Spacer(modifier = Modifier.height(28.dp))

            TextField(
                value = otpCode,
                onValueChange = { otpCode = it.filter(Char::isDigit) },
                label = "OTP code",
                placeholder = "Enter 6-digit code",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = "Verify OTP",
                onClick = {
                    verificationId?.let { id ->
                        phoneAuthManager.verifyOtp(id, otpCode.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !verificationId.isNullOrBlank() && otpCode.isNotBlank()
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (secondsRemaining > 0) {
                BodyText(
                    text = "Resend available in ${secondsRemaining}s"
                )
            } else {
                SecondaryButton(
                    text = "Resend OTP",
                    onClick = {
                        phoneAuthManager.sendOtp(phoneNumber)
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Back to Login",
                onClick = onBackToLogin
            )
        }
    }
}