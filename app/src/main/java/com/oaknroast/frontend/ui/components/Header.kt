
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.R
import com.oaknroast.frontend.ui.components.buttons.BackButton
import com.oaknroast.frontend.ui.components.text.TitleText

@Composable
fun OakHeader(
    onBackClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            BackButton(onClick = onBackClick)
            Spacer(modifier = Modifier.width(12.dp))
        }

        Image(
            painter = painterResource(id = R.drawable.header_logo),
            contentDescription = "Oak N Roast logo",
            modifier = Modifier.height(32.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.width(10.dp))

        TitleText(
            text = "Oak n' Roast",
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Preview
@Composable
fun OakHeaderPreview() {
    OakHeader()
}