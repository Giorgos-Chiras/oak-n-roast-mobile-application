package com.oaknroast.frontend.ui.screens.cashier

import OakHeader
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.oaknroast.frontend.model.CashbackDTOs.LookupMethod
import com.oaknroast.frontend.model.CashbackDTOs.response.CashbackLookupResponse
import com.oaknroast.frontend.model.CouponDTOs.CouponLookupResponse
import com.oaknroast.frontend.ui.components.buttons.PrimaryButton
import com.oaknroast.frontend.ui.components.cashier.CashierPhoneLookupSection
import com.oaknroast.frontend.ui.components.cashier.CouponScannerBottomSheet
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.utils.QrParser
import com.oaknroast.frontend.viewmodel.cashier.CashierScanUiState
import com.oaknroast.frontend.viewmodel.cashier.CashierScanViewModel

@Composable
fun CashierScanScreen(
    viewModel: CashierScanViewModel,
    onCashbackFound: (CashbackLookupResponse, LookupMethod) -> Unit,
    onCouponFound: (CouponLookupResponse) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var showScannerSheet by remember { mutableStateOf(false) }
    var qrErrorMessage by remember { mutableStateOf<String?>(null) }
    var lastLookupMethod by remember { mutableStateOf(LookupMethod.QR) }

    val isLoading = uiState is CashierScanUiState.Loading

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is CashierScanUiState.CashbackFound -> {
                onCashbackFound(state.data, lastLookupMethod)
            }

            is CashierScanUiState.CouponFound -> {
                onCouponFound(state.data)
            }

            else -> Unit
        }
    }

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
        modifier = Modifier.fillMaxSize()
    ) {
        OakHeader()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                TitleText(
                    text = "Coupons & Cashback",
                    color = OakOrange
                )
            }

            item {
                SubtitleText(
                    text = "Scan a QR code "
                )
            }

            qrErrorMessage?.let { message ->
                item {
                    SubtitleText(
                        text = message,
                        color = Color.Red
                    )
                }
            }

            if (uiState is CashierScanUiState.Error) {
                item {
                    SubtitleText(
                        text = (uiState as CashierScanUiState.Error).message,
                        color = Color.Red
                    )
                }
            }

            item {
                PrimaryButton(
                    text = if (isLoading) "Please wait..." else "Open Camera",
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
            }

            item {
                CashierPhoneLookupSection(
                    isLoading = isLoading,
                    onLookup = { fullPhoneNumber ->
                        qrErrorMessage = null
                        lastLookupMethod = LookupMethod.PHONE
                        viewModel.lookupCustomerByPhone(fullPhoneNumber)
                    },
                    onBackToScan = {
                        viewModel.clearState()
                    }
                )
            }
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
                    "cashback" -> {
                        lastLookupMethod = LookupMethod.QR
                        viewModel.lookupCashbackByQr(rawValue)
                    }

                    "coupon" -> {
                        viewModel.lookupCouponByQr(rawValue)
                    }

                    else -> {
                        qrErrorMessage = "Unsupported QR code type"
                    }
                }
            }
        )
    }
}