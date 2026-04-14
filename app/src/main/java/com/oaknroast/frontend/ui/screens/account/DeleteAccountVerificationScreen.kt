package com.oaknroast.frontend.ui.screens.account

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.oaknroast.frontend.ui.components.error.AuthErrorMessage
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.NumberTextField
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.utils.PhoneAuthManager
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteAccountVerificationScreen(
    phoneNumber: String,
    isDeleting: Boolean,
    errorMessage: String? = null,
    onBack: () -> Unit,
    onVerificationSuccess: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return

    var otpCode by rememberSaveable { mutableStateOf("") }
    var verificationId by rememberSaveable { mutableStateOf<String?>(null) }

    var secondsRemaining by rememberSaveable { mutableStateOf(60) }
    var otpErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    var attemptsRemaining by rememberSaveable { mutableIntStateOf(3) }
    var showAttemptsExceededDialog by rememberSaveable { mutableStateOf(false) }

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
            onVerificationSuccess = {
                otpErrorMessage = null
                onVerificationSuccess()
            },
            onError = { error ->
                if (otpCode.length == 6 && attemptsRemaining > 0) {
                    attemptsRemaining -= 1

                    if (attemptsRemaining <= 0) {
                        otpErrorMessage = null
                        showAttemptsExceededDialog = true
                    } else {
                        otpErrorMessage = "Invalid Code. Please try again."
                    }
                } else {
                    otpErrorMessage = error
                }
            }
        )
    }

    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotBlank()) {
            phoneAuthManager.sendOtp(phoneNumber)
        }
    }

    LaunchedEffect(secondsRemaining) {
        if (secondsRemaining > 0) {
            delay(1000)
            secondsRemaining--
        }
    }

    HandleBackPress(
        onBack = onBack,
    )

    if (showAttemptsExceededDialog) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = {
                TitleText(
                    text = "Too many attempts",
                    color = OakOrange
                )
            },
            text = {
                SubtitleText(
                    text = "You have used all 3 attempts. Please try again."
                )
            },
            confirmButton = {
                PrimaryButton(
                    text = "OK",
                    onClick = {
                        showAttemptsExceededDialog = false
                        onBack()
                    }
                )
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            TitleText(text = "Verify account deletion")

            Spacer(modifier = Modifier.height(8.dp))

            val formattedPhoneNumber = phoneNumber.replace("+357", "")

            SubtitleText(
                text = "Enter the 6-digit verification code sent to $formattedPhoneNumber to continue with account deletion."
            )

            Spacer(modifier = Modifier.height(8.dp))

            BodyText(
                text = "Remaining attempts: $attemptsRemaining"
            )

            if (!displayedError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                AuthErrorMessage(message = displayedError)
            }

            Spacer(modifier = Modifier.height(28.dp))

            NumberTextField(
                value = otpCode,
                onValueChange = {
                    otpCode = it.filter(Char::isDigit).take(6)
                    otpErrorMessage = null
                },
                label = "OTP code",
                placeholder = "Enter 6-digit code",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = if (isDeleting) "Verifying..." else "Verify and Delete",
                onClick = {
                    if (attemptsRemaining <= 0) {
                        showAttemptsExceededDialog = true
                        return@PrimaryButton
                    }

                    if (otpCode.length != 6) {
                        otpErrorMessage = "Please enter a valid 6-digit OTP"
                        return@PrimaryButton
                    }

                    verificationId?.let { id ->
                        phoneAuthManager.verifyOtp(id, otpCode.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !verificationId.isNullOrBlank() &&
                        otpCode.length == 6 &&
                        !isDeleting &&
                        attemptsRemaining > 0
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
                onClick = onBack
            )
        }
    }
}