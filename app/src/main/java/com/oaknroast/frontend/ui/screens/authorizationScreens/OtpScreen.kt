package com.oaknroast.frontend.ui.screens.authorizationScreens

import OakHeader
import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.utils.PhoneAuthManager
import kotlinx.coroutines.delay

@Composable
fun OtpScreen(
    phoneNumber: String,
    onVerificationSuccess: (String) -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return

    var otpCode by rememberSaveable { mutableStateOf("") }
    var verificationId by rememberSaveable { mutableStateOf<String?>(null) }
    var statusMessage by rememberSaveable {
        mutableStateOf("We sent a verification code to $phoneNumber")
    }
    var secondsRemaining by rememberSaveable { mutableStateOf(60) }
    var otpErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val displayedError = otpErrorMessage ?: errorMessage

    val phoneAuthManager = remember(activity) {
        PhoneAuthManager(
            activity = activity,
            onCodeSent = { returnedVerificationId ->
                verificationId = returnedVerificationId
                statusMessage = "OTP sent to $phoneNumber"
                secondsRemaining = 60
                otpErrorMessage = null
            },
            onVerificationSuccess = { firebaseToken ->
                statusMessage = "Phone verified successfully."
                otpErrorMessage = null
                onVerificationSuccess(firebaseToken)
            },
            onError = { error ->
                otpErrorMessage = error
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
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            OakHeader()
            Spacer(modifier = Modifier.height(24.dp))

            TitleText(text = "Enter OTP")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(text = "Verify your phone number")

            Spacer(modifier = Modifier.height(12.dp))

            BodyText(text = statusMessage)

            if (!displayedError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = displayedError,
                    color = Color.Red,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            NumberTextField(
                value = otpCode,
                onValueChange = {
                    otpCode = it.filter(Char::isDigit)
                    otpErrorMessage = null
                },
                label = "OTP code",
                placeholder = "Enter 6-digit code",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = if (isLoading) "Verifying..." else "Verify OTP",
                onClick = {
                    verificationId?.let { id ->
                        phoneAuthManager.verifyOtp(id, otpCode.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !verificationId.isNullOrBlank() && otpCode.length == 6 && !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (secondsRemaining > 0) {
                BodyText(text = "Resend available in ${secondsRemaining}s")
            } else {
                SecondaryButton(
                    text = "Resend OTP",
                    onClick = {
                        otpErrorMessage = null
                        phoneAuthManager.sendOtp(phoneNumber)
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Back",
                onClick = onBackToLogin
            )
        }
    }
}