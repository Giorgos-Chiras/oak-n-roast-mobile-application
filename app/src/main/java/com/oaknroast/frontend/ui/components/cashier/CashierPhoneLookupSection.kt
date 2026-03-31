package com.oaknroast.frontend.ui.components.cashier

import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.dropdown.CountryCode
import com.oaknroast.frontend.ui.components.dropdown.CountryCodeDropdown
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TextField
import com.oaknroast.frontend.ui.components.text.TitleText

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun CashierPhoneLookupSection(
    isLoading: Boolean,
    onLookup: (String) -> Unit,
    onBackToScan: () -> Unit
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
        modifier = Modifier.fillMaxWidth()
    ) {
        TitleText(text = "Find Customer")

        Spacer(modifier = Modifier.height(8.dp))

        SubtitleText(
            text = "Enter the customer's phone number to retrieve cashback details."
        )

        Spacer(modifier = Modifier.height(24.dp))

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

        Spacer(modifier = Modifier.height(20.dp))

        PrimaryButton(
            text = if (isLoading) "Please wait..." else "Retrieve Cashback",
            onClick = {
                val fullPhoneNumber = selectedCountry.dialCode + phone
                onLookup(fullPhoneNumber)
            },
            enabled = canSubmit
        )

        Spacer(modifier = Modifier.height(12.dp))

        SecondaryButton(
            text = "Back to Scan",
            onClick = onBackToScan
        )
    }
}