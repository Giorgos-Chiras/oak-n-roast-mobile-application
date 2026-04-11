package com.oaknroast.frontend.BackHandler

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandleBackPress(
    sheetState: SheetState? = null,
    scope: CoroutineScope? = null,
    onBack: (() -> Unit)?
) {

    if(onBack == null) {
        return
    }
    BackHandler {
        if (sheetState != null && sheetState.isVisible && scope != null) {
            scope.launch {
                sheetState.hide()
            }
        } else {
            onBack()
        }
    }
}