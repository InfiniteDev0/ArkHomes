package com.arkhomes.features.splash

import androidx.lifecycle.ViewModel
import com.arkhomes.core.data.local.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(private val prefs: AppPreferences) : ViewModel() {
    val isOnboardingCompleted = prefs.isOnboardingCompleted
}
