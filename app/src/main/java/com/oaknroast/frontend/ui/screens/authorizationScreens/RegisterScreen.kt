package com.oaknroast.frontend.ui.screens.authorizationScreens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.dropdown.CountryCode
import com.oaknroast.frontend.ui.components.dropdown.CountryCodeDropdown
import com.oaknroast.frontend.ui.components.error.AuthErrorMessage
import com.oaknroast.frontend.ui.components.text.*
import com.oaknroast.frontend.utils.isValidEmail

@OptIn(ExperimentalMaterial3Api::class)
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

    HandleBackPress(
        onBack = onBackToLogin,
    )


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
                text = "Create an account and enjoy rewards with every coffee."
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
                verticalAlignment = Alignment.Top
            ) {
                CountryCodeDropdown(
                    selectedCountry = selectedCountry,
                    options = countryOptions,
                    onCountrySelected = { selectedCountry = it },
                    modifier = Modifier
                        .width(128.dp)
                        .padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                NumberTextField(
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