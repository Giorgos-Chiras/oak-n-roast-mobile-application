package com.oaknroast.frontend.ui.components.storeInfo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange

@Composable
 fun OpeningHoursPickerRow(
    label: String,
    isClosed: Boolean,
    onClosedChange: (Boolean) -> Unit,
    openTime: String,
    closeTime: String,
    onOpenTimeChange: (String) -> Unit,
    onCloseTimeChange: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TitleText(
                text = label,
                modifier = Modifier.weight(1f)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubtitleText(text = "Closed")
                Spacer(modifier = Modifier.width(6.dp))

                Switch(
                    checked = isClosed,
                    onCheckedChange = onClosedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = OakOrange,

                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFBDBDBD),

                        checkedBorderColor = Color.Transparent,
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }

        if (!isClosed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimeSelectorField(
                    label = "Opens",
                    time = openTime,
                    modifier = Modifier.weight(1f),
                    onTimeSelected = onOpenTimeChange
                )

                TimeSelectorField(
                    label = "Closes",
                    time = closeTime,
                    modifier = Modifier.weight(1f),
                    onTimeSelected = onCloseTimeChange
                )
            }
        }
    }
}