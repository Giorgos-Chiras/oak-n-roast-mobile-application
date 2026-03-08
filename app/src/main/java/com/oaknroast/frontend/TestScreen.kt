package com.oaknroast.frontend


import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OTPTestScreen(
    onSendOtp: (String) -> Unit,
    onVerifyOtp: (String) -> Unit
) {

    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text("Firebase OTP Test")

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number (+15555550123)") }
        )

        Button(onClick = { onSendOtp(phone) }) {
            Text("Send OTP")
        }

        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("OTP Code") }
        )

        Button(onClick = { onVerifyOtp(code) }) {
            Text("Verify OTP")
        }
    }
}