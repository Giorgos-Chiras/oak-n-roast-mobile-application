package com.oaknroast.frontend.utils


import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.oaknroast.frontend.model.AppUpdateDto.UpdateRequirement

class InAppUpdateCoordinator(
    activity: Activity
) {
    private val appUpdateManager: AppUpdateManager =
        AppUpdateManagerFactory.create(activity)

    fun getPlayUpdateInfo(onResult: (AppUpdateInfo?) -> Unit) {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { onResult(it) }
            .addOnFailureListener { onResult(null) }
    }

    fun launchUpdate(
        updateInfo: AppUpdateInfo,
        requirement: UpdateRequirement,
        launcher: ActivityResultLauncher<IntentSenderRequest>
    ) {
        val type = when (requirement) {
            UpdateRequirement.OPTIONAL -> AppUpdateType.FLEXIBLE
            UpdateRequirement.REQUIRED -> AppUpdateType.IMMEDIATE
        }

        if (!updateInfo.isUpdateTypeAllowed(type)) return

        appUpdateManager.startUpdateFlowForResult(
            updateInfo,
            launcher,
            AppUpdateOptions.newBuilder(type).build()
        )
    }
}