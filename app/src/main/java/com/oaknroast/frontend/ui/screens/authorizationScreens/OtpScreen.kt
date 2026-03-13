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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.BodyText
import com.oaknroast.frontend.ui.components.DropdownMenu
import com.oaknroast.frontend.ui.components.SubtitleText
import com.oaknroast.frontend.ui.components.TextField
import com.oaknroast.frontend.ui.components.TitleText
import com.oaknroast.frontend.ui.components.PrimaryButton
import com.oaknroast.frontend.data.usecase.PhoneAuthManager

@Composable
fun OtpScreen(
    onLoginSuccess: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return

    val countryOptions = remember {
        listOf("Cyprus (+357)", "Greece (+30)")
    }

    val countryCodeMap = remember {
        mapOf(
            "Cyprus (+357)" to "+357",
            "Greece (+30)" to "+30"
        )
    }

    var selectedCountry by rememberSaveable { mutableStateOf(countryOptions.first()) }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var otpCode by rememberSaveable { mutableStateOf("") }
    var verificationId by rememberSaveable { mutableStateOf<String?>(null) }
    var statusMessage by rememberSaveable {
        mutableStateOf("Enter your phone number to receive an OTP.")
    }

    val phoneAuthManager = remember(activity) {
        PhoneAuthManager(
            activity = activity,
            onCodeSent = { returnedVerificationId ->
                verificationId = returnedVerificationId
                statusMessage = "OTP sent successfully. Enter the code below."
            },
            onLoginSuccess = { phone ->
                statusMessage = "Login successful."
                onLoginSuccess(phone)
            }
        )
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

            TitleText(text = "Phone Verification")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(text = "Login with your phone number and OTP.")

            Spacer(modifier = Modifier.height(12.dp))

            BodyText(text = statusMessage)

            Spacer(modifier = Modifier.height(28.dp))

            BodyText(text = "Country")

            Spacer(modifier = Modifier.height(8.dp))

            DropdownMenu(
                selectedText = selectedCountry,
                options = countryOptions,
                onOptionSelected = { selectedCountry = it },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it.filter(Char::isDigit) },
                label = "Phone number",
                placeholder = "Enter phone number",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = "Send OTP",
                onClick = {
                    val dialCode = countryCodeMap[selectedCountry].orEmpty()
                    val fullPhoneNumber = dialCode + phoneNumber.trim()
                    phoneAuthManager.sendOtp(fullPhoneNumber)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = phoneNumber.isNotBlank()
            )

            Spacer(modifier = Modifier.height(28.dp))

            TextField(
                value = otpCode,
                onValueChange = { otpCode = it.filter(Char::isDigit) },
                label = "OTP code",
                placeholder = "Enter OTP code",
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
        }
    }
}