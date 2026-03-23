package com.oaknroast.frontend.ui.screens.authorizationScreens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.dropdown.CountryCodeDropdown
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.dropdown.CountryCode

import com.oaknroast.frontend.ui.components.AuthErrorMessage


@Composable
fun LoginScreen(
    onLoginClick: (fullPhoneNumber: String) -> Unit,
    onBackClick: () -> Unit,
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    val countryOptions = remember {
        listOf(
            CountryCode("🇨🇾", "Cyprus", "+357"),
            CountryCode("🇬🇷", "Greece", "+30")
        )
    }

    var selectedCountry by remember { mutableStateOf(countryOptions.first()) }
    var phone by rememberSaveable { mutableStateOf("") }

    val canSubmit = phone.isNotBlank() && !isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        TitleText(text = "Welcome Back")

        Spacer(modifier = Modifier.height(8.dp))

        SubtitleText(
            text = "Login with your phone number to continue.",
        )

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            AuthErrorMessage(message = errorMessage)
        }

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CountryCodeDropdown(
                selectedCountry = selectedCountry,
                options = countryOptions,
                onCountrySelected = { selectedCountry = it },
                modifier = Modifier.width(110.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            TextField(
                value = phone,
                onValueChange = { phone = it.filter(Char::isDigit) },
                label = "Phone number",
                placeholder = "Enter phone number",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        PrimaryButton(
            text = if (isLoading) "Please wait..." else "Send OTP",
            onClick = {
                val fullPhoneNumber = selectedCountry.dialCode + phone
                onLoginClick(fullPhoneNumber)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = canSubmit
        )

        Spacer(modifier = Modifier.height(12.dp))

        SecondaryButton(
            text = "Back",
            onClick = onBackClick
        )
    }
}