package com.oaknroast.frontend.BackHandler

import androidx.compose.material3.ExperimentalMaterial3Api


import androidx.compose.material3.SheetState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
fun createBackHandler(
    sheetState: SheetState? = null,
    scope: CoroutineScope? = null,
    onBack: () -> Unit
): () -> Unit {
    return {
        if (sheetState != null && sheetState.isVisible && scope != null) {
            scope.launch {
                sheetState.hide()
            }
        } else {
            onBack()
        }
    }
}