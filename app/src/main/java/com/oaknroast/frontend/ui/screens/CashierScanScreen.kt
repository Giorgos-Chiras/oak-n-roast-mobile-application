package com.oaknroast.frontend.ui.screens

import OakHeader
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.cashier.CashbackLookupCard
import com.oaknroast.frontend.ui.components.cashier.CashierPhoneLookupSection
import com.oaknroast.frontend.ui.components.cashier.CouponScannerBottomSheet
import com.oaknroast.frontend.ui.components.coupons.CouponLookupCard
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.utils.QrParser
import com.oaknroast.frontend.viewmodel.cashier.CashierScanUiState
import com.oaknroast.frontend.viewmodel.cashier.CashierScanViewModel

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@Composable
fun CashierScanScreen(
    viewModel: CashierScanViewModel
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var showScannerSheet by remember { mutableStateOf(false) }
    var showPhoneLookup by remember { mutableStateOf(false) }
    var qrErrorMessage by remember { mutableStateOf<String?>(null) }

    val isLoading = uiState is CashierScanUiState.Loading

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showScannerSheet = true
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        OakHeader()

        Spacer(modifier = Modifier.height(24.dp))

        TitleText(text = "Cashier Scanner")

        Spacer(modifier = Modifier.height(8.dp))

        SubtitleText(
            text = "Scan a coupon or enter a phone number."
        )

        qrErrorMessage?.let {
            Spacer(modifier = Modifier.height(16.dp))
            SubtitleText(
                text = it,
                color = Color.Red
            )
        }

        if (uiState is CashierScanUiState.Error) {
            Spacer(modifier = Modifier.height(16.dp))
            SubtitleText(
                text = (uiState as CashierScanUiState.Error).message,
                color = Color.Red
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        if (!showPhoneLookup) {
            PrimaryButton(
                text = if (isLoading) "Please wait..." else "Open Scanner",
                onClick = {
                    qrErrorMessage = null

                    val permissionGranted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED

                    if (permissionGranted) {
                        showScannerSheet = true
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Enter Phone Number Instead",
                onClick = {
                    qrErrorMessage = null
                    viewModel.clearState()
                    showPhoneLookup = true
                },
                enabled = !isLoading
            )
        } else {
            CashierPhoneLookupSection(
                isLoading = isLoading,
                onLookup = { fullPhoneNumber ->
                    qrErrorMessage = null
                    viewModel.lookupCustomerByPhone(fullPhoneNumber)
                },
                onBackToScan = {
                    showPhoneLookup = false
                    viewModel.clearState()
                }
            )
        }

        when (val state = uiState) {
            is CashierScanUiState.CashbackFound -> {
                Spacer(modifier = Modifier.height(28.dp))
                CashbackLookupCard(data = state.data)
            }

            is CashierScanUiState.CouponFound -> {
                Spacer(modifier = Modifier.height(28.dp))
                CouponLookupCard(data = state.data)
            }

            else -> Unit
        }
    }

    if (showScannerSheet) {
        CouponScannerBottomSheet(
            onDismiss = { showScannerSheet = false },
            onCodeScanned = { rawValue ->
                showScannerSheet = false
                qrErrorMessage = null

                val payload = QrParser.parse(rawValue)

                if (payload == null) {
                    qrErrorMessage = "Invalid QR code"
                    return@CouponScannerBottomSheet
                }

                when (payload.type) {
                    "cashback" -> viewModel.lookupCashbackByQr(rawValue)
                    "coupon" -> viewModel.lookupCouponByQr(rawValue)
                    else -> qrErrorMessage = "Unsupported QR code type"
                }
            }
        )
    }
}