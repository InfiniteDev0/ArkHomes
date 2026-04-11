package com.arkhomes.core.util

object Constants {
    // Replace with your actual API base URL
    const val BASE_URL = "https://api.arkhomes.com/v1/"
    const val CONNECT_TIMEOUT_SECONDS = 30L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 30L

    // DataStore keys
    const val PREFS_DATASTORE_NAME = "arkhomes_prefs"
    const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    const val KEY_AUTH_TOKEN = "auth_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_ROLE = "user_role"
}
