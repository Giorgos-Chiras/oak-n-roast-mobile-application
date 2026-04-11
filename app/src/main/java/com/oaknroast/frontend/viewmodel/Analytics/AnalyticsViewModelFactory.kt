package com.oaknroast.frontend.viewmodel.Analytics

import com.oaknroast.frontend.repository.AdminAnalyticsRepository


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oaknroast.frontend.repository.UserRepository

class AnalyticsViewModelFactory(
    private val analyticsRepository: AdminAnalyticsRepository,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnalyticsViewModel::class.java)) {
            return AnalyticsViewModel(
                analyticsRepository = analyticsRepository,
                userRepository = userRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}