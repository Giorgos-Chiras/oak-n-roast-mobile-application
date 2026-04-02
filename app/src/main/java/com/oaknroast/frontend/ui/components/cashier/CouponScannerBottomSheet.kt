package com.oaknroast.frontend.ui.components.cashier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.buttons.SecondaryButton
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.Background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CouponScannerBottomSheet(
    onDismiss: () -> Unit,
    onCodeScanned: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Background,
        sheetState = sheetState,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            TitleText(text = "Scan Coupon")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(
                text = "Point the camera at the coupon QR code."
            )

            Spacer(modifier = Modifier.height(20.dp))

            QrScannerView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(20.dp)),
                onCodeScanned = onCodeScanned
            )

            Spacer(modifier = Modifier.height(16.dp))

            SecondaryButton(
                text = "Close",
                onClick = onDismiss
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}