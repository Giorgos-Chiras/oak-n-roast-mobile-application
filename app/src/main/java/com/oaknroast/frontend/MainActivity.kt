package com.oaknroast.frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oaknroast.frontend.ui.theme.BlackBackground
import com.oaknroast.frontend.ui.theme.DarkGray
import com.oaknroast.frontend.ui.theme.LightGrayText
import com.oaknroast.frontend.ui.theme.OakNRoastTheme
import com.oaknroast.frontend.ui.theme.OakOrange

class MainActivity : ComponentActivity() {

    private var verificationId: String? = null
    private lateinit var phoneAuthManager: PhoneAuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        phoneAuthManager = PhoneAuthManager(
            activity = this,
            onCodeSent = { id ->
                verificationId = id
            },
            onLoginSuccess = { phone ->
                loggedInPhone = phone ?: ""
            }
        )

        setContent {
            OakNRoastTheme {
                MainScreen(
                    onSendOtp = { phone ->
                        phoneAuthManager.sendOtp(phone)
                    },
                    onVerifyOtp = { code ->
                        verificationId?.let { id ->
                            phoneAuthManager.verifyOtp(id, code)
                        }
                    },
                    getLoggedInPhone = { loggedInPhone }
                )
            }
        }
    }

    companion object {
        var loggedInPhone by mutableStateOf("")
    }
}

@Composable
fun MainScreen(
    onSendOtp: (String) -> Unit,
    onVerifyOtp: (String) -> Unit,
    getLoggedInPhone: () -> String
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Home", "Order", "Coupons", "News", "Account")

    Scaffold(
        containerColor = BlackBackground,
        bottomBar = {
            BottomNavBar(
                tabs = tabs,
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen()
                1 -> SimpleCenterText("Order screen coming soon")
                2 -> SimpleCenterText("Your coupons will appear here")
                3 -> SimpleCenterText("News feed screen coming soon")
                4 -> AccountScreen(
                    onSendOtp = onSendOtp,
                    onVerifyOtp = onVerifyOtp,
                    loggedInPhone = getLoggedInPhone()
                )
            }
        }
    }
}

@Composable
fun BottomNavBar(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkGray)
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, label ->
                TextButton(onClick = { onTabSelected(index) }) {
                    Text(
                        text = label,
                        color = if (selectedIndex == index) OakOrange else LightGrayText,
                        fontSize = 12.sp,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackBackground)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.oak_logo),
                contentDescription = "Oak n Roast Logo",
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Oak n Roast",
                    color = OakOrange,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Welcome back 👋",
                    color = LightGrayText,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkGray),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Your balance",
                    color = LightGrayText,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "€ 23.40",
                    color = OakOrange,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Earn cashback with every coffee ☕",
                    color = LightGrayText,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Latest news",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        NewsCard(
            title = "Pumpkin Spice Week!",
            body = "Get 20% off all pumpkin drinks this week at Oak n Roast.",
            tag = "Promotion"
        )

        Spacer(modifier = Modifier.height(10.dp))

        NewsCard(
            title = "New store opening",
            body = "We just opened a new Oak n Roast at the city center. Come say hi!",
            tag = "Announcement"
        )
    }
}

@Composable
fun AccountScreen(
    onSendOtp: (String) -> Unit,
    onVerifyOtp: (String) -> Unit,
    loggedInPhone: String
) {
    var showOtpFlow by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Account",
            color = OakOrange,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (loggedInPhone.isNotBlank()) {
            Text(
                text = "Logged in as:",
                color = LightGrayText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = loggedInPhone,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = "Login or register using OTP.",
                color = LightGrayText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (!showOtpFlow) {
                Button(onClick = { showOtpFlow = true }) {
                    Text("Profile / Login")
                }
            } else {
                OTPTestScreen(
                    onSendOtp = onSendOtp,
                    onVerifyOtp = onVerifyOtp
                )
            }
        }
    }
}

@Composable
fun NewsCard(title: String, body: String, tag: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkGray),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = tag.uppercase(),
                color = OakOrange,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                color = LightGrayText,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun SimpleCenterText(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackBackground),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 18.sp
        )
    }
}