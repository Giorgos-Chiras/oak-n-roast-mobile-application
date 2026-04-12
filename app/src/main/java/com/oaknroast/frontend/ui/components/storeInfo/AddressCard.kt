package com.oaknroast.frontend.ui.components.storeInfo

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.ui.components.text.BodyText
import com.oaknroast.frontend.ui.components.text.TitleText
import com.oaknroast.frontend.ui.theme.OakOrange
import com.oaknroast.frontend.ui.theme.SurfaceWhite
import com.oaknroast.frontend.ui.theme.TextPrimary

@Composable
fun AddressCard(address: String) {
    val context = LocalContext.current

    val latitude = 35.05751794973616
    val longitude = 33.94946684301534
    val storeName = "Oak n' Roast"

    val openMaps = {
        val gmmIntentUri =
            Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(storeName)})")

        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        val fallbackIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        )

        try {
            context.startActivity(mapIntent)
        } catch (_: Exception) {
            context.startActivity(fallbackIntent)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            OakOrange.copy(alpha = 0.10f),
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = OakOrange,
                        modifier = Modifier.size(18.dp)
                    )
                }

                TitleText(
                    text = "Find Us at",
                    color = TextPrimary
                )
            }

            HorizontalDivider(color = OakOrange.copy(alpha = 0.08f))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BodyText(
                    text = address,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(20.dp))

                StoreMapCard(
                    latitude = latitude,
                    longitude = longitude,
                    storeName = storeName,
                    storeAddress = address,
                    modifier = Modifier.fillMaxWidth(),
                    onOpenMaps = openMaps
                )

                OutlinedButton(
                    onClick = openMaps,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, OakOrange.copy(alpha = 0.25f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = OakOrange
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open in Google Maps")
                }
            }
        }
    }
}