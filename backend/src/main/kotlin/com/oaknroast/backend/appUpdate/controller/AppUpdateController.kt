package com.oaknroast.backend.appUpdate.controller



import com.oaknroast.backend.appUpdate.dto.UpdatePolicyResponse
import com.oaknroast.backend.appUpdate.service.AppUpdateService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController


//Can check if the current version us the latest or the minimum required based on platform
@RestController
@RequestMapping("/app")
class AppUpdateController(
    private val appUpdateService: AppUpdateService
) {
    @GetMapping("/update-policy")
    fun getUpdatePolicy(
        @RequestParam platform: String,
        @RequestParam versionCode: Int
    ): UpdatePolicyResponse {
        require(platform.lowercase() == "android") {
            "Only android is supported"
        }

        return appUpdateService.getAndroidPolicy(versionCode)
    }
}