package com.oaknroast.frontend.ui.components.cashier

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.text.TextField

@Composable
fun PreviousOrdersPhoneSearchField(
    onPhoneQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit
) {
    var phone by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        TextField(
            value = phone,
            onValueChange = {
                phone = it.filter(Char::isDigit)
                onPhoneQueryChange(phone)
            },
            label = "Phone number",
            placeholder = "Enter customer phone number",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        PrimaryButton(
            text = "Search",
            onClick = onSearchClick,
            enabled = phone.isNotBlank()
        )
    }
}