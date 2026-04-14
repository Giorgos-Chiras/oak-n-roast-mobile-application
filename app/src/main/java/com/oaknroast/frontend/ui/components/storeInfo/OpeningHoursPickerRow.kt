package com.oaknroast.frontend.ui.components.storeInfo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText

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
                    onCheckedChange = onClosedChange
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