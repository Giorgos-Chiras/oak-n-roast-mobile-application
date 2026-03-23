package com.oaknroast.frontend.ui.screens.authorizationScreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.AuthErrorMessage
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.components.dropdown.CountryCode
import com.oaknroast.frontend.ui.components.dropdown.CountryCodeDropdown
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.utils.isValidEmail

@Composable
fun RegisterScreen(
    onRegisterClick: (name: String, email: String, fullPhoneNumber: String) -> Unit,
    onBackToLogin: () -> Unit,
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    val countryOptions = remember {
        listOf(
            CountryCode("🇨🇾", "Cyprus", "+357"),
            CountryCode("🇬🇷", "Greece", "+30")
        )
    }

    var selectedCountry by remember {
        mutableStateOf(countryOptions.first())
    }

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }

    val isEmailValid = email.isBlank() || isValidEmail(email)
    val canSubmit = name.isNotBlank() &&
            email.isNotBlank() &&
            isValidEmail(email) &&
            phone.isNotBlank() &&
            !isLoading

    Box(
        modifier = Modifier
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

            TitleText(text = "Create Account")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(
                text = "Register to start ordering your favorite coffee."
            )

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                AuthErrorMessage(message = errorMessage)
            }

            Spacer(modifier = Modifier.height(28.dp))

            TextField(
                value = name,
                onValueChange = { name = it },
                label = "Full name",
                placeholder = "Enter your name",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = email,
                onValueChange = { email = it.trim() },
                label = "Email address",
                placeholder = "Enter your email",
                modifier = Modifier.fillMaxWidth()
            )

            if (!isEmailValid) {
                Spacer(modifier = Modifier.height(8.dp))
                BodyText(
                    text = "Please enter a valid email address.",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CountryCodeDropdown(
                    selectedCountry = selectedCountry,
                    options = countryOptions,
                    onCountrySelected = { selectedCountry = it },
                    modifier = Modifier.width(120.dp)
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
                text = if (isLoading) "Please wait..." else "Register",
                onClick = {
                    val fullPhoneNumber = selectedCountry.dialCode + phone
                    onRegisterClick(
                        name.trim(),
                        email.trim(),
                        fullPhoneNumber.trim()
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canSubmit
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Back to Login",
                onClick = onBackToLogin
            )
        }
    }
}