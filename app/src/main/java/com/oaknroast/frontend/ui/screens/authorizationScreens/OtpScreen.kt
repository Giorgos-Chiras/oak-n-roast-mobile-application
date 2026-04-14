package com.oaknroast.frontend.ui.screens.authorizationScreens

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.utils.PhoneAuthManager
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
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

    var secondsRemaining by rememberSaveable { mutableStateOf(60) }
    var otpErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    var displayedError = otpErrorMessage ?: errorMessage

    if (displayedError?.startsWith("The format of the phone number provided is incorrect") == true) {
        displayedError = "Invalid phone number"
    }

    val phoneAuthManager = remember(activity) {
        PhoneAuthManager(
            activity = activity,
            onCodeSent = { returnedVerificationId ->
                verificationId = returnedVerificationId
                secondsRemaining = 60
                otpErrorMessage = null
            },
            onVerificationSuccess = { firebaseToken ->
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

    HandleBackPress(
        onBack = onBackToLogin,
    )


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
            Spacer(modifier = Modifier.height(24.dp))

            TitleText(text = "Verify your phone number")

            Spacer(modifier = Modifier.height(8.dp))

            val formattedPhoneNumber = phoneNumber.replace("+357" , "")

            SubtitleText(
                text = "Enter the 6-digit verification code sent to $formattedPhoneNumber"
            )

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