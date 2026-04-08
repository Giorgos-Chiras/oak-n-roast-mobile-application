package com.oaknroast.frontend.ui.components.images


import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.R

@Composable
fun OakOrangeText(
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    scale: Float = 1f,
    rounded: Boolean = false
) {
    Image(
        painter = painterResource(id = R.drawable.text_logo_orange),
        contentDescription = "Oak N Roast Drink logo",
        modifier = modifier
            .then(
                if (rounded) {
                    Modifier.clip(RoundedCornerShape(24.dp))
                } else {
                    Modifier
                }
            )
            .alpha(alpha)
            .scale(scale),
        contentScale = ContentScale.Fit
    )
}